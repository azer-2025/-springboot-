package com.bishe.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.exception.ServiceException;
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpSalary;
import com.bishe.system.mapper.EmpSalaryMapper;
import com.bishe.system.service.IEmpAttendanceService;
import com.bishe.system.service.IEmpEmployeeService;
import com.bishe.system.service.IEmpLeaveService;
import com.bishe.system.service.IEmpSalaryService;

@Service
public class EmpSalaryServiceImpl implements IEmpSalaryService
{
    @Autowired
    private EmpSalaryMapper salaryMapper;

    @Autowired
    private IEmpEmployeeService employeeService;

    @Autowired
    private IEmpAttendanceService attendanceService;

    @Autowired
    private IEmpLeaveService leaveService;

    @Override
    public EmpSalary selectSalaryById(Long salaryId)
    {
        return salaryMapper.selectSalaryById(salaryId);
    }

    @Override
    public List<EmpSalary> selectSalaryList(EmpSalary salary)
    {
        return salaryMapper.selectSalaryList(salary);
    }

    @Override
    public int insertSalary(EmpSalary salary)
    {
        validateSalaryRecord(salary, false);
        prepareSalaryRecord(salary, null);
        return salaryMapper.insertSalary(salary);
    }

    @Override
    public int updateSalary(EmpSalary salary)
    {
        EmpSalary exists = salaryMapper.selectSalaryById(salary.getSalaryId());
        if (exists == null)
        {
            throw new ServiceException("薪资记录不存在");
        }
        if ("1".equals(exists.getStatus()))
        {
            throw new ServiceException("已发放的薪资不允许再修改");
        }
        validateSalaryRecord(salary, true);
        prepareSalaryRecord(salary, exists);
        return salaryMapper.updateSalary(salary);
    }

    @Override
    public int deleteSalaryByIds(Long[] salaryIds)
    {
        for (Long salaryId : salaryIds)
        {
            EmpSalary salary = salaryMapper.selectSalaryById(salaryId);
            if (salary == null)
            {
                continue;
            }
            if ("1".equals(salary.getStatus()))
            {
                throw new ServiceException("已发放的薪资记录不允许删除");
            }
        }
        return salaryMapper.deleteSalaryByIds(salaryIds);
    }

