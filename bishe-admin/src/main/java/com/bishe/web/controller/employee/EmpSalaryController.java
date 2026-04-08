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
import com.bishe.system.domain.EmpSalary;
import com.bishe.system.service.IEmpSalaryService;

@RestController
@RequestMapping("/employee/salary")
public class EmpSalaryController extends BaseController
{
    @Autowired
    private IEmpSalaryService salaryService;

    @PreAuthorize("@ss.hasPermi('employee:salary:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpSalary salary)
    {
        startPage();
        List<EmpSalary> list = salaryService.selectSalaryList(salary);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:export')")
    @Log(title = "薪资管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmpSalary salary)
    {
        List<EmpSalary> list = salaryService.selectSalaryList(salary);
        ExcelUtil<EmpSalary> util = new ExcelUtil<>(EmpSalary.class);
        util.exportExcel(response, list, "薪资数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:query')")
    @GetMapping("/{salaryId}")
    public AjaxResult getInfo(@PathVariable Long salaryId)
    {
        return success(salaryService.selectSalaryById(salaryId));
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:add')")
    @Log(title = "薪资管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmpSalary salary)
    {
        salary.setCreateBy(getUsername());
        return toAjax(salaryService.insertSalary(salary));
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:generate')")
    @Log(title = "薪资管理", businessType = BusinessType.OTHER)
    @PostMapping("/generate/{salaryMonth}")
    public AjaxResult generate(@PathVariable String salaryMonth)
    {
        return success("已生成 " + salaryService.generateSalary(salaryMonth, getUsername()) + " 条薪资记录");
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:issue')")
    @Log(title = "薪资管理", businessType = BusinessType.UPDATE)
    @PutMapping("/issue/{salaryId}")
    public AjaxResult issue(@PathVariable Long salaryId)
    {
        return toAjax(salaryService.issueSalary(salaryId, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:edit')")
    @Log(title = "薪资管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmpSalary salary)
    {
        salary.setUpdateBy(getUsername());
        return toAjax(salaryService.updateSalary(salary));
    }

    @PreAuthorize("@ss.hasPermi('employee:salary:remove')")
    @Log(title = "薪资管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{salaryIds}")
    public AjaxResult remove(@PathVariable Long[] salaryIds)
    {
        return toAjax(salaryService.deleteSalaryByIds(salaryIds));
    }
}
