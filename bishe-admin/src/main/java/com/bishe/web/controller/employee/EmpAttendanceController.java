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
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.service.IEmpAttendanceService;

@RestController
@RequestMapping("/employee/attendance")
public class EmpAttendanceController extends BaseController
{
    @Autowired
    private IEmpAttendanceService attendanceService;

    @PreAuthorize("@ss.hasPermi('employee:attendance:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpAttendance attendance)
    {
        startPage();
        List<EmpAttendance> list = attendanceService.selectAttendanceList(attendance);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:attendance:export')")
    @Log(title = "考勤记录", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmpAttendance attendance)
    {
        List<EmpAttendance> list = attendanceService.selectAttendanceList(attendance);
        ExcelUtil<EmpAttendance> util = new ExcelUtil<>(EmpAttendance.class);
        util.exportExcel(response, list, "考勤数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:attendance:query')")
    @GetMapping("/{attendanceId}")
    public AjaxResult getInfo(@PathVariable Long attendanceId)
    {
        return success(attendanceService.selectAttendanceById(attendanceId));
    }

    @PreAuthorize("@ss.hasPermi('employee:attendance:add')")
    @Log(title = "考勤记录", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmpAttendance attendance)
    {
        attendance.setCreateBy(getUsername());
        return toAjax(attendanceService.insertAttendance(attendance));
    }

    @PreAuthorize("@ss.hasPermi('employee:attendance:edit')")
    @Log(title = "考勤记录", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmpAttendance attendance)
    {
        attendance.setUpdateBy(getUsername());
        return toAjax(attendanceService.updateAttendance(attendance));
    }

    @PreAuthorize("@ss.hasPermi('employee:attendance:remove')")
    @Log(title = "考勤记录", businessType = BusinessType.DELETE)
    @DeleteMapping("/{attendanceIds}")
    public AjaxResult remove(@PathVariable Long[] attendanceIds)
    {
        return toAjax(attendanceService.deleteAttendanceByIds(attendanceIds));
    }
}
