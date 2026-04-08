package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpLeave;

public interface IEmpLeaveService
{
    EmpLeave selectLeaveById(Long leaveId);

    List<EmpLeave> selectLeaveList(EmpLeave leave);

    int insertLeave(EmpLeave leave);

    int updateLeave(EmpLeave leave);

    int deleteLeaveByIds(Long[] leaveIds);

    int reviewLeave(EmpLeave leave);

    int cancelLeave(Long leaveId, Long employeeId, String operator);

    double selectApprovedLeaveDays(Long employeeId, String month);
}
