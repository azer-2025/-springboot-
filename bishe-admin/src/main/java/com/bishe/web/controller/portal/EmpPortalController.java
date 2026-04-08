package com.bishe.web.controller.portal;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bishe.common.annotation.Log;
import com.bishe.common.core.controller.BaseController;
import com.bishe.common.core.domain.AjaxResult;
import com.bishe.common.core.domain.entity.SysUser;
import com.bishe.common.core.page.TableDataInfo;
import com.bishe.common.enums.BusinessType;
import com.bishe.common.exception.ServiceException;
import com.bishe.common.utils.SecurityUtils;
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.domain.EmpMeeting;
import com.bishe.system.domain.EmpSalary;
import com.bishe.system.domain.EmpSuggestion;
import com.bishe.system.domain.SysNotice;
import com.bishe.system.service.IEmpAttendanceService;
import com.bishe.system.service.IEmpEmployeeService;
import com.bishe.system.service.IEmpLeaveService;
import com.bishe.system.service.IEmpMeetingService;
import com.bishe.system.service.IEmpMeetingRoomService;
import com.bishe.system.service.IEmpSalaryService;
import com.bishe.system.service.IEmpSuggestionService;
import com.bishe.system.service.ISysNoticeService;
import com.bishe.system.service.ISysUserService;

@RestController
@RequestMapping("/portal")
public class EmpPortalController extends BaseController
{
    @Autowired
    private IEmpEmployeeService employeeService;

    @Autowired
    private IEmpAttendanceService attendanceService;

    @Autowired
    private IEmpLeaveService leaveService;

    @Autowired
    private IEmpSalaryService salaryService;

    @Autowired
    private IEmpSuggestionService suggestionService;

    @Autowired
    private IEmpMeetingService meetingService;

    @Autowired
    private IEmpMeetingRoomService meetingRoomService;

    @Autowired
    private ISysNoticeService noticeService;

