package com.bishe.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.exception.ServiceException;
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.mapper.EmpAttendanceMapper;
import com.bishe.system.service.IEmpAttendanceService;
import com.bishe.system.service.IEmpEmployeeService;
import com.bishe.system.service.IEmpLeaveService;

@Service
public class EmpAttendanceServiceImpl implements IEmpAttendanceService
{
    @Autowired
    private EmpAttendanceMapper attendanceMapper;

    @Autowired
    private IEmpEmployeeService employeeService;

    @Autowired
    private IEmpLeaveService leaveService;

    @Override
    public EmpAttendance selectAttendanceById(Long attendanceId)
    {
        return attendanceMapper.selectAttendanceById(attendanceId);
    }

    @Override
    public List<EmpAttendance> selectAttendanceList(EmpAttendance attendance)
    {
        return attendanceMapper.selectAttendanceList(attendance);
    }

    @Override
    public int insertAttendance(EmpAttendance attendance)
    {
        validateAttendance(attendance);
        fillAttendanceMetrics(attendance);
        return attendanceMapper.insertAttendance(attendance);
    }

    @Override
    public int updateAttendance(EmpAttendance attendance)
    {
        validateAttendance(attendance);
        fillAttendanceMetrics(attendance);
        return attendanceMapper.updateAttendance(attendance);
    }

    @Override
    public int deleteAttendanceByIds(Long[] attendanceIds)
    {
        return attendanceMapper.deleteAttendanceByIds(attendanceIds);
    }

    @Override
    public EmpAttendance clockIn(Long employeeId, String operator)
    {
        Date today = toDate(LocalDate.now().atStartOfDay());
        ensureActiveEmployee(employeeId, today);
        ensureNoApprovedLeave(employeeId, new Date());
        EmpAttendance attendance = attendanceMapper.selectAttendanceByEmployeeAndDate(employeeId, today);
        if (attendance != null && attendance.getCheckInTime() != null)
        {
            throw new ServiceException("今日已完成上班打卡");
        }
        if (attendance == null)
        {
            attendance = new EmpAttendance();
            attendance.setEmployeeId(employeeId);
            attendance.setAttendanceDate(today);
            attendance.setCreateBy(operator);
            attendance.setSource("portal");
            attendance.setCheckInTime(new Date());
            fillAttendanceMetrics(attendance);
            attendanceMapper.insertAttendance(attendance);
        }
        else
        {
            attendance.setCheckInTime(new Date());
            attendance.setUpdateBy(operator);
            fillAttendanceMetrics(attendance);
            attendanceMapper.updateAttendance(attendance);
        }
        return attendanceMapper.selectAttendanceByEmployeeAndDate(employeeId, today);
    }

    @Override
    public EmpAttendance clockOut(Long employeeId, String operator)
    {
        Date today = toDate(LocalDate.now().atStartOfDay());
        ensureActiveEmployee(employeeId, today);
        ensureNoApprovedLeave(employeeId, new Date());
        EmpAttendance attendance = attendanceMapper.selectAttendanceByEmployeeAndDate(employeeId, today);
        if (attendance == null || attendance.getCheckInTime() == null)
        {
            throw new ServiceException("请先完成上班打卡");
        }
        if (attendance.getCheckOutTime() != null)
        {
            throw new ServiceException("今日已完成下班打卡");
        }
        attendance.setCheckOutTime(new Date());
        attendance.setUpdateBy(operator);
        fillAttendanceMetrics(attendance);
        attendanceMapper.updateAttendance(attendance);
        return attendanceMapper.selectAttendanceByEmployeeAndDate(employeeId, today);
    }

    @Override
    public EmpAttendance selectTodayAttendance(Long employeeId)
    {
        return attendanceMapper.selectAttendanceByEmployeeAndDate(employeeId, toDate(LocalDate.now().atStartOfDay()));
    }

