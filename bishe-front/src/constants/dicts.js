export const genderOptions = [
  { label: '男', value: '0' },
  { label: '女', value: '1' },
  { label: '未知', value: '2' }
]

export const leaveTypeOptions = [
  { label: '事假', value: '1' },
  { label: '病假', value: '2' },
  { label: '年假', value: '3' },
  { label: '调休', value: '4' }
]

export const leaveStatusMap = {
  '0': { label: '待审批', type: 'warning' },
  '1': { label: '已通过', type: 'success' },
  '2': { label: '已驳回', type: 'danger' },
  '3': { label: '已撤销', type: 'info' }
}

export const attendanceStatusMap = {
  '0': { label: '正常', type: 'success' },
  '1': { label: '迟到', type: 'warning' },
  '2': { label: '早退', type: 'warning' },
  '3': { label: '缺卡', type: 'danger' },
  '4': { label: '请假', type: 'info' }
}

export const salaryStatusMap = {
  '0': { label: '待发放', type: 'warning' },
  '1': { label: '已发放', type: 'success' }
}

export const suggestionTypeOptions = [
  { label: '流程优化', value: '1' },
  { label: '福利建议', value: '2' },
  { label: '系统反馈', value: '3' },
  { label: '其他建议', value: '4' }
]

export const suggestionStatusMap = {
  '0': { label: '待处理', type: 'warning' },
  '1': { label: '已回复', type: 'success' }
}

export const meetingStatusMap = {
  '0': { label: '待审核', type: 'warning' },
  '1': { label: '已通过', type: 'success' },
  '2': { label: '已驳回', type: 'danger' },
  '3': { label: '已完成', type: 'primary' },
  '4': { label: '已取消', type: 'info' }
}
