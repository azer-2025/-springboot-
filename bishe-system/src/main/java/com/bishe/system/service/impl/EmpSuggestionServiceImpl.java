package com.bishe.system.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.exception.ServiceException;
import com.bishe.common.utils.StringUtils;
import com.bishe.system.domain.EmpSuggestion;
import com.bishe.system.mapper.EmpSuggestionMapper;
import com.bishe.system.service.IEmpSuggestionService;

@Service
public class EmpSuggestionServiceImpl implements IEmpSuggestionService
{
    @Autowired
    private EmpSuggestionMapper suggestionMapper;

    @Override
    public EmpSuggestion selectSuggestionById(Long suggestionId)
    {
        return suggestionMapper.selectSuggestionById(suggestionId);
    }

    @Override
    public List<EmpSuggestion> selectSuggestionList(EmpSuggestion suggestion)
    {
        return suggestionMapper.selectSuggestionList(suggestion);
    }

    @Override
    public int insertSuggestion(EmpSuggestion suggestion)
    {
        validateSuggestion(suggestion);
        if (suggestion.getStatus() == null)
        {
            suggestion.setStatus("0");
        }
        return suggestionMapper.insertSuggestion(suggestion);
    }

    @Override
    public int updateSuggestion(EmpSuggestion suggestion)
    {
        validateSuggestion(suggestion);
        EmpSuggestion exists = suggestionMapper.selectSuggestionById(suggestion.getSuggestionId());
        if (exists == null)
        {
            throw new ServiceException("建议记录不存在");
        }
        if (!"0".equals(exists.getStatus()))
        {
            throw new ServiceException("已回复或已关闭的建议不允许再修改内容");
        }
        suggestion.setReplyBy(null);
        suggestion.setReplyTime(null);
        suggestion.setReplyContent(null);
        suggestion.setStatus(exists.getStatus());
        return suggestionMapper.updateSuggestion(suggestion);
    }

    @Override
    public int deleteSuggestionByIds(Long[] suggestionIds)
    {
        for (Long suggestionId : suggestionIds)
        {
            EmpSuggestion exists = suggestionMapper.selectSuggestionById(suggestionId);
            if (exists == null)
            {
                continue;
            }
            if (!"0".equals(exists.getStatus()))
            {
                throw new ServiceException("已回复或已关闭的建议不允许删除");
            }
        }
        return suggestionMapper.deleteSuggestionByIds(suggestionIds);
    }

    @Override
    public int replySuggestion(EmpSuggestion suggestion)
    {
        EmpSuggestion exists = suggestionMapper.selectSuggestionById(suggestion.getSuggestionId());
        if (exists == null)
        {
            throw new ServiceException("建议记录不存在");
        }
        if (!"0".equals(exists.getStatus()))
        {
            throw new ServiceException("当前建议状态不允许重复处理");
        }
        if (StringUtils.isBlank(suggestion.getReplyContent()))
        {
            throw new ServiceException("回复内容不能为空");
        }
        if (suggestion.getStatus() != null && !"1".equals(suggestion.getStatus()) && !"2".equals(suggestion.getStatus()))
        {
            throw new ServiceException("建议处理结果只能为已回复或已关闭");
        }
        exists.setReplyContent(suggestion.getReplyContent());
        exists.setReplyBy(suggestion.getReplyBy());
        exists.setReplyTime(new Date());
        exists.setStatus(suggestion.getStatus() == null ? "1" : suggestion.getStatus());
        exists.setUpdateBy(suggestion.getUpdateBy());
        return suggestionMapper.updateSuggestion(exists);
    }

    private void validateSuggestion(EmpSuggestion suggestion)
    {
        if (suggestion == null || suggestion.getEmployeeId() == null)
        {
            throw new ServiceException("建议必须关联员工");
        }
        if (StringUtils.isBlank(suggestion.getSuggestionType()))
        {
            throw new ServiceException("建议类型不能为空");
        }
        if (StringUtils.isBlank(suggestion.getTitle()))
        {
            throw new ServiceException("建议标题不能为空");
        }
        if (StringUtils.isBlank(suggestion.getContent()))
        {
            throw new ServiceException("建议内容不能为空");
        }
    }
}
