package com.bishe.system.mapper;

import java.util.List;
import com.bishe.system.domain.EmpEmployee;

public interface EmpEmployeeMapper
{
    EmpEmployee selectEmployeeById(Long employeeId);

    EmpEmployee selectEmployeeByUserId(Long userId);

    EmpEmployee selectEmployeeByEmployeeNo(String employeeNo);

    List<EmpEmployee> selectEmployeeList(EmpEmployee employee);

    int insertEmployee(EmpEmployee employee);

    int updateEmployee(EmpEmployee employee);

    int deleteEmployeeByIds(Long[] employeeIds);
}
