<template>
  <div>
    <div class="page-header">
      <h2>仪表盘</h2>
      <div>
        <el-button @click="$router.push('/gallery')">资料馆</el-button>
        <el-button :loading="exporting" @click="onExport">导出备份</el-button>
        <el-button :icon="Refresh" @click="load">刷新</el-button>
      </div>
    </div>

    <el-row :gutter="16" v-loading="loading">
      <el-col :span="4" v-for="item in cards" :key="item.label">
        <div class="page-card stat-card">
          <div class="stat-value">{{ item.value }}</div>
          <div class="muted">{{ item.label }}</div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top: 16px">
      <el-col :span="12">
        <div class="page-card">
          <div class="page-header">
            <h2>最近更新笔记</h2>
          </div>
          <el-empty v-if="!stats.recentPages?.length" description="暂无笔记" />
          <el-table v-else :data="stats.recentPages" size="small" @row-click="goPage">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="updatedAt" label="更新时间" width="180" />
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <div class="page-header">
            <h2>最近收藏</h2>
          </div>
          <el-empty v-if="!stats.recentBookmarks?.length" description="暂无收藏" />
          <el-table v-else :data="stats.recentBookmarks" size="small" @row-click="goBookmark">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="updatedAt" label="更新时间" width="180" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getDashboard } from '@/api/dashboard'
import { exportLibraryZip } from '@/api/export'

const router = useRouter()
const loading = ref(false)
const exporting = ref(false)
const stats = reactive({
  pageCount: 0,
  bookmarkCount: 0,
  shelfCount: 0,
  bookCount: 0,
  tagCount: 0,
  recentPages: [],
  recentBookmarks: [],
})

const cards = computed(() => [
  { label: '笔记', value: stats.pageCount },
  { label: '收藏', value: stats.bookmarkCount },
  { label: '分类', value: stats.shelfCount },
  { label: '文集', value: stats.bookCount },
  { label: '标签', value: stats.tagCount },
])

async function load() {
  loading.value = true
  try {
    const { data } = await getDashboard()
    Object.assign(stats, data || {})
  } finally {
    loading.value = false
  }
}

function goPage(row) {
  router.push({ name: 'page-detail', params: { pageId: row.id } })
}

function goBookmark(row) {
  router.push({ name: 'bookmark-detail', params: { bookmarkId: row.id } })
}

async function onExport() {
  exporting.value = true
  try {
    const res = await exportLibraryZip()
    const blob = res.data instanceof Blob ? res.data : new Blob([res.data], { type: 'application/zip' })
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `my-notes-export-${Date.now()}.zip`
    a.click()
    URL.revokeObjectURL(url)
    ElMessage.success('备份已开始下载')
  } finally {
    exporting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1d4ed8;
  margin-bottom: 4px;
}
</style>
