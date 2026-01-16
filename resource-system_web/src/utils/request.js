import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'
import { getToken, removeToken, setToken } from './auth'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api/v1',
  timeout: 15000
})

request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

let isRefreshing = false
let refreshSubscribers = []

const subscribeTokenRefresh = (cb) => {
  refreshSubscribers.push(cb)
}

const onTokenRefreshed = (accessToken) => {
  refreshSubscribers.forEach(cb => cb(accessToken))
  refreshSubscribers = []
}

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  async error => {
    if (error.response) {
      const { status, data } = error.response
      
      if (status === 401 && !error.config._retry) {
        error.config._retry = true
        
        const refreshToken = localStorage.getItem('refreshToken')
        if (refreshToken && !isRefreshing) {
          isRefreshing = true
          
          try {
            const res = await axios.post('/api/v1/auth/refresh', null, {
              headers: { Authorization: `Bearer ${refreshToken}` }
            })
            
            if (res.data.code === 200) {
              const { accessToken } = res.data.data
              setToken(accessToken)
              onTokenRefreshed(accessToken)
              
              error.config.headers.Authorization = `Bearer ${accessToken}`
              return request(error.config)
            }
          } catch (refreshError) {
            removeToken()
            localStorage.removeItem('refreshToken')
            router.push('/login')
            return Promise.reject(refreshError)
          } finally {
            isRefreshing = false
          }
        } else {
          removeToken()
          localStorage.removeItem('refreshToken')
          router.push('/login')
        }
      } else if (status === 403) {
        ElMessage.error('没有操作权限')
      } else {
        ElMessage.error(data.message || '请求失败')
      }
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    
    return Promise.reject(error)
  }
)

export default request
