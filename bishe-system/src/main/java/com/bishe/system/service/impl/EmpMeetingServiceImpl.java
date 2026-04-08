package com.bishe.system.service.impl;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.exception.ServiceException;
import com.bishe.common.utils.StringUtils;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpMeeting;
import com.bishe.system.domain.EmpMeetingRoom;
import com.bishe.system.mapper.EmpMeetingMapper;
import com.bishe.system.mapper.EmpMeetingRoomMapper;
import com.bishe.system.service.IEmpEmployeeService;
import com.bishe.system.service.IEmpMeetingService;

@Service
public class EmpMeetingServiceImpl implements IEmpMeetingService
{
    @Autowired
    private EmpMeetingMapper meetingMapper;

    @Autowired
    private IEmpEmployeeService employeeService;

    @Autowired
    private EmpMeetingRoomMapper meetingRoomMapper;

    @Override
    public EmpMeeting selectMeetingById(Long meetingId)
    {
        return meetingMapper.selectMeetingById(meetingId);
    }

    @Override
    public List<EmpMeeting> selectMeetingList(EmpMeeting meeting)
    {
        return meetingMapper.selectMeetingList(meeting);
    }

    @Override
    public int insertMeeting(EmpMeeting meeting)
    {
        normalizeMeeting(meeting);
        validateMeeting(meeting);
        ensureNoConflict(meeting);
        if (meeting.getStatus() == null)
        {
            meeting.setStatus("0");
        }
        return meetingMapper.insertMeeting(meeting);
    }

    @Override
    public int updateMeeting(EmpMeeting meeting)
    {
        EmpMeeting exists = meetingMapper.selectMeetingById(meeting.getMeetingId());
        if (exists == null)
        {
            throw new ServiceException("会议记录不存在");
        }
        if ("3".equals(exists.getStatus()) || "4".equals(exists.getStatus()))
        {
            throw new ServiceException("已完成或已取消的会议不允许修改");
        }
        normalizeMeeting(meeting);
        validateMeeting(meeting);
        ensureNoConflict(meeting);
        boolean coreChanged = hasMeetingCoreChanged(meeting, exists);
        if (!"0".equals(exists.getStatus()) && coreChanged)
        {
            meeting.setStatus("0");
            meeting.setApproveRemark(null);
            meeting.setApprovedBy(null);
            meeting.setApprovedTime(null);
        }
        else
        {
            meeting.setStatus(exists.getStatus());
            meeting.setApproveRemark(exists.getApproveRemark());
            meeting.setApprovedBy(exists.getApprovedBy());
            meeting.setApprovedTime(exists.getApprovedTime());
        }
        return meetingMapper.updateMeeting(meeting);
    }

    @Override
    public int deleteMeetingByIds(Long[] meetingIds)
    {
        for (Long meetingId : meetingIds)
        {
            EmpMeeting exists = meetingMapper.selectMeetingById(meetingId);
            if (exists == null)
            {
                continue;
            }
            if ("1".equals(exists.getStatus()) || "3".equals(exists.getStatus()))
            {
                throw new ServiceException("已通过或已完成的会议记录不允许删除");
            }
        }
        return meetingMapper.deleteMeetingByIds(meetingIds);
    }

    @Override
    public int reviewMeeting(EmpMeeting meeting)
    {
        EmpMeeting exists = meetingMapper.selectMeetingById(meeting.getMeetingId());
        if (exists == null)
        {
            throw new ServiceException("会议记录不存在");
        }
        if (!"0".equals(exists.getStatus()))
        {
            throw new ServiceException("只有待审批的会议才能处理");
        }
        if (!"1".equals(meeting.getStatus()) && !"2".equals(meeting.getStatus()))
        {
            throw new ServiceException("会议审批结果只能为通过或驳回");
        }
        if ("1".equals(meeting.getStatus()) && buildMeetingDateTime(exists.getMeetingDate(), exists.getEndTime()).isBefore(LocalDateTime.now()))
        {
            throw new ServiceException("已结束的会议不能再审批通过");
        }
        exists.setStatus(meeting.getStatus());
        exists.setApproveRemark(meeting.getApproveRemark());
        exists.setApprovedBy(meeting.getApprovedBy());
        exists.setApprovedTime(new Date());
        exists.setUpdateBy(meeting.getUpdateBy());
        return meetingMapper.updateMeeting(exists);
    }

    @Override
    public int cancelMeeting(Long meetingId, Long employeeId, String operator)
    {
        EmpMeeting meeting = meetingMapper.selectMeetingById(meetingId);
        if (meeting == null || !meeting.getEmployeeId().equals(employeeId))
        {
            throw new ServiceException("会议记录不存在");
        }
        if ("3".equals(meeting.getStatus()))
        {
            throw new ServiceException("会议已结束，无法取消");
        }
        if ("2".equals(meeting.getStatus()) || "4".equals(meeting.getStatus()))
        {
            throw new ServiceException("当前会议状态不允许取消");
        }
        if (buildMeetingDateTime(meeting.getMeetingDate(), meeting.getStartTime()).isBefore(LocalDateTime.now()))
        {
            throw new ServiceException("会议已开始，无法取消");
        }
        meeting.setStatus("4");
        meeting.setUpdateBy(operator);
        return meetingMapper.updateMeeting(meeting);
    }

