import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken } from './auth'

const request = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 15000
})

let reloginPending = false

request.interceptors.request.use((config) => {
  const isToken = config.headers?.isToken === false
  if (getToken() && !isToken) {
    config.headers.Authorization = `Bearer ${getToken()}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    const payload = response.data
    const code = payload.code ?? 200
    const message = payload.msg || '请求失败'
    if (code === 200) {
      return payload
    }
    if (code === 401) {
      if (!reloginPending) {
        reloginPending = true
        ElMessage.error('登录状态已过期，请重新登录')
        removeToken()
        setTimeout(() => {
          reloginPending = false
          if (location.hash !== '#/login') {
            location.href = `${location.origin}${location.pathname}#/login`
          }
        }, 200)
      }
      return Promise.reject(new Error(message))
    }
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (error) => {
    let message = error.message || '请求异常'
    if (message === 'Network Error') {
      message = '后端服务未连接'
    } else if (message.includes('timeout')) {
      message = '请求超时，请稍后重试'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default request
