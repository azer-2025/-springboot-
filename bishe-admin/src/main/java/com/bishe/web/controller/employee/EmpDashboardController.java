package com.bishe.web.controller.employee;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bishe.common.core.controller.BaseController;
import com.bishe.common.core.domain.AjaxResult;
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.domain.EmpSalary;
import com.bishe.system.service.IEmpAttendanceService;
import com.bishe.system.service.IEmpEmployeeService;
import com.bishe.system.service.IEmpLeaveService;
import com.bishe.system.service.IEmpSalaryService;

@RestController
@RequestMapping("/employee/dashboard")
public class EmpDashboardController extends BaseController
{
    @Autowired
    private IEmpEmployeeService employeeService;

    @Autowired
    private IEmpAttendanceService attendanceService;

    @Autowired
    private IEmpLeaveService leaveService;

    @Autowired
    private IEmpSalaryService salaryService;

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/overview")
    public AjaxResult overview(String month)
    {
        YearMonth targetYearMonth = parseYearMonth(month);
        String targetMonth = targetYearMonth.toString();
        List<EmpEmployee> employees = employeeService.selectEmployeeList(new EmpEmployee());
        List<EmpSalary> allSalaries = salaryService.selectSalaryList(new EmpSalary());
        List<EmpAttendance> allAttendances = attendanceService.selectAttendanceList(new EmpAttendance());
        YearMonth salaryMonth = resolveSalaryMonth(targetYearMonth, allSalaries);
        YearMonth attendanceMonth = resolveAttendanceMonth(targetYearMonth, allAttendances);
        List<EmpSalary> salaries = allSalaries.stream()
            .filter(item -> salaryMonth.toString().equals(item.getSalaryMonth()))
            .collect(Collectors.toList());
        List<EmpAttendance> attendances = allAttendances.stream()
            .filter(item -> item.getAttendanceDate() != null && YearMonth.from(toLocalDate(item.getAttendanceDate())).equals(attendanceMonth))
            .collect(Collectors.toList());
        List<EmpLeave> leaves = leaveService.selectLeaveList(new EmpLeave());
        BigDecimal salaryTotal = salaries.stream()
            .map(EmpSalary::getActualSalary)
            .filter(item -> item != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal previousSalaryTotal = resolvePreviousSalaryTotal(allSalaries, salaryMonth);
        BigDecimal salaryMomRate = calculateRatio(previousSalaryTotal, salaryTotal);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalEmployees", employees.size());
        stats.put("activeEmployees", employees.stream().filter(item -> !"2".equals(item.getStatus())).count());
        stats.put("pendingLeaves", leaves.stream().filter(item -> "0".equals(item.getStatus())).count());
        stats.put("salaryTotal", salaryTotal);
        stats.put("salaryMonth", salaryMonth.toString());
        stats.put("salaryMomRate", salaryMomRate);
        stats.put("salaryMomDirection", salaryTotal.compareTo(previousSalaryTotal) >= 0 ? "up" : "down");

        List<Map<String, Object>> employeeTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--)
        {
            YearMonth ym = targetYearMonth.minusMonths(i);
            long active = employees.stream().filter(item -> isEmployeeActive(item, ym)).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", ym.toString());
            row.put("count", active);
            employeeTrend.add(row);
        }

        Map<String, Long> distributionCounter = new LinkedHashMap<>();
        distributionCounter.put("5K以下", 0L);
        distributionCounter.put("5K-8K", 0L);
        distributionCounter.put("8K-12K", 0L);
        distributionCounter.put("12K以上", 0L);
        for (EmpSalary salary : salaries)
        {
            BigDecimal amount = salary.getActualSalary() == null ? BigDecimal.ZERO : salary.getActualSalary();
            if (amount.compareTo(new BigDecimal("5000")) < 0)
            {
                distributionCounter.put("5K以下", distributionCounter.get("5K以下") + 1);
            }
            else if (amount.compareTo(new BigDecimal("8000")) < 0)
            {
                distributionCounter.put("5K-8K", distributionCounter.get("5K-8K") + 1);
            }
            else if (amount.compareTo(new BigDecimal("12000")) < 0)
            {
                distributionCounter.put("8K-12K", distributionCounter.get("8K-12K") + 1);
            }
            else
            {
                distributionCounter.put("12K以上", distributionCounter.get("12K以上") + 1);
            }
        }
        List<Map<String, Object>> salaryDistribution = distributionCounter.entrySet().stream().map(entry -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("range", entry.getKey());
            row.put("count", entry.getValue());
            return row;
        }).collect(Collectors.toList());

