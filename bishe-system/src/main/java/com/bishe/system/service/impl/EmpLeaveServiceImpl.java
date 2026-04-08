package com.bishe.system.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.exception.ServiceException;
import com.bishe.common.utils.StringUtils;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.mapper.EmpLeaveMapper;
import com.bishe.system.service.IEmpLeaveService;
import com.bishe.system.service.IEmpEmployeeService;

@Service
public class EmpLeaveServiceImpl implements IEmpLeaveService
{
    @Autowired
    private EmpLeaveMapper leaveMapper;

    @Autowired
    private IEmpEmployeeService employeeService;

    @Override
    public EmpLeave selectLeaveById(Long leaveId)
    {
        return leaveMapper.selectLeaveById(leaveId);
    }

    @Override
    public List<EmpLeave> selectLeaveList(EmpLeave leave)
    {
        return leaveMapper.selectLeaveList(leave);
    }

    @Override
    public int insertLeave(EmpLeave leave)
    {
        validateAndFillLeaveDays(leave);
        ensureNoLeaveOverlap(leave);
        if (leave.getStatus() == null)
        {
            leave.setStatus("0");
        }
        return leaveMapper.insertLeave(leave);
    }

    @Override
    public int updateLeave(EmpLeave leave)
    {
        EmpLeave exists = leaveMapper.selectLeaveById(leave.getLeaveId());
        if (exists == null)
        {
            throw new ServiceException("请假记录不存在");
        }
        if ("3".equals(exists.getStatus()))
        {
            throw new ServiceException("已撤销的请假记录不允许再修改");
        }
        validateAndFillLeaveDays(leave);
        ensureNoLeaveOverlap(leave);
        boolean coreChanged = hasLeaveCoreChanged(leave, exists);
        if (!"0".equals(exists.getStatus()) && coreChanged)
        {
            leave.setStatus("0");
            leave.setApproverId(null);
            leave.setApproverName(null);
            leave.setApproveTime(null);
            leave.setApproveRemark(null);
        }
        else
        {
            leave.setStatus(exists.getStatus());
            leave.setApproverId(exists.getApproverId());
            leave.setApproverName(exists.getApproverName());
            leave.setApproveTime(exists.getApproveTime());
            leave.setApproveRemark(exists.getApproveRemark());
        }
        return leaveMapper.updateLeave(leave);
    }

    @Override
    public int deleteLeaveByIds(Long[] leaveIds)
    {
        for (Long leaveId : leaveIds)
        {
            EmpLeave exists = leaveMapper.selectLeaveById(leaveId);
            if (exists == null)
            {
                continue;
            }
            if ("1".equals(exists.getStatus()))
            {
                throw new ServiceException("已通过的请假记录不允许删除");
            }
        }
        return leaveMapper.deleteLeaveByIds(leaveIds);
    }

    @Override
    public int reviewLeave(EmpLeave leave)
    {
        EmpLeave exists = leaveMapper.selectLeaveById(leave.getLeaveId());
        if (exists == null)
        {
            throw new ServiceException("请假记录不存在");
        }
        if (!"0".equals(exists.getStatus()))
        {
            throw new ServiceException("只有待审批的请假申请才能处理");
        }
        if (!"1".equals(leave.getStatus()) && !"2".equals(leave.getStatus()))
        {
            throw new ServiceException("请假审批结果只能为通过或驳回");
        }
        exists.setStatus(leave.getStatus());
        exists.setApproverId(leave.getApproverId());
        exists.setApproverName(leave.getApproverName());
        exists.setApproveRemark(leave.getApproveRemark());
        exists.setApproveTime(new Date());
        exists.setUpdateBy(leave.getUpdateBy());
        return leaveMapper.updateLeave(exists);
    }

