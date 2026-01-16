import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'
import { getToken, setToken, getRefreshToken, setRefreshToken, removeToken, removeRefreshToken, clearAllTokens } from '@/utils/auth'
import router from '@/router'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const token = ref(getToken())
  
  const isLoggedIn = computed(() => !!token.value)
  const userRoles = computed(() => user.value?.roles || [])
  
  const hasRole = (role) => {
    return userRoles.value.includes(role)
  }
  
  const hasAnyRole = (roles) => {
    return roles.some(r => userRoles.value.includes(r))
  }
  
  const hasPermission = (permission) => {
    return hasRole('ADMIN') || hasAnyRole(permission.roles || [])
  }
  
  const login = async (username, password) => {
    const res = await request.post('/auth/login', { username, password })
    
    const { accessToken, refreshToken, userInfo } = res.data
    
    setToken(accessToken)
    setRefreshToken(refreshToken)
    token.value = accessToken
    user.value = userInfo
    setUserInfo(userInfo)
    
    return userInfo
  }
  
  const register = async (data) => {
    await request.post('/auth/register', data)
  }
  
  const logout = async () => {
    try {
      const refreshToken = getRefreshToken()
      if (refreshToken) {
        await request.post('/logout', null, {
          headers: { Authorization: `Bearer ${refreshToken}` }
        })
      }
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      clearAllTokens()
      token.value = null
      user.value = null
      router.push('/login')
    }
  }
  
  const getUserInfo = async () => {
    if (!token.value) return null
    
    try {
      const res = await request.get('/users/' + user.value?.id)
      user.value = {
        ...user.value,
        ...res.data
      }
      return user.value
    } catch (error) {
      console.error('Failed to get user info:', error)
      return null
    }
  }
  
  const initAuth = () => {
    const storedToken = getToken()
    token.value = storedToken
    console.log('initAuth - token:', storedToken ? 'exists' : 'null')
    
    const storedUser = localStorage.getItem('user_info')
    console.log('initAuth - storedUser:', storedUser)
    
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
        console.log('initAuth - user.roles:', user.value?.roles)
      } catch (e) {
        console.error('Failed to parse stored user info:', e)
        localStorage.removeItem('user_info')
      }
    }
  }
  
  const setUserInfo = (userInfo) => {
    user.value = userInfo
    localStorage.setItem('user_info', JSON.stringify(userInfo))
  }
  
  return {
    user,
    token,
    isLoggedIn,
    userRoles,
    hasRole,
    hasAnyRole,
    hasPermission,
    login,
    register,
    logout,
    getUserInfo,
    initAuth,
    setUserInfo
  }
})
