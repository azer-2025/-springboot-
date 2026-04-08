import request from '@/utils/request'

export function listSuggestion(query) {
  return request({
    url: '/employee/suggestion/list',
    method: 'get',
    params: query
  })
}

export function getSuggestion(suggestionId) {
  return request({
    url: '/employee/suggestion/' + suggestionId,
    method: 'get'
  })
}

export function addSuggestion(data) {
  return request({
    url: '/employee/suggestion',
    method: 'post',
    data
  })
}

export function updateSuggestion(data) {
  return request({
    url: '/employee/suggestion',
    method: 'put',
    data
  })
}

export function replySuggestion(data) {
  return request({
    url: '/employee/suggestion/reply',
    method: 'put',
    data
  })
}

export function delSuggestion(suggestionId) {
  return request({
    url: '/employee/suggestion/' + suggestionId,
    method: 'delete'
  })
}