    private void fillAttendanceMetrics(EmpAttendance attendance)
    {
        attendance.setLateMinutes(0);
        attendance.setEarlyLeaveMinutes(0);
        attendance.setOvertimeHours(BigDecimal.ZERO);
        attendance.setWorkHours(BigDecimal.ZERO);
        if ("3".equals(attendance.getStatus()) || "4".equals(attendance.getStatus()))
        {
            attendance.setCheckInTime(null);
            attendance.setCheckOutTime(null);
            return;
        }
        LocalDate currentDay = attendance.getAttendanceDate() == null ? LocalDate.now() : toLocalDate(attendance.getAttendanceDate());
        LocalDateTime standardIn = LocalDateTime.of(currentDay, LocalTime.of(9, 0));
        LocalDateTime standardOut = LocalDateTime.of(currentDay, LocalTime.of(18, 0));
        if (attendance.getCheckInTime() != null)
        {
            LocalDateTime checkIn = toLocalDateTime(attendance.getCheckInTime());
            long late = Math.max(0, ChronoUnit.MINUTES.between(standardIn, checkIn));
            attendance.setLateMinutes((int) late);
        }
        if (attendance.getCheckOutTime() != null)
        {
            LocalDateTime checkOut = toLocalDateTime(attendance.getCheckOutTime());
            long early = Math.max(0, ChronoUnit.MINUTES.between(checkOut, standardOut));
            long overtime = Math.max(0, ChronoUnit.MINUTES.between(standardOut, checkOut));
            attendance.setEarlyLeaveMinutes((int) early);
            attendance.setOvertimeHours(new BigDecimal(overtime).divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP));
        }
        if (attendance.getCheckInTime() != null && attendance.getCheckOutTime() != null)
        {
            long minutes = Math.max(0, ChronoUnit.MINUTES.between(toLocalDateTime(attendance.getCheckInTime()), toLocalDateTime(attendance.getCheckOutTime())));
            attendance.setWorkHours(new BigDecimal(minutes).divide(new BigDecimal("60"), 2, RoundingMode.HALF_UP));
        }
        if (attendance.getLateMinutes() != null && attendance.getLateMinutes() > 0)
        {
            attendance.setStatus("1");
        }
        else if (attendance.getEarlyLeaveMinutes() != null && attendance.getEarlyLeaveMinutes() > 0)
        {
            attendance.setStatus("2");
        }
        else
        {
            attendance.setStatus("0");
        }
    }

    private void validateAttendance(EmpAttendance attendance)
    {
        if (attendance == null || attendance.getEmployeeId() == null)
        {
            throw new ServiceException("考勤记录必须关联员工");
        }
        if (attendance.getAttendanceDate() == null)
        {
            throw new ServiceException("考勤日期不能为空");
        }
        ensureActiveEmployee(attendance.getEmployeeId(), attendance.getAttendanceDate());
        ensureAttendanceUnique(attendance);
        if (attendance.getAttendanceDate().after(new Date()))
        {
            throw new ServiceException("不能创建未来日期的考勤记录");
        }
        if ("3".equals(attendance.getStatus()) || "4".equals(attendance.getStatus()))
        {
            return;
        }
        if (attendance.getCheckInTime() == null)
        {
            throw new ServiceException("正常考勤必须填写上班打卡时间");
        }
        if (attendance.getCheckOutTime() != null && attendance.getCheckOutTime().before(attendance.getCheckInTime()))
        {
            throw new ServiceException("下班打卡时间不能早于上班打卡时间");
        }
    }

    private void ensureActiveEmployee(Long employeeId, Date attendanceDate)
    {
        EmpEmployee employee = employeeService.selectEmployeeById(employeeId);
        if (employee == null)
        {
            throw new ServiceException("员工档案不存在");
        }
        LocalDate targetDate = toLocalDate(attendanceDate);
        if (employee.getEntryDate() != null && targetDate.isBefore(toLocalDate(employee.getEntryDate())))
        {
            throw new ServiceException("考勤日期不能早于员工入职日期");
        }
        if (employee.getDepartureDate() != null && targetDate.isAfter(toLocalDate(employee.getDepartureDate())))
        {
            throw new ServiceException("离职员工不能继续记录考勤");
        }
    }

    private void ensureAttendanceUnique(EmpAttendance attendance)
    {
        EmpAttendance exists = attendanceMapper.selectAttendanceByEmployeeAndDate(attendance.getEmployeeId(), attendance.getAttendanceDate());
        if (exists != null && (attendance.getAttendanceId() == null || !exists.getAttendanceId().equals(attendance.getAttendanceId())))
        {
            throw new ServiceException("同一员工在同一天只能存在一条考勤记录");
        }
    }

    private void ensureNoApprovedLeave(Long employeeId, Date currentTime)
    {
        EmpLeave query = new EmpLeave();
        query.setEmployeeId(employeeId);
        List<EmpLeave> leaveList = leaveService.selectLeaveList(query);
        boolean inApprovedLeave = leaveList.stream().anyMatch(item ->
            "1".equals(item.getStatus())
                && item.getStartTime() != null
                && item.getEndTime() != null
                && !currentTime.before(item.getStartTime())
                && !currentTime.after(item.getEndTime()));
        if (inApprovedLeave)
        {
            throw new ServiceException("当前时间处于已审批请假区间，不能进行打卡");
        }
    }

    private LocalDateTime toLocalDateTime(Date date)
    {
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(date.getTime()), ZoneId.systemDefault());
    }

    private LocalDate toLocalDate(Date date)
    {
        return toLocalDateTime(date).toLocalDate();
    }

    private Date toDate(LocalDateTime time)
    {
        return Date.from(time.atZone(ZoneId.systemDefault()).toInstant());
    }
}
