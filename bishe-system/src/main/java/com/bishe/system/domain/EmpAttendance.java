package com.bishe.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.bishe.common.annotation.Excel;
import com.bishe.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

public class EmpAttendance extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long attendanceId;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private Long deptId;
    private String deptName;
    private String month;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "考勤日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date attendanceDate;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "上班打卡", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date checkInTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "下班打卡", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date checkOutTime;
    @Excel(name = "考勤状态", dictType = "emp_attendance_status")
    private String status;
    @Excel(name = "迟到分钟")
    private Integer lateMinutes;
    @Excel(name = "早退分钟")
    private Integer earlyLeaveMinutes;
    @Excel(name = "加班时长")
    private BigDecimal overtimeHours;
    @Excel(name = "工作时长")
    private BigDecimal workHours;
    private String source;

    public Long getAttendanceId() { return attendanceId; }
    public void setAttendanceId(Long attendanceId) { this.attendanceId = attendanceId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
    public Date getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(Date attendanceDate) { this.attendanceDate = attendanceDate; }
    public Date getCheckInTime() { return checkInTime; }
    public void setCheckInTime(Date checkInTime) { this.checkInTime = checkInTime; }
    public Date getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(Date checkOutTime) { this.checkOutTime = checkOutTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getLateMinutes() { return lateMinutes; }
    public void setLateMinutes(Integer lateMinutes) { this.lateMinutes = lateMinutes; }
    public Integer getEarlyLeaveMinutes() { return earlyLeaveMinutes; }
    public void setEarlyLeaveMinutes(Integer earlyLeaveMinutes) { this.earlyLeaveMinutes = earlyLeaveMinutes; }
    public BigDecimal getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(BigDecimal overtimeHours) { this.overtimeHours = overtimeHours; }
    public BigDecimal getWorkHours() { return workHours; }
    public void setWorkHours(BigDecimal workHours) { this.workHours = workHours; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
}
