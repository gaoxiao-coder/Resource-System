import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'
import { clearToken, getToken, getUser, setToken, setUser } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const profile = ref(getUser())

  const isLoggedIn = computed(() => Boolean(token.value))
  const displayName = computed(() => profile.value?.displayName || profile.value?.username || '用户')

  async function login(form) {
    const { data } = await loginApi(form)
    token.value = data.token
    profile.value = {
      userId: data.userId,
      username: data.username,
      displayName: data.displayName,
    }
    setToken(data.token)
    setUser(profile.value)
    return data
  }

  function logout() {
    token.value = ''
    profile.value = null
    clearToken()
  }

  return {
    token,
    profile,
    isLoggedIn,
    displayName,
    login,
    logout,
  }
})
