import request from '@/utils/request'

export function listArchive(query) {
  return request({
    url: '/employee/archive/list',
    method: 'get',
    params: query
  })
}

export function getArchive(employeeId) {
  return request({
    url: '/employee/archive/' + employeeId,
    method: 'get'
  })
}

export function addArchive(data) {
  return request({
    url: '/employee/archive',
    method: 'post',
    data
  })
}

export function updateArchive(data) {
  return request({
    url: '/employee/archive',
    method: 'put',
    data
  })
}

export function delArchive(employeeId) {
  return request({
    url: '/employee/archive/' + employeeId,
    method: 'delete'
  })
}

export function exportArchive(query) {
  return request({
    url: '/employee/archive/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}

export function importArchive(data) {
  return request({
    url: '/employee/archive/importData',
    method: 'post',
    data
  })
}
