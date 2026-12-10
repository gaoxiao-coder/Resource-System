import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/login/LoginView.vue'),
    meta: { public: true, title: '登录' },
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/gallery',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/dashboard/DashboardView.vue'),
        meta: { title: '仪表盘' },
      },
      {
        path: 'gallery',
        name: 'gallery',
        component: () => import('@/views/gallery/GalleryView.vue'),
        meta: { title: '资料馆' },
      },
      {
        path: 'library',
        name: 'library',
        component: () => import('@/views/library/LibraryTreeView.vue'),
        meta: { title: '知识库' },
      },
      {
        path: 'shelves',
        name: 'shelves',
        component: () => import('@/views/shelf/ShelfListView.vue'),
        meta: { title: '分类管理' },
      },
      {
        path: 'shelves/:shelfId/books',
        name: 'books',
        component: () => import('@/views/book/BookListView.vue'),
        meta: { title: '文集' },
      },
      {
        path: 'books/:bookId',
        name: 'book-detail',
        component: () => import('@/views/book/BookDetailView.vue'),
        meta: { title: '文集详情' },
      },
      {
        path: 'pages/:pageId',
        name: 'page-detail',
        component: () => import('@/views/page/PageDetailView.vue'),
        meta: { title: '笔记' },
      },
      {
        path: 'bookmarks',
        name: 'bookmarks',
        component: () => import('@/views/bookmark/BookmarkListView.vue'),
        meta: { title: '网页收藏' },
      },
      {
        path: 'bookmarks/:bookmarkId',
        name: 'bookmark-detail',
        component: () => import('@/views/bookmark/BookmarkDetailView.vue'),
        meta: { title: '收藏详情' },
      },
      {
        path: 'tags',
        name: 'tags',
        component: () => import('@/views/tag/TagListView.vue'),
        meta: { title: '标签' },
      },
      {
        path: 'search',
        name: 'search',
        component: () => import('@/views/search/SearchView.vue'),
        meta: { title: '搜索' },
      },
    ],
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/gallery',
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach((to, from, next) => {
  document.title = `${to.meta.title || 'my-notes'} · my-notes`
  if (to.meta.public) {
    next()
    return
  }
  if (!getToken()) {
    next({ name: 'login', query: { redirect: to.fullPath } })
    return
  }
  next()
})

export default router
