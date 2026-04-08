package com.bishe.web.controller.employee;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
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
import com.bishe.common.core.page.TableDataInfo;
import com.bishe.common.enums.BusinessType;
import com.bishe.common.utils.poi.ExcelUtil;
import com.bishe.system.domain.EmpMeeting;
import com.bishe.system.service.IEmpMeetingRoomService;
import com.bishe.system.service.IEmpMeetingService;

@RestController
@RequestMapping("/employee/meeting")
public class EmpMeetingController extends BaseController
{
    @Autowired
    private IEmpMeetingService meetingService;

    @Autowired
    private IEmpMeetingRoomService meetingRoomService;

    @PreAuthorize("@ss.hasPermi('employee:meeting:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpMeeting meeting)
    {
        startPage();
        List<EmpMeeting> list = meetingService.selectMeetingList(meeting);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:list')")
    @GetMapping("/rooms")
    public AjaxResult rooms()
    {
        return success(meetingRoomService.selectEnabledMeetingRoomList());
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:export')")
    @Log(title = "会议管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmpMeeting meeting)
    {
        List<EmpMeeting> list = meetingService.selectMeetingList(meeting);
        ExcelUtil<EmpMeeting> util = new ExcelUtil<>(EmpMeeting.class);
        util.exportExcel(response, list, "会议预约数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:query')")
    @GetMapping("/{meetingId}")
    public AjaxResult getInfo(@PathVariable Long meetingId)
    {
        return success(meetingService.selectMeetingById(meetingId));
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:add')")
    @Log(title = "会议管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmpMeeting meeting)
    {
        meeting.setCreateBy(getUsername());
        return toAjax(meetingService.insertMeeting(meeting));
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:edit')")
    @Log(title = "会议管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmpMeeting meeting)
    {
        meeting.setUpdateBy(getUsername());
        return toAjax(meetingService.updateMeeting(meeting));
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:review')")
    @Log(title = "会议管理", businessType = BusinessType.UPDATE)
    @PutMapping("/review")
    public AjaxResult review(@RequestBody EmpMeeting meeting)
    {
        meeting.setApprovedBy(getUsername());
        meeting.setUpdateBy(getUsername());
        return toAjax(meetingService.reviewMeeting(meeting));
    }

    @PreAuthorize("@ss.hasPermi('employee:meeting:remove')")
    @Log(title = "会议管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{meetingIds}")
    public AjaxResult remove(@PathVariable Long[] meetingIds)
    {
        return toAjax(meetingService.deleteMeetingByIds(meetingIds));
    }
}
