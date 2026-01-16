import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/components/Layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '控制台', icon: 'Odometer' }
      },
      {
        path: 'resources',
        name: 'ResourceList',
        component: () => import('@/views/resource/List.vue'),
        meta: { title: '资源管理', icon: 'Files' }
      },
      {
        path: 'resources/create',
        name: 'ResourceCreate',
        component: () => import('@/views/resource/Create.vue'),
        meta: { title: '创建资源', icon: 'Plus' }
      },
      {
        path: 'resources/:id',
        name: 'ResourceDetail',
        component: () => import('@/views/resource/Detail.vue'),
        meta: { title: '资源详情' }
      },
      {
        path: 'resources/:id/edit',
        name: 'ResourceEdit',
        component: () => import('@/views/resource/Edit.vue'),
        meta: { title: '编辑资源' }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/search/Index.vue'),
        meta: { title: '资源搜索', icon: 'Search' }
      },
      {
        path: 'audit/logs',
        name: 'AuditLogs',
        component: () => import('@/views/audit/Logs.vue'),
        meta: { title: '审计日志', icon: 'List', roles: ['ADMIN'] }
      },
      {
        path: 'system/users',
        name: 'Users',
        component: () => import('@/views/system/Users.vue'),
        meta: { title: '用户管理', icon: 'User', roles: ['ADMIN'] }
      },
      {
        path: 'system/roles',
        name: 'Roles',
        component: () => import('@/views/system/Roles.vue'),
        meta: { title: '角色管理', icon: 'UserFilled', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { title: '页面不存在', public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 资源整合系统` : '资源整合系统'
  
  const authStore = useAuthStore()
  
  if (!authStore.token) {
    authStore.initAuth()
  }
  
  if (to.meta.public) {
    next()
  } else if (!authStore.isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
  } else if (to.meta.roles && !authStore.hasAnyRole(to.meta.roles)) {
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
