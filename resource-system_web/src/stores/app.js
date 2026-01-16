import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const currentRoute = ref('')
  
  const toggleSidebar = () => {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }
  
  const setCurrentRoute = (route) => {
    currentRoute.value = route
  }
  
  return {
    sidebarCollapsed,
    currentRoute,
    toggleSidebar,
    setCurrentRoute
  }
})