    @Override
    public int cancelLeave(Long leaveId, Long employeeId, String operator)
    {
        EmpLeave leave = leaveMapper.selectLeaveById(leaveId);
        if (leave == null || !leave.getEmployeeId().equals(employeeId))
        {
            throw new ServiceException("请假记录不存在");
        }
        if (!"0".equals(leave.getStatus()))
        {
            throw new ServiceException("当前状态不允许撤销");
        }
        leave.setStatus("3");
        leave.setUpdateBy(operator);
        return leaveMapper.updateLeave(leave);
    }

    @Override
    public double selectApprovedLeaveDays(Long employeeId, String month)
    {
        Double days = leaveMapper.selectApprovedLeaveDays(employeeId, month);
        return days == null ? 0D : days;
    }

    private void validateAndFillLeaveDays(EmpLeave leave)
    {
        if (leave == null || leave.getEmployeeId() == null)
        {
            throw new ServiceException("请假申请必须关联员工");
        }
        if (StringUtils.isBlank(leave.getLeaveType()))
        {
            throw new ServiceException("请假类型不能为空");
        }
        if (StringUtils.isBlank(leave.getReason()))
        {
            throw new ServiceException("请假原因不能为空");
        }
        if (leave.getStartTime() == null || leave.getEndTime() == null)
        {
            throw new ServiceException("请假开始和结束时间不能为空");
        }
        EmpEmployee employee = employeeService.selectEmployeeById(leave.getEmployeeId());
        if (employee == null)
        {
            throw new ServiceException("员工档案不存在");
        }
        LocalDateTime start = LocalDateTime.ofInstant(Instant.ofEpochMilli(leave.getStartTime().getTime()), ZoneId.systemDefault());
        LocalDateTime end = LocalDateTime.ofInstant(Instant.ofEpochMilli(leave.getEndTime().getTime()), ZoneId.systemDefault());
        if (employee.getEntryDate() != null)
        {
            LocalDateTime entryTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(employee.getEntryDate().getTime()), ZoneId.systemDefault())
                .withHour(0).withMinute(0).withSecond(0).withNano(0);
            if (start.isBefore(entryTime))
            {
                throw new ServiceException("请假开始时间不能早于员工入职日期");
            }
        }
        if (employee.getDepartureDate() != null)
        {
            LocalDateTime departureTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(employee.getDepartureDate().getTime()), ZoneId.systemDefault())
                .withHour(23).withMinute(59).withSecond(59).withNano(0);
            if (end.isAfter(departureTime))
            {
                throw new ServiceException("离职员工不能申请离职日期之后的请假");
            }
        }
        if (!end.isAfter(start))
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        long minutes = Duration.between(start, end).toMinutes();
        leave.setLeaveDays(new BigDecimal(minutes).divide(new BigDecimal("480"), 2, RoundingMode.HALF_UP));
    }

    private void ensureNoLeaveOverlap(EmpLeave leave)
    {
        EmpLeave query = new EmpLeave();
        query.setEmployeeId(leave.getEmployeeId());
        List<EmpLeave> existsList = leaveMapper.selectLeaveList(query);
        for (EmpLeave item : existsList)
        {
            if (leave.getLeaveId() != null && leave.getLeaveId().equals(item.getLeaveId()))
            {
                continue;
            }
            if ("2".equals(item.getStatus()) || "3".equals(item.getStatus()))
            {
                continue;
            }
            boolean overlap = leave.getStartTime().before(item.getEndTime()) && leave.getEndTime().after(item.getStartTime());
            if (overlap)
            {
                throw new ServiceException("当前时间段已存在待审批或已通过的请假申请");
            }
        }
    }

    private boolean hasLeaveCoreChanged(EmpLeave leave, EmpLeave exists)
    {
        return !Objects.equals(leave.getEmployeeId(), exists.getEmployeeId())
            || !StringUtils.equals(leave.getLeaveType(), exists.getLeaveType())
            || !Objects.equals(leave.getStartTime(), exists.getStartTime())
            || !Objects.equals(leave.getEndTime(), exists.getEndTime())
            || !StringUtils.equals(leave.getReason(), exists.getReason());
    }
}
