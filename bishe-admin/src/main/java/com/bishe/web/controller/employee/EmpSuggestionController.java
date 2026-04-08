package com.bishe.web.controller.employee;

import java.util.List;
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
import com.bishe.system.domain.EmpSuggestion;
import com.bishe.system.service.IEmpSuggestionService;

@RestController
@RequestMapping("/employee/suggestion")
public class EmpSuggestionController extends BaseController
{
    @Autowired
    private IEmpSuggestionService suggestionService;

    @PreAuthorize("@ss.hasPermi('employee:suggestion:list')")
    @GetMapping("/list")
    public TableDataInfo list(EmpSuggestion suggestion)
    {
        startPage();
        List<EmpSuggestion> list = suggestionService.selectSuggestionList(suggestion);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('employee:suggestion:query')")
    @GetMapping("/{suggestionId}")
    public AjaxResult getInfo(@PathVariable Long suggestionId)
    {
        return success(suggestionService.selectSuggestionById(suggestionId));
    }

    @PreAuthorize("@ss.hasPermi('employee:suggestion:add')")
    @Log(title = "建议管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody EmpSuggestion suggestion)
    {
        suggestion.setCreateBy(getUsername());
        return toAjax(suggestionService.insertSuggestion(suggestion));
    }

    @PreAuthorize("@ss.hasPermi('employee:suggestion:edit')")
    @Log(title = "建议管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody EmpSuggestion suggestion)
    {
        suggestion.setUpdateBy(getUsername());
        return toAjax(suggestionService.updateSuggestion(suggestion));
    }

    @PreAuthorize("@ss.hasPermi('employee:suggestion:reply')")
    @Log(title = "建议管理", businessType = BusinessType.UPDATE)
    @PutMapping("/reply")
    public AjaxResult reply(@RequestBody EmpSuggestion suggestion)
    {
        suggestion.setReplyBy(getUsername());
        suggestion.setUpdateBy(getUsername());
        return toAjax(suggestionService.replySuggestion(suggestion));
    }

    @PreAuthorize("@ss.hasPermi('employee:suggestion:remove')")
    @Log(title = "建议管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{suggestionIds}")
    public AjaxResult remove(@PathVariable Long[] suggestionIds)
    {
        return toAjax(suggestionService.deleteSuggestionByIds(suggestionIds));
    }
}
