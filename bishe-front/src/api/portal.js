import request from '@/utils/request'

export function getPortalHome() {
  return request({
    url: '/portal/home',
    method: 'get'
  })
}

export function getPortalProfile() {
  return request({
    url: '/portal/profile',
    method: 'get'
  })
}

export function getArchiveList(params) {
  return request({
    url: '/portal/archive/list',
    method: 'get',
    params
  })
}

export function updatePortalProfile(data) {
  return request({
    url: '/portal/profile',
    method: 'put',
    data
  })
}

export function getAttendanceList(params) {
  return request({
    url: '/portal/attendance/list',
    method: 'get',
    params
  })
}

export function getTodayAttendance() {
  return request({
    url: '/portal/attendance/today',
    method: 'get'
  })
}

export function checkIn() {
  return request({
    url: '/portal/attendance/check-in',
    method: 'post'
  })
}

export function checkOut() {
  return request({
    url: '/portal/attendance/check-out',
    method: 'post'
  })
}

export function getLeaveList(params) {
  return request({
    url: '/portal/leave/list',
    method: 'get',
    params
  })
}

export function createLeave(data) {
  return request({
    url: '/portal/leave',
    method: 'post',
    data
  })
}

export function cancelLeave(leaveId) {
  return request({
    url: `/portal/leave/cancel/${leaveId}`,
    method: 'put'
  })
}

export function getSalaryList(params) {
  return request({
    url: '/portal/salary/list',
    method: 'get',
    params
  })
}

export function getSuggestionList(params) {
  return request({
    url: '/portal/suggestion/list',
    method: 'get',
    params
  })
}

export function createSuggestion(data) {
  return request({
    url: '/portal/suggestion',
    method: 'post',
    data
  })
}

export function deleteSuggestion(suggestionId) {
  return request({
    url: `/portal/suggestion/${suggestionId}`,
    method: 'delete'
  })
}

export function getNoticeList(params) {
  return request({
    url: '/portal/notice/list',
    method: 'get',
    params
  })
}

export function getMeetingList(params) {
  return request({
    url: '/portal/meeting/list',
    method: 'get',
    params
  })
}

export function getMeetingRoomList() {
  return request({
    url: '/portal/meeting/rooms',
    method: 'get'
  })
}

export function createMeeting(data) {
  return request({
    url: '/portal/meeting',
    method: 'post',
    data
  })
}

export function cancelMeeting(meetingId) {
  return request({
    url: `/portal/meeting/cancel/${meetingId}`,
    method: 'put'
  })
}