    @Override
    public int generateSalary(String salaryMonth, String operator)
    {
        YearMonth yearMonth;
        try
        {
            yearMonth = YearMonth.parse(salaryMonth);
        }
        catch (Exception e)
        {
            throw new ServiceException("薪资月份格式不正确，应为 yyyy-MM");
        }
        int count = 0;
        LocalDate monthStart = yearMonth.atDay(1);
        LocalDate monthEnd = yearMonth.atEndOfMonth();
        List<EmpEmployee> employees = employeeService.selectEmployeeList(new EmpEmployee());
        for (EmpEmployee employee : employees)
        {
            if ("2".equals(employee.getStatus()))
            {
                continue;
            }
            if (employee.getEntryDate() != null)
            {
                LocalDate entryDate = Instant.ofEpochMilli(employee.getEntryDate().getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                if (entryDate.isAfter(monthEnd))
                {
                    continue;
                }
            }
            if (employee.getDepartureDate() != null)
            {
                LocalDate departureDate = Instant.ofEpochMilli(employee.getDepartureDate().getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                if (departureDate.isBefore(monthStart))
                {
                    continue;
                }
            }
            EmpAttendance query = new EmpAttendance();
            query.setEmployeeId(employee.getEmployeeId());
            query.setMonth(salaryMonth);
            List<EmpAttendance> attendances = attendanceService.selectAttendanceList(query);
            int attendanceDays = (int) attendances.stream().filter(item -> !"3".equals(item.getStatus()) && !"4".equals(item.getStatus())).count();
            BigDecimal overtimeHours = attendances.stream()
                .map(EmpAttendance::getOvertimeHours)
                .filter(item -> item != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal leaveDays = BigDecimal.valueOf(leaveService.selectApprovedLeaveDays(employee.getEmployeeId(), salaryMonth));
            BigDecimal baseSalary = employee.getBaseSalary() == null ? BigDecimal.ZERO : employee.getBaseSalary();
            BigDecimal attendanceBonus = attendanceDays >= 20 ? new BigDecimal("300") : new BigDecimal(attendanceDays).multiply(new BigDecimal("10"));
            BigDecimal dailySalary = baseSalary.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO : baseSalary.divide(new BigDecimal("21.75"), 2, RoundingMode.HALF_UP);
            BigDecimal leaveDeduction = dailySalary.multiply(leaveDays).setScale(2, RoundingMode.HALF_UP);
            BigDecimal overtimePay = overtimeHours.multiply(new BigDecimal("30")).setScale(2, RoundingMode.HALF_UP);
            BigDecimal shouldSalary = baseSalary.add(attendanceBonus).add(overtimePay).subtract(leaveDeduction).setScale(2, RoundingMode.HALF_UP);

            EmpSalary salary = salaryMapper.selectSalaryByEmployeeAndMonth(employee.getEmployeeId(), salaryMonth);
            if (salary != null && "1".equals(salary.getStatus()))
            {
                continue;
            }
            if (salary == null)
            {
                salary = new EmpSalary();
                salary.setEmployeeId(employee.getEmployeeId());
                salary.setSalaryMonth(salaryMonth);
                salary.setCreateBy(operator);
                salary.setStatus("0");
                salary.setBaseSalary(baseSalary);
                salary.setAttendanceDays(attendanceDays);
                salary.setLeaveDays(leaveDays);
                salary.setOvertimeHours(overtimeHours);
                salary.setAttendanceBonus(attendanceBonus);
                salary.setLeaveDeduction(leaveDeduction);
                salary.setOvertimePay(overtimePay);
                salary.setShouldSalary(shouldSalary);
                salary.setActualSalary(shouldSalary);
                salaryMapper.insertSalary(salary);
            }
            else
            {
                salary.setUpdateBy(operator);
                salary.setBaseSalary(baseSalary);
                salary.setAttendanceDays(attendanceDays);
                salary.setLeaveDays(leaveDays);
                salary.setOvertimeHours(overtimeHours);
                salary.setAttendanceBonus(attendanceBonus);
                salary.setLeaveDeduction(leaveDeduction);
                salary.setOvertimePay(overtimePay);
                salary.setShouldSalary(shouldSalary);
                salary.setActualSalary(shouldSalary);
                salaryMapper.updateSalary(salary);
            }
            count++;
        }
        return count;
    }

    @Override
    public int issueSalary(Long salaryId, String operator)
    {
        EmpSalary salary = salaryMapper.selectSalaryById(salaryId);
        if (salary == null)
        {
            throw new ServiceException("薪资记录不存在");
        }
        if ("1".equals(salary.getStatus()))
        {
            throw new ServiceException("该薪资记录已发放，请勿重复操作");
        }
        if (salary.getActualSalary() == null)
        {
            salary.setActualSalary(salary.getShouldSalary());
        }
        salary.setStatus("1");
        salary.setIssueDate(new java.util.Date());
        salary.setUpdateBy(operator);
        return salaryMapper.updateSalary(salary);
    }

    private void validateSalaryRecord(EmpSalary salary, boolean requireId)
    {
        if (salary == null)
        {
            throw new ServiceException("薪资记录不能为空");
        }
        if (requireId && salary.getSalaryId() == null)
        {
            throw new ServiceException("薪资记录ID不能为空");
        }
        if (salary.getEmployeeId() == null)
        {
            throw new ServiceException("薪资记录必须关联员工");
        }
        if (salary.getSalaryMonth() == null || !salary.getSalaryMonth().matches("\\d{4}-\\d{2}"))
        {
            throw new ServiceException("薪资月份格式不正确，应为 yyyy-MM");
        }
        EmpSalary duplicate = salaryMapper.selectSalaryByEmployeeAndMonth(salary.getEmployeeId(), salary.getSalaryMonth());
        if (duplicate != null && (!requireId || !duplicate.getSalaryId().equals(salary.getSalaryId())))
        {
            throw new ServiceException("同一员工在该月份已存在薪资记录");
        }
        if (salary.getBaseSalary() != null && salary.getBaseSalary().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("基础薪资不能小于 0");
        }
        if (salary.getAttendanceDays() != null && salary.getAttendanceDays() < 0)
        {
            throw new ServiceException("出勤天数不能小于 0");
        }
        if (salary.getLeaveDays() != null && salary.getLeaveDays().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("请假天数不能小于 0");
        }
        if (salary.getOvertimeHours() != null && salary.getOvertimeHours().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("加班时长不能小于 0");
        }
        if (salary.getAttendanceBonus() != null && salary.getAttendanceBonus().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("出勤奖金不能小于 0");
        }
        if (salary.getLeaveDeduction() != null && salary.getLeaveDeduction().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("请假扣款不能小于 0");
        }
        if (salary.getOvertimePay() != null && salary.getOvertimePay().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("加班工资不能小于 0");
        }
        if (salary.getShouldSalary() != null && salary.getShouldSalary().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("应发工资不能小于 0");
        }
        if (salary.getActualSalary() != null && salary.getActualSalary().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("实发工资不能小于 0");
        }
        if (salary.getActualSalary() != null && salary.getShouldSalary() != null && salary.getActualSalary().compareTo(salary.getShouldSalary()) > 0)
        {
            throw new ServiceException("实发工资不能大于应发工资");
        }
        if (salary.getStatus() != null && !"0".equals(salary.getStatus()) && !"1".equals(salary.getStatus()))
        {
            throw new ServiceException("薪资状态不合法");
        }
    }

    private void prepareSalaryRecord(EmpSalary salary, EmpSalary exists)
    {
        BigDecimal baseSalary = defaultDecimal(salary.getBaseSalary());
        BigDecimal attendanceBonus = defaultDecimal(salary.getAttendanceBonus());
        BigDecimal overtimePay = defaultDecimal(salary.getOvertimePay());
        BigDecimal leaveDeduction = defaultDecimal(salary.getLeaveDeduction());
        BigDecimal calculatedShouldSalary = baseSalary.add(attendanceBonus).add(overtimePay).subtract(leaveDeduction).setScale(2, RoundingMode.HALF_UP);
        if (salary.getShouldSalary() == null)
        {
            salary.setShouldSalary(calculatedShouldSalary);
        }
        if (salary.getActualSalary() == null)
        {
            salary.setActualSalary(salary.getShouldSalary());
        }
        if (salary.getStatus() == null)
        {
            salary.setStatus(exists == null ? "0" : exists.getStatus());
        }
        if ("1".equals(salary.getStatus()))
        {
            salary.setIssueDate(salary.getIssueDate() == null ? new Date() : salary.getIssueDate());
        }
        else
        {
            salary.setIssueDate(null);
        }
    }

    private BigDecimal defaultDecimal(BigDecimal value)
    {
        return value == null ? BigDecimal.ZERO : value;
    }
}
