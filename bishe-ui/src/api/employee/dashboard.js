import request from '@/utils/request'

export function getDashboardOverview(params) {
  return request({
    url: '/employee/dashboard/overview',
    method: 'get',
    params
  })
}
