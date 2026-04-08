package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpEmployee;

public interface IEmpEmployeeService
{
    EmpEmployee selectEmployeeById(Long employeeId);

    EmpEmployee selectEmployeeByUserId(Long userId);

    List<EmpEmployee> selectEmployeeList(EmpEmployee employee);

    int insertEmployee(EmpEmployee employee);

    int updateEmployee(EmpEmployee employee);

    int deleteEmployeeByIds(Long[] employeeIds);

    String importEmployee(List<EmpEmployee> employees, boolean updateSupport, String operName);
}
