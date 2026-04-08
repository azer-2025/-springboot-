import request from '@/utils/request'

export function listAttendance(query) {
  return request({
    url: '/employee/attendance/list',
    method: 'get',
    params: query
  })
}

export function getAttendance(attendanceId) {
  return request({
    url: '/employee/attendance/' + attendanceId,
    method: 'get'
  })
}

export function addAttendance(data) {
  return request({
    url: '/employee/attendance',
    method: 'post',
    data
  })
}

export function updateAttendance(data) {
  return request({
    url: '/employee/attendance',
    method: 'put',
    data
  })
}

export function delAttendance(attendanceId) {
  return request({
    url: '/employee/attendance/' + attendanceId,
    method: 'delete'
  })
}

export function exportAttendance(query) {
  return request({
    url: '/employee/attendance/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}
