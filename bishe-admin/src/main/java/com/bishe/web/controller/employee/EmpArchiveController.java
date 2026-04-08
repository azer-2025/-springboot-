package com.bishe.web.controller.employee;

import java.util.List;
import javax.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.bishe.common.annotation.Log;
import com.bishe.common.core.controller.BaseController;
import com.bishe.common.core.domain.AjaxResult;
import com.bishe.common.core.page.TableDataInfo;
import com.bishe.common.enums.BusinessType;
import com.bishe.common.utils.poi.ExcelUtil;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.service.IEmpEmployeeService;

@RestController
@RequestMapping("/employee/archive")
public class EmpArchiveController extends BaseController
{
    @Autowired
    private IEmpEmployeeService employeeService;

    @PreAuthorize("@ss.hasPermi('employee:archive:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpEmployee employee)
    {
        startPage();
        List<EmpEmployee> list = employeeService.selectEmployeeList(employee);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:export')")
    @Log(title = "员工档案", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, EmpEmployee employee)
    {
        List<EmpEmployee> list = employeeService.selectEmployeeList(employee);
        ExcelUtil<EmpEmployee> util = new ExcelUtil<>(EmpEmployee.class);
        util.exportExcel(response, list, "员工档案数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:import')")
    @Log(title = "员工档案", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(MultipartFile file, boolean updateSupport) throws Exception
    {
        ExcelUtil<EmpEmployee> util = new ExcelUtil<>(EmpEmployee.class);
        List<EmpEmployee> employees = util.importExcel(file.getInputStream());
        return success(employeeService.importEmployee(employees, updateSupport, getUsername()));
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:import')")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<EmpEmployee> util = new ExcelUtil<>(EmpEmployee.class);
        util.importTemplateExcel(response, "员工档案数据");
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:query')")
    @GetMapping("/{employeeId}")
    public AjaxResult getInfo(@PathVariable Long employeeId)
    {
        return success(employeeService.selectEmployeeById(employeeId));
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:add')")
    @Log(title = "员工档案", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody EmpEmployee employee)
    {
        employee.setCreateBy(getUsername());
        return toAjax(employeeService.insertEmployee(employee));
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:edit')")
    @Log(title = "员工档案", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody EmpEmployee employee)
    {
        employee.setUpdateBy(getUsername());
        return toAjax(employeeService.updateEmployee(employee));
    }

    @PreAuthorize("@ss.hasPermi('employee:archive:remove')")
    @Log(title = "员工档案", businessType = BusinessType.DELETE)
    @DeleteMapping("/{employeeIds}")
    public AjaxResult remove(@PathVariable Long[] employeeIds)
    {
        return toAjax(employeeService.deleteEmployeeByIds(employeeIds));
    }
}