    @Autowired
    private ISysUserService userService;

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/home")
    public AjaxResult home()
    {
        EmpEmployee employee = getCurrentEmployee();
        String month = YearMonth.now().toString();
        EmpSalary salaryQuery = new EmpSalary();
        salaryQuery.setEmployeeId(employee.getEmployeeId());
        salaryQuery.setSalaryMonth(month);
        List<EmpSalary> salaries = salaryService.selectSalaryList(salaryQuery);

        EmpLeave leaveQuery = new EmpLeave();
        leaveQuery.setEmployeeId(employee.getEmployeeId());
        List<EmpLeave> leaves = leaveService.selectLeaveList(leaveQuery);

        EmpMeeting meetingQuery = new EmpMeeting();
        meetingQuery.setEmployeeId(employee.getEmployeeId());
        List<EmpMeeting> meetings = meetingService.selectMeetingList(meetingQuery);

        AjaxResult ajax = success();
        ajax.put("employee", employee);
        ajax.put("todayAttendance", attendanceService.selectTodayAttendance(employee.getEmployeeId()));
        ajax.put("pendingLeaveCount", leaves.stream().filter(item -> "0".equals(item.getStatus())).count());
        ajax.put("currentSalary", salaries.isEmpty() ? BigDecimal.ZERO : salaries.get(0).getActualSalary());
        ajax.put("upcomingMeetings", meetings.stream()
            .filter(item -> "0".equals(item.getStatus()) || "1".equals(item.getStatus()))
            .filter(item -> buildMeetingStart(item).isAfter(LocalDateTime.now()))
            .sorted(Comparator.comparing(this::buildMeetingStart))
            .limit(5)
            .collect(Collectors.toList()));
        return ajax;
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/profile")
    public AjaxResult profile()
    {
        SysUser user = userService.selectUserById(SecurityUtils.getUserId());
        AjaxResult ajax = success();
        ajax.put("user", user);
        ajax.put("employee", getCurrentEmployee());
        return ajax;
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/archive/list")
    public TableDataInfo archiveList(EmpEmployee employee)
    {
        startPage();
        return getDataTable(employeeService.selectEmployeeList(employee));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @PutMapping("/profile")
    public AjaxResult updateProfile(@RequestBody EmpEmployee employee)
    {
        EmpEmployee current = getCurrentEmployee();
        current.setEmployeeName(employee.getEmployeeName());
        current.setGender(employee.getGender());
        current.setPhoneNumber(employee.getPhoneNumber());
        current.setEmail(employee.getEmail());
        current.setEducation(employee.getEducation());
        current.setBirthday(employee.getBirthday());
        current.setAddress(employee.getAddress());
        current.setEmergencyContact(employee.getEmergencyContact());
        current.setEmergencyPhone(employee.getEmergencyPhone());
        current.setIntro(employee.getIntro());
        current.setUpdateBy(getUsername());
        return toAjax(employeeService.updateEmployee(current));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/attendance/list")
    public TableDataInfo attendanceList(EmpAttendance attendance)
    {
        attendance.setEmployeeId(getCurrentEmployee().getEmployeeId());
        startPage();
        return getDataTable(attendanceService.selectAttendanceList(attendance));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/attendance/today")
    public AjaxResult todayAttendance()
    {
        return success(attendanceService.selectTodayAttendance(getCurrentEmployee().getEmployeeId()));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "员工打卡", businessType = BusinessType.INSERT)
    @PostMapping("/attendance/check-in")
    public AjaxResult checkIn()
    {
        return success(attendanceService.clockIn(getCurrentEmployee().getEmployeeId(), getUsername()));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "员工打卡", businessType = BusinessType.UPDATE)
    @PostMapping("/attendance/check-out")
    public AjaxResult checkOut()
    {
        return success(attendanceService.clockOut(getCurrentEmployee().getEmployeeId(), getUsername()));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/leave/list")
    public TableDataInfo leaveList(EmpLeave leave)
    {
        leave.setEmployeeId(getCurrentEmployee().getEmployeeId());
        startPage();
        return getDataTable(leaveService.selectLeaveList(leave));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "请假申请", businessType = BusinessType.INSERT)
    @PostMapping("/leave")
    public AjaxResult addLeave(@RequestBody EmpLeave leave)
    {
        EmpEmployee employee = getCurrentEmployee();
        leave.setEmployeeId(employee.getEmployeeId());
        leave.setCreateBy(getUsername());
        return toAjax(leaveService.insertLeave(leave));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "请假申请", businessType = BusinessType.UPDATE)
    @PutMapping("/leave/cancel/{leaveId}")
    public AjaxResult cancelLeave(@PathVariable Long leaveId)
    {
        return toAjax(leaveService.cancelLeave(leaveId, getCurrentEmployee().getEmployeeId(), getUsername()));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/salary/list")
    public TableDataInfo salaryList(EmpSalary salary)
    {
        salary.setEmployeeId(getCurrentEmployee().getEmployeeId());
        startPage();
        return getDataTable(salaryService.selectSalaryList(salary));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/suggestion/list")
    public TableDataInfo suggestionList(EmpSuggestion suggestion)
    {
        suggestion.setEmployeeId(getCurrentEmployee().getEmployeeId());
        startPage();
        return getDataTable(suggestionService.selectSuggestionList(suggestion));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "建议提交", businessType = BusinessType.INSERT)
    @PostMapping("/suggestion")
    public AjaxResult addSuggestion(@RequestBody EmpSuggestion suggestion)
    {
        EmpEmployee employee = getCurrentEmployee();
        suggestion.setEmployeeId(employee.getEmployeeId());
        suggestion.setEmployeeName(employee.getEmployeeName());
        suggestion.setCreateBy(getUsername());
        return toAjax(suggestionService.insertSuggestion(suggestion));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "建议提交", businessType = BusinessType.DELETE)
    @DeleteMapping("/suggestion/{suggestionId}")
    public AjaxResult deleteSuggestion(@PathVariable Long suggestionId)
    {
        EmpSuggestion suggestion = suggestionService.selectSuggestionById(suggestionId);
        if (suggestion == null || !suggestion.getEmployeeId().equals(getCurrentEmployee().getEmployeeId()))
        {
            throw new ServiceException("建议记录不存在");
        }
        return toAjax(suggestionService.deleteSuggestionByIds(new Long[] { suggestionId }));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/notice/list")
    public TableDataInfo noticeList(SysNotice notice)
    {
        notice.setStatus("0");
        startPage();
        return getDataTable(noticeService.selectNoticeList(notice));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/meeting/list")
    public TableDataInfo meetingList(EmpMeeting meeting)
    {
        meeting.setEmployeeId(getCurrentEmployee().getEmployeeId());
        startPage();
        return getDataTable(meetingService.selectMeetingList(meeting));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @GetMapping("/meeting/rooms")
    public AjaxResult meetingRooms()
    {
        return success(meetingRoomService.selectEnabledMeetingRoomList());
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "会议预约", businessType = BusinessType.INSERT)
    @PostMapping("/meeting")
    public AjaxResult addMeeting(@RequestBody EmpMeeting meeting)
    {
        EmpEmployee employee = getCurrentEmployee();
        meeting.setEmployeeId(employee.getEmployeeId());
        meeting.setEmployeeName(employee.getEmployeeName());
        meeting.setCreateBy(getUsername());
        return toAjax(meetingService.insertMeeting(meeting));
    }

    @PreAuthorize("@ss.hasAnyRoles('admin,employee')")
    @Log(title = "会议预约", businessType = BusinessType.UPDATE)
    @PutMapping("/meeting/cancel/{meetingId}")
    public AjaxResult cancelMeeting(@PathVariable Long meetingId)
    {
        return toAjax(meetingService.cancelMeeting(meetingId, getCurrentEmployee().getEmployeeId(), getUsername()));
    }

    private EmpEmployee getCurrentEmployee()
    {
        EmpEmployee employee = employeeService.selectEmployeeByUserId(SecurityUtils.getUserId());
        if (employee == null)
        {
            throw new ServiceException("当前账号未建立员工档案");
        }
        return employee;
    }

    private LocalDateTime buildMeetingStart(EmpMeeting meeting)
    {
        LocalDate date = Instant.ofEpochMilli(meeting.getMeetingDate().getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime time = LocalTime.parse(String.valueOf(meeting.getStartTime()).substring(0, 5));
        return LocalDateTime.of(date, time);
    }
}
