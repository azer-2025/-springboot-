package com.bishe.system.mapper;

import java.util.List;
import com.bishe.system.domain.EmpMeeting;

public interface EmpMeetingMapper
{
    EmpMeeting selectMeetingById(Long meetingId);

    List<EmpMeeting> selectMeetingList(EmpMeeting meeting);

    int insertMeeting(EmpMeeting meeting);

    int updateMeeting(EmpMeeting meeting);

    int deleteMeetingByIds(Long[] meetingIds);
}
