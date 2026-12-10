import axios from 'axios'
import { ElMessage } from 'element-plus'
import { clearToken, getToken } from './auth'
import router from '@/router'

const request = axios.create({
  baseURL: '/api/v1',
  timeout: 30000,
})

request.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

request.interceptors.response.use(
  (response) => {
    // 文件下载等直接返回
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res && typeof res.code !== 'undefined' && res.code !== 0) {
      ElMessage.error(res.message || '请求失败')
      if (res.code === 401) {
        clearToken()
        router.push({ name: 'login' })
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络异常'
    if (status === 401) {
      clearToken()
      router.push({ name: 'login' })
    }
    ElMessage.error(message)
    return Promise.reject(error)
  },
)

export default request
