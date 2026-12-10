<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand" @click="$router.push('/gallery')">my-notes</div>
      <el-menu
        :default-active="activeMenu"
        background-color="#1f2a37"
        text-color="#d1d5db"
        active-text-color="#ffffff"
        router
      >
        <el-menu-item index="/gallery">
          <el-icon><Reading /></el-icon>
          <span>资料馆</span>
        </el-menu-item>
        <el-menu-item index="/library">
          <el-icon><Collection /></el-icon>
          <span>知识库</span>
        </el-menu-item>
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/bookmarks">
          <el-icon><Link /></el-icon>
          <span>网页收藏</span>
        </el-menu-item>
        <el-menu-item index="/tags">
          <el-icon><PriceTag /></el-icon>
          <span>标签</span>
        </el-menu-item>
        <el-menu-item index="/search">
          <el-icon><Search /></el-icon>
          <span>搜索</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <span class="muted">个人知识学习平台</span>
        </div>
        <div class="header-right">
          <el-input
            v-model="keyword"
            placeholder="搜索笔记 / 收藏 / 标签"
            clearable
            style="width: 260px"
            @keyup.enter="goSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="goSearch" />
            </template>
          </el-input>
          <el-dropdown>
            <span class="user-entry">
              {{ userStore.displayName }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const keyword = ref('')

const activeMenu = computed(() => {
  const path = route.path
  if (path.startsWith('/gallery')) return '/gallery'
  if (
    path.startsWith('/library')
    || path.startsWith('/shelves')
    || path.startsWith('/books')
    || path.startsWith('/pages')
  ) {
    return '/library'
  }
  if (path.startsWith('/bookmarks')) return '/bookmarks'
  if (path.startsWith('/tags')) return '/tags'
  if (path.startsWith('/search')) return '/search'
  return '/dashboard'
})

function goSearch() {
  const q = keyword.value.trim()
  router.push({ name: 'search', query: q ? { q } : {} })
}

function onLogout() {
  userStore.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.layout {
  height: 100%;
}

.aside {
  background: var(--mn-sidebar);
  color: var(--mn-sidebar-text);
}

.brand {
  height: 56px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  cursor: pointer;
  letter-spacing: 0.3px;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e5e7eb;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-entry {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.main {
  padding: 20px;
}
</style>
