import request from '@/utils/request'

export function listLeave(query) {
  return request({
    url: '/employee/leave/list',
    method: 'get',
    params: query
  })
}

export function getLeave(leaveId) {
  return request({
    url: '/employee/leave/' + leaveId,
    method: 'get'
  })
}

export function addLeave(data) {
  return request({
    url: '/employee/leave',
    method: 'post',
    data
  })
}

export function updateLeave(data) {
  return request({
    url: '/employee/leave',
    method: 'put',
    data
  })
}

export function approveLeave(data) {
  return request({
    url: '/employee/leave/approve',
    method: 'put',
    data
  })
}

export function delLeave(leaveId) {
  return request({
    url: '/employee/leave/' + leaveId,
    method: 'delete'
  })
}

export function exportLeave(query) {
  return request({
    url: '/employee/leave/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}
