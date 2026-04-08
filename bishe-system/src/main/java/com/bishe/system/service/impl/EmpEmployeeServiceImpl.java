package com.bishe.system.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.bishe.common.core.domain.entity.SysUser;
import com.bishe.common.exception.ServiceException;
import com.bishe.common.utils.StringUtils;
import com.bishe.system.domain.EmpAttendance;
import com.bishe.system.domain.EmpEmployee;
import com.bishe.system.domain.EmpLeave;
import com.bishe.system.domain.EmpMeeting;
import com.bishe.system.domain.EmpSalary;
import com.bishe.system.domain.EmpSuggestion;
import com.bishe.system.mapper.EmpAttendanceMapper;
import com.bishe.system.mapper.EmpEmployeeMapper;
import com.bishe.system.mapper.EmpLeaveMapper;
import com.bishe.system.mapper.EmpMeetingMapper;
import com.bishe.system.mapper.EmpSalaryMapper;
import com.bishe.system.mapper.EmpSuggestionMapper;
import com.bishe.system.mapper.SysUserMapper;
import com.bishe.system.service.IEmpEmployeeService;

@Service
public class EmpEmployeeServiceImpl implements IEmpEmployeeService
{
    @Autowired
    private EmpEmployeeMapper employeeMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private EmpAttendanceMapper attendanceMapper;

    @Autowired
    private EmpLeaveMapper leaveMapper;

    @Autowired
    private EmpSalaryMapper salaryMapper;

    @Autowired
    private EmpMeetingMapper meetingMapper;

    @Autowired
    private EmpSuggestionMapper suggestionMapper;

    @Override
    public EmpEmployee selectEmployeeById(Long employeeId)
    {
        return employeeMapper.selectEmployeeById(employeeId);
    }

    @Override
    public EmpEmployee selectEmployeeByUserId(Long userId)
    {
        return employeeMapper.selectEmployeeByUserId(userId);
    }

    @Override
    public List<EmpEmployee> selectEmployeeList(EmpEmployee employee)
    {
        return employeeMapper.selectEmployeeList(employee);
    }

    @Override
    public int insertEmployee(EmpEmployee employee)
    {
        validateEmployee(employee);
        EmpEmployee exists = employeeMapper.selectEmployeeByEmployeeNo(employee.getEmployeeNo());
        if (exists != null)
        {
            throw new ServiceException("员工编号已存在");
        }
        syncUser(employee);
        return employeeMapper.insertEmployee(employee);
    }

    @Override
    public int updateEmployee(EmpEmployee employee)
    {
        validateEmployee(employee);
        EmpEmployee exists = employeeMapper.selectEmployeeByEmployeeNo(employee.getEmployeeNo());
        if (exists != null && !exists.getEmployeeId().equals(employee.getEmployeeId()))
        {
            throw new ServiceException("员工编号已存在");
        }
        syncUser(employee);
        return employeeMapper.updateEmployee(employee);
    }

    @Override
    public int deleteEmployeeByIds(Long[] employeeIds)
    {
        for (Long employeeId : employeeIds)
        {
            ensureEmployeeCanDelete(employeeId);
        }
        return employeeMapper.deleteEmployeeByIds(employeeIds);
    }

