package com.bishe.system.mapper;

import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.bishe.system.domain.EmpAttendance;

public interface EmpAttendanceMapper
{
    EmpAttendance selectAttendanceById(Long attendanceId);

    EmpAttendance selectAttendanceByEmployeeAndDate(@Param("employeeId") Long employeeId, @Param("attendanceDate") Date attendanceDate);

    List<EmpAttendance> selectAttendanceList(EmpAttendance attendance);

    int insertAttendance(EmpAttendance attendance);

    int updateAttendance(EmpAttendance attendance);

    int deleteAttendanceByIds(Long[] attendanceIds);
}
