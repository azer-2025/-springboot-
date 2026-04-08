package com.bishe.system.mapper;

import java.util.List;
import com.bishe.system.domain.EmpMeetingRoom;

public interface EmpMeetingRoomMapper
{
    List<EmpMeetingRoom> selectMeetingRoomList(EmpMeetingRoom room);

    EmpMeetingRoom selectEnabledMeetingRoomByRoomName(String roomName);
}
