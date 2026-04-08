import request from '@/utils/request'

export function listSalary(query) {
  return request({
    url: '/employee/salary/list',
    method: 'get',
    params: query
  })
}

export function getSalary(salaryId) {
  return request({
    url: '/employee/salary/' + salaryId,
    method: 'get'
  })
}

export function addSalary(data) {
  return request({
    url: '/employee/salary',
    method: 'post',
    data
  })
}

export function updateSalary(data) {
  return request({
    url: '/employee/salary',
    method: 'put',
    data
  })
}

export function delSalary(salaryId) {
  return request({
    url: '/employee/salary/' + salaryId,
    method: 'delete'
  })
}

export function exportSalary(query) {
  return request({
    url: '/employee/salary/export',
    method: 'post',
    params: query,
    responseType: 'blob'
  })
}

export function generateSalary(month) {
  return request({
    url: '/employee/salary/generate/' + month,
    method: 'post'
  })
}

export function issueSalary(salaryId) {
  return request({
    url: '/employee/salary/issue/' + salaryId,
    method: 'put'
  })
}
