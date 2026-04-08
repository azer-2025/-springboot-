package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpAttendance;

public interface IEmpAttendanceService
{
    EmpAttendance selectAttendanceById(Long attendanceId);

    List<EmpAttendance> selectAttendanceList(EmpAttendance attendance);

    int insertAttendance(EmpAttendance attendance);

    int updateAttendance(EmpAttendance attendance);

    int deleteAttendanceByIds(Long[] attendanceIds);

    EmpAttendance clockIn(Long employeeId, String operator);

    EmpAttendance clockOut(Long employeeId, String operator);

    EmpAttendance selectTodayAttendance(Long employeeId);
}
