package com.bishe.system.mapper;

import java.util.List;
import com.bishe.system.domain.EmpSuggestion;

public interface EmpSuggestionMapper
{
    EmpSuggestion selectSuggestionById(Long suggestionId);

    List<EmpSuggestion> selectSuggestionList(EmpSuggestion suggestion);

    int insertSuggestion(EmpSuggestion suggestion);

    int updateSuggestion(EmpSuggestion suggestion);

    int deleteSuggestionByIds(Long[] suggestionIds);
}
