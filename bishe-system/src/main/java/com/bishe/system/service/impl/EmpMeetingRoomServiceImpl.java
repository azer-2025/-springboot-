package com.bishe.system.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.system.domain.EmpMeetingRoom;
import com.bishe.system.mapper.EmpMeetingRoomMapper;
import com.bishe.system.service.IEmpMeetingRoomService;

@Service
public class EmpMeetingRoomServiceImpl implements IEmpMeetingRoomService
{
    @Autowired
    private EmpMeetingRoomMapper meetingRoomMapper;

    @Override
    public List<EmpMeetingRoom> selectEnabledMeetingRoomList()
    {
        EmpMeetingRoom query = new EmpMeetingRoom();
        query.setStatus("0");
        return meetingRoomMapper.selectMeetingRoomList(query);
    }
}
