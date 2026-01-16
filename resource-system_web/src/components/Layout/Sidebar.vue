<template>
  <div class="sidebar-container" :class="{ collapsed: sidebarCollapsed }">
    <div class="logo-container">
      <img src="@/assets/logo.svg" alt="Logo" class="logo" />
      <span v-if="!sidebarCollapsed" class="title">资源整合系统</span>
    </div>
    
    <el-menu
      :default-active="currentRoute"
      :collapse="sidebarCollapsed"
      :unique-opened="true"
      background-color="#304156"
      text-color="#bfcbd9"
      active-text-color="#409EFF"
      router
    >
      <template v-for="menu in filteredMenus" :key="menu.path">
        <el-menu-item :index="menu.path">
          <el-icon><component :is="menu.icon" /></el-icon>
          <template #title>{{ menu.title }}</template>
        </el-menu-item>
      </template>
    </el-menu>
    
    <div class="collapse-btn" @click="toggleSidebar">
      <el-icon>
        <Fold v-if="!sidebarCollapsed" />
        <Expand v-else />
      </el-icon>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useAppStore } from '@/stores/app'
import { useAuthStore } from '@/stores/auth'
import { storeToRefs } from 'pinia'

const route = useRoute()
const appStore = useAppStore()
const authStore = useAuthStore()
const { sidebarCollapsed } = storeToRefs(appStore)

const currentRoute = computed(() => route.path)

const menus = [
  { path: '/dashboard', title: '控制台', icon: 'Odometer', roles: ['ADMIN', 'USER', 'VIEWER'] },
  { path: '/resources', title: '资源管理', icon: 'Files', roles: ['ADMIN', 'USER', 'VIEWER'] },
  { path: '/search', title: '资源搜索', icon: 'Search', roles: ['ADMIN', 'USER', 'VIEWER'] },
  { path: '/audit/logs', title: '审计日志', icon: 'List', roles: ['ADMIN'] },
  { path: '/system/users', title: '用户管理', icon: 'User', roles: ['ADMIN'] },
  { path: '/system/roles', title: '角色管理', icon: 'UserFilled', roles: ['ADMIN'] }
]

const filteredMenus = computed(() => {
  return menus.filter(menu => 
    authStore.hasAnyRole(menu.roles)
  )
})

const toggleSidebar = () => {
  appStore.toggleSidebar()
}
</script>

<style lang="scss" scoped>
.sidebar-container {
  width: 220px;
  height: 100vh;
  background-color: #304156;
  display: flex;
  flex-direction: column;
  transition: width 0.3s;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 100;
  
  &.collapsed {
    width: 54px;
    
    .logo-container {
      padding: 15px 10px;
      
      .title {
        display: none;
      }
    }
    
    .collapse-btn {
      justify-content: center;
    }
  }
}

.logo-container {
  height: 50px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  background-color: #263445;
  overflow: hidden;
  
  .logo {
    width: 32px;
    height: 32px;
    flex-shrink: 0;
  }
  
  .title {
    margin-left: 10px;
    color: #fff;
    font-size: 14px;
    font-weight: 500;
    white-space: nowrap;
  }
}

.el-menu {
  flex: 1;
  border-right: none;
  
  :deep(.el-menu-item) {
    &:hover {
      background-color: #263445 !important;
    }
    
    &.is-active {
      background-color: #409EFF !important;
      color: #fff !important;
    }
  }
}

.collapse-btn {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #bfcbd9;
  cursor: pointer;
  border-top: 1px solid #1f2d3d;
  
  &:hover {
    color: #409EFF;
  }
}
</style>
