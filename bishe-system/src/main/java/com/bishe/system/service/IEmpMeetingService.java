package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpMeeting;

public interface IEmpMeetingService
{
    EmpMeeting selectMeetingById(Long meetingId);

    List<EmpMeeting> selectMeetingList(EmpMeeting meeting);

    int insertMeeting(EmpMeeting meeting);

    int updateMeeting(EmpMeeting meeting);

    int deleteMeetingByIds(Long[] meetingIds);

    int reviewMeeting(EmpMeeting meeting);

    int cancelMeeting(Long meetingId, Long employeeId, String operator);
}
