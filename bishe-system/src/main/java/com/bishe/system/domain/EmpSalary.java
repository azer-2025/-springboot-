package com.bishe.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.bishe.common.annotation.Excel;
import com.bishe.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

public class EmpSalary extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long salaryId;
    private Long employeeId;
    private String employeeNo;
    private String employeeName;
    private String deptName;
    @Excel(name = "薪资月份")
    private String salaryMonth;
    @Excel(name = "基础薪资")
    private BigDecimal baseSalary;
    @Excel(name = "出勤天数")
    private Integer attendanceDays;
    @Excel(name = "请假天数")
    private BigDecimal leaveDays;
    @Excel(name = "加班时长")
    private BigDecimal overtimeHours;
    @Excel(name = "出勤奖金")
    private BigDecimal attendanceBonus;
    @Excel(name = "请假扣款")
    private BigDecimal leaveDeduction;
    @Excel(name = "加班工资")
    private BigDecimal overtimePay;
    @Excel(name = "应发工资")
    private BigDecimal shouldSalary;
    @Excel(name = "实发工资")
    private BigDecimal actualSalary;
    @Excel(name = "发放状态", dictType = "emp_salary_status")
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "发放时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date issueDate;

    public Long getSalaryId() { return salaryId; }
    public void setSalaryId(Long salaryId) { this.salaryId = salaryId; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getSalaryMonth() { return salaryMonth; }
    public void setSalaryMonth(String salaryMonth) { this.salaryMonth = salaryMonth; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public Integer getAttendanceDays() { return attendanceDays; }
    public void setAttendanceDays(Integer attendanceDays) { this.attendanceDays = attendanceDays; }
    public BigDecimal getLeaveDays() { return leaveDays; }
    public void setLeaveDays(BigDecimal leaveDays) { this.leaveDays = leaveDays; }
    public BigDecimal getOvertimeHours() { return overtimeHours; }
    public void setOvertimeHours(BigDecimal overtimeHours) { this.overtimeHours = overtimeHours; }
    public BigDecimal getAttendanceBonus() { return attendanceBonus; }
    public void setAttendanceBonus(BigDecimal attendanceBonus) { this.attendanceBonus = attendanceBonus; }
    public BigDecimal getLeaveDeduction() { return leaveDeduction; }
    public void setLeaveDeduction(BigDecimal leaveDeduction) { this.leaveDeduction = leaveDeduction; }
    public BigDecimal getOvertimePay() { return overtimePay; }
    public void setOvertimePay(BigDecimal overtimePay) { this.overtimePay = overtimePay; }
    public BigDecimal getShouldSalary() { return shouldSalary; }
    public void setShouldSalary(BigDecimal shouldSalary) { this.shouldSalary = shouldSalary; }
    public BigDecimal getActualSalary() { return actualSalary; }
    public void setActualSalary(BigDecimal actualSalary) { this.actualSalary = actualSalary; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getIssueDate() { return issueDate; }
    public void setIssueDate(Date issueDate) { this.issueDate = issueDate; }
}
