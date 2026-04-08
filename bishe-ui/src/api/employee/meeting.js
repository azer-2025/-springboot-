import request from '@/utils/request'

export function listMeeting(query) {
  return request({
    url: '/employee/meeting/list',
    method: 'get',
    params: query
  })
}

export function listMeetingRooms() {
  return request({
    url: '/employee/meeting/rooms',
    method: 'get'
  })
}

export function getMeeting(meetingId) {
  return request({
    url: '/employee/meeting/' + meetingId,
    method: 'get'
  })
}

export function addMeeting(data) {
  return request({
    url: '/employee/meeting',
    method: 'post',
    data
  })
}

export function updateMeeting(data) {
  return request({
    url: '/employee/meeting',
    method: 'put',
    data
  })
}

export function reviewMeeting(data) {
  return request({
    url: '/employee/meeting/review',
    method: 'put',
    data
  })
}

export function delMeeting(meetingId) {
  return request({
    url: '/employee/meeting/' + meetingId,
    method: 'delete'
  })
}

export function exportMeeting(query) {
  return request({
    url: '/employee/meeting/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}