    @Override
    public String importEmployee(List<EmpEmployee> employees, boolean updateSupport, String operName)
    {
        if (employees == null || employees.isEmpty())
        {
            throw new ServiceException("导入员工数据不能为空");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        for (EmpEmployee employee : employees)
        {
            try
            {
                EmpEmployee exists = employeeMapper.selectEmployeeByEmployeeNo(employee.getEmployeeNo());
                if (exists == null)
                {
                    employee.setCreateBy(operName);
                    insertEmployee(employee);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、员工 ").append(employee.getEmployeeName()).append(" 导入成功");
                }
                else if (updateSupport)
                {
                    employee.setEmployeeId(exists.getEmployeeId());
                    employee.setUpdateBy(operName);
                    updateEmployee(employee);
                    successNum++;
                    successMsg.append("<br/>").append(successNum).append("、员工 ").append(employee.getEmployeeName()).append(" 更新成功");
                }
                else
                {
                    failureNum++;
                    failureMsg.append("<br/>").append(failureNum).append("、员工编号 ").append(employee.getEmployeeNo()).append(" 已存在");
                }
            }
            catch (Exception e)
            {
                failureNum++;
                failureMsg.append("<br/>").append(failureNum).append("、员工 ").append(employee.getEmployeeName()).append(" 导入失败：").append(e.getMessage());
            }
        }
        if (failureNum > 0)
        {
            failureMsg.insert(0, "很抱歉，导入失败！共 " + failureNum + " 条数据格式不正确，错误如下：");
            throw new ServiceException(failureMsg.toString());
        }
        successMsg.insert(0, "恭喜您，数据已全部导入成功！共 " + successNum + " 条，详情如下：");
        return successMsg.toString();
    }

    private void validateEmployee(EmpEmployee employee)
    {
        if (employee == null)
        {
            throw new ServiceException("员工信息不能为空");
        }
        if (StringUtils.isBlank(employee.getEmployeeNo()))
        {
            throw new ServiceException("员工编号不能为空");
        }
        if (StringUtils.isBlank(employee.getEmployeeName()))
        {
            throw new ServiceException("员工姓名不能为空");
        }
        if (employee.getEntryDate() == null)
        {
            throw new ServiceException("入职日期不能为空");
        }
        if (employee.getDeptId() == null)
        {
            throw new ServiceException("所属部门不能为空");
        }
        if (employee.getPostId() == null)
        {
            throw new ServiceException("所属职位不能为空");
        }
        if (employee.getBaseSalary() != null && employee.getBaseSalary().compareTo(BigDecimal.ZERO) < 0)
        {
            throw new ServiceException("基础薪资不能小于 0");
        }
        if (employee.getRegularDate() != null && employee.getRegularDate().before(employee.getEntryDate()))
        {
            throw new ServiceException("转正日期不能早于入职日期");
        }
        if (employee.getDepartureDate() != null && employee.getDepartureDate().before(employee.getEntryDate()))
        {
            throw new ServiceException("离职日期不能早于入职日期");
        }
        if ("2".equals(employee.getStatus()) && employee.getDepartureDate() == null)
        {
            throw new ServiceException("离职员工必须填写离职日期");
        }
        if (!"2".equals(employee.getStatus()) && employee.getDepartureDate() != null)
        {
            throw new ServiceException("只有离职状态的员工才能填写离职日期");
        }
        if (employee.getBirthday() != null && employee.getBirthday().after(new Date()))
        {
            throw new ServiceException("出生日期不能晚于当前日期");
        }
        if (employee.getUserId() != null)
        {
            EmpEmployee query = new EmpEmployee();
            query.setUserId(employee.getUserId());
            List<EmpEmployee> bindList = employeeMapper.selectEmployeeList(query);
            if (bindList.stream().anyMatch(item -> !item.getEmployeeId().equals(employee.getEmployeeId())))
            {
                throw new ServiceException("该系统用户已绑定其他员工档案");
            }
        }
    }

    private void syncUser(EmpEmployee employee)
    {
        if (employee.getUserId() == null)
        {
            return;
        }
        SysUser user = userMapper.selectUserById(employee.getUserId());
        if (user == null)
        {
            throw new ServiceException("关联的系统用户不存在");
        }
        user.setDeptId(employee.getDeptId());
        user.setNickName(employee.getEmployeeName());
        user.setEmail(employee.getEmail());
        user.setPhonenumber(employee.getPhoneNumber());
        user.setSex(employee.getGender());
        user.setUpdateBy(employee.getUpdateBy() == null ? employee.getCreateBy() : employee.getUpdateBy());
        if (employee.getStatus() != null)
        {
            user.setStatus("2".equals(employee.getStatus()) ? "1" : "0");
        }
        userMapper.updateUser(user);
    }

    private void ensureEmployeeCanDelete(Long employeeId)
    {
        if (employeeId == null)
        {
            return;
        }
        EmpAttendance attendanceQuery = new EmpAttendance();
        attendanceQuery.setEmployeeId(employeeId);
        if (!attendanceMapper.selectAttendanceList(attendanceQuery).isEmpty())
        {
            throw new ServiceException("该员工已有考勤记录，不能直接删除档案");
        }

        EmpLeave leaveQuery = new EmpLeave();
        leaveQuery.setEmployeeId(employeeId);
        if (!leaveMapper.selectLeaveList(leaveQuery).isEmpty())
        {
            throw new ServiceException("该员工已有请假记录，不能直接删除档案");
        }

        EmpSalary salaryQuery = new EmpSalary();
        salaryQuery.setEmployeeId(employeeId);
        if (!salaryMapper.selectSalaryList(salaryQuery).isEmpty())
        {
            throw new ServiceException("该员工已有薪资记录，不能直接删除档案");
        }

        EmpMeeting meetingQuery = new EmpMeeting();
        meetingQuery.setEmployeeId(employeeId);
        if (!meetingMapper.selectMeetingList(meetingQuery).isEmpty())
        {
            throw new ServiceException("该员工已有会议记录，不能直接删除档案");
        }

        EmpSuggestion suggestionQuery = new EmpSuggestion();
        suggestionQuery.setEmployeeId(employeeId);
        if (!suggestionMapper.selectSuggestionList(suggestionQuery).isEmpty())
        {
            throw new ServiceException("该员工已有建议记录，不能直接删除档案");
        }
    }
}
