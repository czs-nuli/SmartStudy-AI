import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearStoredUser, getStoredUser } from '../utils/auth'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

let lastErrorMessage = ''
let lastErrorTime = 0

const showErrorOnce = (message, type = 'error') => {
  const now = Date.now()
  if (message === lastErrorMessage && now - lastErrorTime < 1800) {
    return
  }
  lastErrorMessage = message
  lastErrorTime = now
  ElMessage[type](message)
}

request.interceptors.request.use((config) => {
  const user = getStoredUser()
  if (user?.token) {
    config.headers.Authorization = `Bearer ${user.token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    if (response.data instanceof Blob) {
      return response
    }

    if (response.data?.code === 401) {
      clearStoredUser()
      showErrorOnce(response.data.message || '请重新登录', 'warning')
      window.location.href = '/login'
      return Promise.reject(response.data)
    }
    return response
  },
  (error) => {
    if (error.response?.status === 401) {
      clearStoredUser()
      showErrorOnce('请重新登录', 'warning')
      window.location.href = '/login'
    } else {
      showErrorOnce(error.response?.data?.message || '请求失败，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
