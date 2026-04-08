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

export function updatePortalProfile(data) {
  return request({
    url: '/portal/profile',
    method: 'put',
    data
  })
}