        Map<String, List<EmpAttendance>> attendanceGroup = attendances.stream()
            .filter(item -> item.getDeptName() != null && !item.getDeptName().isEmpty())
            .collect(Collectors.groupingBy(EmpAttendance::getDeptName, LinkedHashMap::new, Collectors.toList()));
        List<String> deptNames = employees.stream()
            .filter(item -> item.getDeptName() != null && !item.getDeptName().isEmpty())
            .filter(item -> isEmployeeActive(item, attendanceMonth))
            .map(EmpEmployee::getDeptName)
            .distinct()
            .collect(Collectors.toList());
        List<Map<String, Object>> deptAttendanceRate = new ArrayList<>();
        for (String deptName : deptNames)
        {
            List<EmpAttendance> list = attendanceGroup.getOrDefault(deptName, new ArrayList<>());
            long valid = list.stream().filter(item -> isPresentStatus(item.getStatus())).count();
            BigDecimal rate = list.isEmpty() ? BigDecimal.ZERO : new BigDecimal(valid * 100.0 / list.size()).setScale(2, RoundingMode.HALF_UP);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("deptName", deptName);
            row.put("rate", rate);
            deptAttendanceRate.add(row);
        }

        AjaxResult ajax = success();
        ajax.put("stats", stats);
        ajax.put("employeeTrend", employeeTrend);
        ajax.put("salaryDistribution", salaryDistribution);
        ajax.put("deptAttendanceRate", deptAttendanceRate);
        ajax.put("month", targetMonth);
        ajax.put("salaryMonth", salaryMonth.toString());
        ajax.put("attendanceMonth", attendanceMonth.toString());
        return ajax;
    }

    private boolean isEmployeeActive(EmpEmployee employee, YearMonth yearMonth)
    {
        YearMonth startMonth = resolveEmployeeStartMonth(employee);
        if (startMonth == null)
        {
            return false;
        }
        if (startMonth.isAfter(yearMonth))
        {
            return false;
        }
        YearMonth endMonth = resolveEmployeeEndMonth(employee);
        if (endMonth == null)
        {
            return true;
        }
        return !endMonth.isBefore(yearMonth);
    }

    private boolean isPresentStatus(String status)
    {
        return "0".equals(status) || "1".equals(status) || "2".equals(status);
    }

    private YearMonth parseYearMonth(String month)
    {
        try
        {
            return month == null || month.isEmpty() ? YearMonth.now() : YearMonth.parse(month);
        }
        catch (Exception ex)
        {
            return YearMonth.now();
        }
    }

    private YearMonth resolveSalaryMonth(YearMonth targetMonth, List<EmpSalary> allSalaries)
    {
        if (allSalaries.isEmpty())
        {
            return targetMonth;
        }
        List<YearMonth> months = allSalaries.stream()
            .map(EmpSalary::getSalaryMonth)
            .filter(item -> item != null && !item.isEmpty())
            .map(YearMonth::parse)
            .sorted()
            .collect(Collectors.toList());
        return findClosestMonth(months, targetMonth);
    }

    private YearMonth resolveAttendanceMonth(YearMonth targetMonth, List<EmpAttendance> allAttendances)
    {
        if (allAttendances.isEmpty())
        {
            return targetMonth;
        }
        List<YearMonth> months = allAttendances.stream()
            .map(EmpAttendance::getAttendanceDate)
            .filter(item -> item != null)
            .map(item -> YearMonth.from(toLocalDate(item)))
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        return findClosestMonth(months, targetMonth);
    }

    private YearMonth findClosestMonth(List<YearMonth> months, YearMonth targetMonth)
    {
        YearMonth fallback = months.get(months.size() - 1);
        for (int i = months.size() - 1; i >= 0; i--)
        {
            YearMonth current = months.get(i);
            if (!current.isAfter(targetMonth))
            {
                return current;
            }
        }
        return fallback;
    }

    private BigDecimal resolvePreviousSalaryTotal(List<EmpSalary> allSalaries, YearMonth salaryMonth)
    {
        List<YearMonth> months = allSalaries.stream()
            .map(EmpSalary::getSalaryMonth)
            .filter(item -> item != null && !item.isEmpty())
            .map(YearMonth::parse)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        for (int i = months.size() - 1; i >= 0; i--)
        {
            YearMonth current = months.get(i);
            if (current.isBefore(salaryMonth))
            {
                return allSalaries.stream()
                    .filter(item -> current.toString().equals(item.getSalaryMonth()))
                    .map(EmpSalary::getActualSalary)
                    .filter(item -> item != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            }
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal calculateRatio(BigDecimal previousValue, BigDecimal currentValue)
    {
        if (previousValue == null || previousValue.compareTo(BigDecimal.ZERO) == 0)
        {
            return BigDecimal.ZERO;
        }
        return currentValue.subtract(previousValue)
            .multiply(new BigDecimal("100"))
            .divide(previousValue, 2, RoundingMode.HALF_UP);
    }

    private YearMonth resolveEmployeeStartMonth(EmpEmployee employee)
    {
        if (employee.getEntryDate() != null)
        {
            return YearMonth.from(toLocalDate(employee.getEntryDate()));
        }
        if (employee.getCreateTime() != null)
        {
            return YearMonth.from(toLocalDate(employee.getCreateTime()));
        }
        return null;
    }

    private YearMonth resolveEmployeeEndMonth(EmpEmployee employee)
    {
        if (employee.getDepartureDate() != null)
        {
            return YearMonth.from(toLocalDate(employee.getDepartureDate()));
        }
        return null;
    }

    private LocalDate toLocalDate(Date date)
    {
        return Instant.ofEpochMilli(date.getTime()).atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }
}
