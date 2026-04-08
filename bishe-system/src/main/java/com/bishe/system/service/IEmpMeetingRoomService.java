package com.bishe.system.service;

import java.util.List;
import com.bishe.system.domain.EmpMeetingRoom;

public interface IEmpMeetingRoomService
{
    List<EmpMeetingRoom> selectEnabledMeetingRoomList();
}
