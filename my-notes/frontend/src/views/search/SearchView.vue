<template>
  <div class="page-card">
    <div class="page-header">
      <h2>统一搜索</h2>
    </div>
    <el-input
      v-model="keyword"
      placeholder="搜索笔记内容、附件名、收藏标题摘要、标签"
      clearable
      size="large"
      @keyup.enter="onSearch"
    >
      <template #append>
        <el-button type="primary" :loading="loading" @click="onSearch">搜索</el-button>
      </template>
    </el-input>

    <el-table v-loading="loading" :data="hits" style="margin-top: 16px" @row-click="onOpen">
      <el-table-column prop="type" label="类型" width="120" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column prop="summary" label="摘要" min-width="240" show-overflow-tooltip />
      <el-table-column prop="extra" label="附加信息" min-width="160" show-overflow-tooltip />
    </el-table>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { search } from '@/api/search'

const route = useRoute()
const router = useRouter()
const keyword = ref('')
const loading = ref(false)
const hits = ref([])

async function onSearch() {
  const q = keyword.value.trim()
  router.replace({ name: 'search', query: q ? { q } : {} })
  if (!q) {
    hits.value = []
    return
  }
  loading.value = true
  try {
    const { data } = await search(q)
    hits.value = data || []
  } finally {
    loading.value = false
  }
}

function onOpen(row) {
  if (row.type === 'page') {
    router.push({ name: 'page-detail', params: { pageId: row.id } })
  } else if (row.type === 'bookmark') {
    router.push({ name: 'bookmark-detail', params: { bookmarkId: row.id } })
  } else if (row.type === 'tag') {
    router.push({ name: 'tags' })
  }
}

watch(
  () => route.query.q,
  (q) => {
    keyword.value = q || ''
    if (keyword.value) onSearch()
  },
)

onMounted(() => {
  keyword.value = route.query.q || ''
  if (keyword.value) onSearch()
})
</script>
