<template>
  <div class="page-card">
    <div class="page-header">
      <h2>网页收藏</h2>
      <div style="display: flex; gap: 8px; flex-wrap: wrap">
        <el-select
          v-model="tagId"
          clearable
          placeholder="按标签筛选"
          style="width: 180px"
          @change="onFilter"
        >
          <el-option v-for="t in tags" :key="t.id" :label="t.name" :value="t.id" />
        </el-select>
        <el-input
          v-model="keyword"
          placeholder="搜索标题/摘要/链接"
          clearable
          style="width: 240px"
          @keyup.enter="onFilter"
        />
        <el-button @click="onFilter">查询</el-button>
        <el-button type="primary" @click="visible = true">添加收藏</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" @row-click="goDetail">
      <el-table-column prop="title" label="标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="url" label="链接" min-width="220" show-overflow-tooltip />
      <el-table-column label="抓取状态" width="110">
        <template #default="{ row }">
          {{ crawlLabel(row.crawlStatus) }}
        </template>
      </el-table-column>
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click.stop="onRecrawl(row)">重抓</el-button>
          <el-button link type="danger" @click.stop="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 16px; display: flex; justify-content: flex-end">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        v-model:current-page="page"
        :page-size="size"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="visible" title="添加网页收藏" width="520px">
      <el-form label-width="80px">
        <el-form-item label="链接" required>
          <el-input v-model="form.url" placeholder="https://" />
        </el-form-item>
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="可空，抓取后自动填充" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.note" type="textarea" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onCreate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  createBookmark,
  deleteBookmark,
  listBookmarks,
  recrawlBookmark,
} from '@/api/bookmark'
import { listTags } from '@/api/tag'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const list = ref([])
const tags = ref([])
const total = ref(0)
const page = ref(1)
const size = ref(20)
const keyword = ref('')
const tagId = ref(null)
const form = reactive({ url: '', title: '', note: '' })

async function loadTags() {
  const { data } = await listTags()
  tags.value = data || []
}

async function load() {
  loading.value = true
  try {
    const { data } = await listBookmarks({
      page: page.value,
      size: size.value,
      keyword: keyword.value || undefined,
      tagId: tagId.value || undefined,
    })
    list.value = data?.records || []
    total.value = Number(data?.total || 0)
  } finally {
    loading.value = false
  }
}

function onFilter() {
  page.value = 1
  load()
}

async function onCreate() {
  if (!form.url.trim()) {
    ElMessage.warning('请填写链接')
    return
  }
  saving.value = true
  try {
    await createBookmark({
      url: form.url.trim(),
      title: form.title,
      note: form.note,
    })
    ElMessage.success('已添加，后台抓取中')
    visible.value = false
    form.url = ''
    form.title = ''
    form.note = ''
    await load()
  } finally {
    saving.value = false
  }
}

async function onRecrawl(row) {
  await recrawlBookmark(row.id)
  ElMessage.success('已触发重新抓取')
  await load()
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除收藏「${row.title || row.url}」？`, '提示', { type: 'warning' })
  await deleteBookmark(row.id)
  ElMessage.success('已删除')
  await load()
}

function goDetail(row) {
  router.push({ name: 'bookmark-detail', params: { bookmarkId: row.id } })
}

function crawlLabel(status) {
  const map = {
    pending: '抓取中',
    success: '成功',
    failed: '失败',
    timeout: '超时',
  }
  return map[status] || status || '-'
}

onMounted(async () => {
  if (route.query.tagId) {
    tagId.value = Number(route.query.tagId)
  }
  await loadTags()
  await load()
})
</script>
