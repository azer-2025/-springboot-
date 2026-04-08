package com.bishe.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.bishe.system.domain.EmpSalary;

public interface EmpSalaryMapper
{
    EmpSalary selectSalaryById(Long salaryId);

    EmpSalary selectSalaryByEmployeeAndMonth(@Param("employeeId") Long employeeId, @Param("salaryMonth") String salaryMonth);

    List<EmpSalary> selectSalaryList(EmpSalary salary);

    int insertSalary(EmpSalary salary);

    int updateSalary(EmpSalary salary);

    int deleteSalaryByIds(Long[] salaryIds);
}
