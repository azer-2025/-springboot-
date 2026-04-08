package com.bishe.system.domain;

import java.math.BigDecimal;
import java.util.Date;
import com.bishe.common.annotation.Excel;
import com.bishe.common.annotation.Excel.ColumnType;
import com.bishe.common.annotation.Excel.Type;
import com.bishe.common.core.domain.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;

public class EmpEmployee extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long employeeId;
    @Excel(name = "系统用户ID", type = Type.IMPORT, cellType = ColumnType.NUMERIC)
    private Long userId;
    @Excel(name = "员工编号")
    private String employeeNo;
    @Excel(name = "员工姓名")
    private String employeeName;
    @Excel(name = "性别", dictType = "sys_user_sex")
    private String gender;
    @Excel(name = "部门ID", type = Type.IMPORT, cellType = ColumnType.NUMERIC)
    private Long deptId;
    @Excel(name = "岗位ID", type = Type.IMPORT, cellType = ColumnType.NUMERIC)
    private Long postId;
    @Excel(name = "手机号", cellType = ColumnType.TEXT)
    private String phoneNumber;
    @Excel(name = "邮箱")
    private String email;
    @Excel(name = "身份证号", cellType = ColumnType.TEXT)
    private String idCard;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "入职日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date entryDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "转正日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date regularDate;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "离职日期", width = 20, dateFormat = "yyyy-MM-dd")
    private Date departureDate;
    @Excel(name = "员工状态", dictType = "emp_employee_status")
    private String status;
    @Excel(name = "基础薪资")
    private BigDecimal baseSalary;
    @Excel(name = "学历")
    private String education;
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "生日", width = 20, dateFormat = "yyyy-MM-dd")
    private Date birthday;
    @Excel(name = "联系地址")
    private String address;
    @Excel(name = "紧急联系人")
    private String emergencyContact;
    @Excel(name = "紧急联系电话", cellType = ColumnType.TEXT)
    private String emergencyPhone;
    @Excel(name = "电子档案")
    private String archiveFiles;
    @Excel(name = "部门名称", type = Type.EXPORT)
    private String deptName;
    @Excel(name = "岗位名称", type = Type.EXPORT)
    private String postName;
    private String avatar;
    private String intro;

    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getEmployeeNo() { return employeeNo; }
    public void setEmployeeNo(String employeeNo) { this.employeeNo = employeeNo; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public Long getDeptId() { return deptId; }
    public void setDeptId(Long deptId) { this.deptId = deptId; }
    public Long getPostId() { return postId; }
    public void setPostId(Long postId) { this.postId = postId; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getIdCard() { return idCard; }
    public void setIdCard(String idCard) { this.idCard = idCard; }
    public Date getEntryDate() { return entryDate; }
    public void setEntryDate(Date entryDate) { this.entryDate = entryDate; }
    public Date getRegularDate() { return regularDate; }
    public void setRegularDate(Date regularDate) { this.regularDate = regularDate; }
    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }
    public Date getBirthday() { return birthday; }
    public void setBirthday(Date birthday) { this.birthday = birthday; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(String emergencyContact) { this.emergencyContact = emergencyContact; }
    public String getEmergencyPhone() { return emergencyPhone; }
    public void setEmergencyPhone(String emergencyPhone) { this.emergencyPhone = emergencyPhone; }
    public String getArchiveFiles() { return archiveFiles; }
    public void setArchiveFiles(String archiveFiles) { this.archiveFiles = archiveFiles; }
    public String getDeptName() { return deptName; }
    public void setDeptName(String deptName) { this.deptName = deptName; }
    public String getPostName() { return postName; }
    public void setPostName(String postName) { this.postName = postName; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getIntro() { return intro; }
    public void setIntro(String intro) { this.intro = intro; }
}