    private void validateMeeting(EmpMeeting meeting)
    {
        if (meeting == null || meeting.getEmployeeId() == null)
        {
            throw new ServiceException("会议预约必须关联员工");
        }
        if (StringUtils.isBlank(meeting.getSubject()))
        {
            throw new ServiceException("会议主题不能为空");
        }
        if (StringUtils.isBlank(meeting.getMeetingRoom()))
        {
            throw new ServiceException("会议室不能为空");
        }
        EmpMeetingRoom meetingRoom = meetingRoomMapper.selectEnabledMeetingRoomByRoomName(meeting.getMeetingRoom());
        if (meetingRoom == null)
        {
            throw new ServiceException("请从系统会议室列表中选择会议室");
        }
        if (StringUtils.isBlank(meeting.getAttendeeNames()))
        {
            throw new ServiceException("参会人员不能为空");
        }
        if (meeting.getMeetingDate() == null || meeting.getStartTime() == null || meeting.getEndTime() == null)
        {
            throw new ServiceException("会议时间不能为空");
        }
        if (meeting.getStartTime().compareTo(meeting.getEndTime()) >= 0)
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        EmpEmployee employee = employeeService.selectEmployeeById(meeting.getEmployeeId());
        if (employee == null)
        {
            throw new ServiceException("员工档案不存在");
        }
        LocalDate meetingDay = LocalDateTime.ofInstant(Instant.ofEpochMilli(meeting.getMeetingDate().getTime()), ZoneId.systemDefault()).toLocalDate();
        if (employee.getEntryDate() != null)
        {
            LocalDate entryDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(employee.getEntryDate().getTime()), ZoneId.systemDefault()).toLocalDate();
            if (meetingDay.isBefore(entryDate))
            {
                throw new ServiceException("会议日期不能早于员工入职日期");
            }
        }
        if (employee.getDepartureDate() != null)
        {
            LocalDate departureDate = LocalDateTime.ofInstant(Instant.ofEpochMilli(employee.getDepartureDate().getTime()), ZoneId.systemDefault()).toLocalDate();
            if (meetingDay.isAfter(departureDate))
            {
                throw new ServiceException("离职员工不能预约离职日期之后的会议");
            }
        }
        LocalDateTime startTime = buildMeetingDateTime(meeting.getMeetingDate(), meeting.getStartTime());
        LocalDateTime endTime = buildMeetingDateTime(meeting.getMeetingDate(), meeting.getEndTime());
        if (!startTime.isBefore(endTime))
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        if (startTime.isBefore(LocalDateTime.now()))
        {
            throw new ServiceException("不能预约当前时间之前的会议");
        }
    }

    private void ensureNoConflict(EmpMeeting meeting)
    {
        EmpMeeting query = new EmpMeeting();
        query.setMeetingDate(meeting.getMeetingDate());
        query.setMeetingRoom(meeting.getMeetingRoom());
        List<EmpMeeting> meetings = meetingMapper.selectMeetingList(query);
        for (EmpMeeting item : meetings)
        {
            if (meeting.getMeetingId() != null && meeting.getMeetingId().equals(item.getMeetingId()))
            {
                continue;
            }
            if ("2".equals(item.getStatus()) || "4".equals(item.getStatus()))
            {
                continue;
            }
            boolean overlap = meeting.getStartTime().compareTo(item.getEndTime()) < 0 && meeting.getEndTime().compareTo(item.getStartTime()) > 0;
            if (overlap)
            {
                throw new ServiceException("同一会议室当前时间段已被预约");
            }
        }
    }

    private void normalizeMeeting(EmpMeeting meeting)
    {
        if (meeting == null)
        {
            return;
        }
        meeting.setSubject(StringUtils.trim(meeting.getSubject()));
        meeting.setMeetingRoom(StringUtils.trim(meeting.getMeetingRoom()));
        meeting.setAttendeeNames(StringUtils.trim(meeting.getAttendeeNames()));
        meeting.setMeetingLink(StringUtils.trim(meeting.getMeetingLink()));
        meeting.setContent(StringUtils.trim(meeting.getContent()));
    }

    private LocalDateTime buildMeetingDateTime(Date meetingDate, String meetingTime)
    {
        LocalDate localDate = Instant.ofEpochMilli(meetingDate.getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalTime localTime = LocalTime.parse(StringUtils.substring(meetingTime, 0, 5));
        return LocalDateTime.of(localDate, localTime);
    }

    private boolean hasMeetingCoreChanged(EmpMeeting meeting, EmpMeeting exists)
    {
        return !Objects.equals(meeting.getEmployeeId(), exists.getEmployeeId())
            || !StringUtils.equals(meeting.getSubject(), exists.getSubject())
            || !Objects.equals(meeting.getMeetingDate(), exists.getMeetingDate())
            || !StringUtils.equals(meeting.getStartTime(), exists.getStartTime())
            || !StringUtils.equals(meeting.getEndTime(), exists.getEndTime())
            || !StringUtils.equals(meeting.getMeetingRoom(), exists.getMeetingRoom())
            || !StringUtils.equals(meeting.getAttendeeNames(), exists.getAttendeeNames())
            || !StringUtils.equals(meeting.getMeetingLink(), exists.getMeetingLink())
            || !StringUtils.equals(meeting.getContent(), exists.getContent());
    }
}
