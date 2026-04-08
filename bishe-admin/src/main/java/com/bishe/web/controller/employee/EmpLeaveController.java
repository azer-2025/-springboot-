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
import com.bishe.common.utils.SecurityUtils;
import com.bishe.common.utils.poi.ExcelUtil;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.service.IEmpLeaveService;

@RestController
@RequestMapping("/employee/leave")
public class EmpLeaveController extends BaseController
{
    @Autowired
    private IEmpLeaveService leaveService;

    @PreAuthorize("@ss.hasPermi('employee:leave:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpLeave leave)
    {
        startPage();
        List<EmpLeave> list = leaveService.selectLeaveList(leave);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:export')")
    @Log(title = "请假审批", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmpLeave leave)
    {
        List<EmpLeave> list = leaveService.selectLeaveList(leave);
        ExcelUtil<EmpLeave> util = new ExcelUtil<>(EmpLeave.class);
        util.exportExcel(response, list, "请假数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:query')")
    @GetMapping("/{leaveId}")
    public AjaxResult getInfo(@PathVariable Long leaveId)
    {
        return success(leaveService.selectLeaveById(leaveId));
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:add')")
    @Log(title = "请假审批", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmpLeave leave)
    {
        leave.setCreateBy(getUsername());
        return toAjax(leaveService.insertLeave(leave));
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:edit')")
    @Log(title = "请假审批", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmpLeave leave)
    {
        leave.setUpdateBy(getUsername());
        return toAjax(leaveService.updateLeave(leave));
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:approve')")
    @Log(title = "请假审批", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody EmpLeave leave)
    {
        leave.setApproverId(SecurityUtils.getUserId());
        leave.setApproverName(getUsername());
        leave.setUpdateBy(getUsername());
        return toAjax(leaveService.reviewLeave(leave));
    }

    @PreAuthorize("@ss.hasPermi('employee:leave:remove')")
    @Log(title = "请假审批", businessType = BusinessType.DELETE)
    @DeleteMapping("/{leaveIds}")
    public AjaxResult remove(@PathVariable Long[] leaveIds)
    {
        return toAjax(leaveService.deleteLeaveByIds(leaveIds));
    }
}
