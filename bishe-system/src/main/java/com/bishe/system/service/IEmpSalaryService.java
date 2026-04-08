package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpSalary;

public interface IEmpSalaryService
{
    EmpSalary selectSalaryById(Long salaryId);

    List<EmpSalary> selectSalaryList(EmpSalary salary);

    int insertSalary(EmpSalary salary);

    int updateSalary(EmpSalary salary);

    int deleteSalaryByIds(Long[] salaryIds);

    int generateSalary(String salaryMonth, String operator);

    int issueSalary(Long salaryId, String operator);
}
