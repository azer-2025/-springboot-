package com.bishe.system.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.bishe.system.domain.EmpLeave;

public interface EmpLeaveMapper
{
    EmpLeave selectLeaveById(Long leaveId);

    List<EmpLeave> selectLeaveList(EmpLeave leave);

    int insertLeave(EmpLeave leave);

    int updateLeave(EmpLeave leave);

    int deleteLeaveByIds(Long[] leaveIds);

    Double selectApprovedLeaveDays(@Param("employeeId") Long employeeId, @Param("month") String month);
}
