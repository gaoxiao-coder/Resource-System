<template>
  <div class="gallery" v-loading="loading">
    <div class="page-header">
      <div>
        <h2>资料馆</h2>
        <p class="muted">有在线地址优先打开文档；本地笔记可沉淀批注。支持导出 Markdown 备份。</p>
      </div>
      <div class="header-actions">
        <el-button :loading="exporting" @click="onExport">导出备份</el-button>
        <el-button @click="$router.push('/library')">树形知识库</el-button>
        <el-button @click="$router.push('/shelves')">管理分类</el-button>
      </div>
    </div>

    <div class="toolbar page-card">
      <el-select
        v-model="shelfId"
        clearable
        placeholder="全部分类"
        style="width: 180px"
        @change="loadBooks"
      >
        <el-option
          v-for="s in shelves"
          :key="s.id"
          :label="s.name"
          :value="s.id"
        />
      </el-select>
      <el-select
        v-model="tagId"
        clearable
        placeholder="按标签"
        style="width: 160px"
        @change="loadBooks"
      >
        <el-option
          v-for="t in tags"
          :key="t.id"
          :label="t.name"
          :value="t.id"
        />
      </el-select>
      <el-input
        v-model="keyword"
        clearable
        placeholder="搜索文集名称 / 描述"
        style="width: 260px"
        @keyup.enter="loadBooks"
        @clear="loadBooks"
      >
        <template #append>
          <el-button :icon="Search" @click="loadBooks" />
        </template>
      </el-input>
    </div>

    <div v-if="shelfChips.length" class="shelf-chips">
      <button
        class="chip"
        :class="{ active: shelfId == null }"
        @click="selectShelf(null)"
      >
        全部
      </button>
      <button
        v-for="s in shelfChips"
        :key="s.id"
        class="chip"
        :class="{ active: shelfId === s.id }"
        @click="selectShelf(s.id)"
      >
        {{ s.name }}
        <span class="count">{{ shelfBookCount(s.id) }}</span>
      </button>
    </div>

    <el-empty v-if="!loading && !books.length" description="暂无文集，可先管理分类创建" />

    <div v-else class="card-grid">
      <article
        v-for="book in books"
        :key="book.id"
        class="book-card"
        @click="openBook(book)"
      >
        <div
          class="cover"
          :style="coverStyle(book)"
        >
          <img v-if="book.coverUrl" :src="coverSrc(book.coverUrl)" :alt="book.name" />
          <div v-else class="cover-fallback">
            <span class="cover-title">{{ book.name }}</span>
            <span class="cover-shelf">{{ book.shelfName || '未分类' }}</span>
          </div>
          <span v-if="book.externalUrl" class="online-badge">在线文档</span>
        </div>
        <div class="meta">
          <h3 class="name" :title="book.name">{{ book.name }}</h3>
          <p class="desc">{{ book.description || '暂无描述' }}</p>
          <div class="stats">
            <span>{{ book.chapterCount || 0 }} 章</span>
            <span>{{ book.pageCount || 0 }} 篇</span>
            <span v-if="book.updatedAt">{{ formatDate(book.updatedAt) }}</span>
          </div>
          <div v-if="book.tags?.length" class="tags">
            <el-tag
              v-for="tag in book.tags"
              :key="tag"
              size="small"
              effect="plain"
              type="info"
            >
              {{ tag }}
            </el-tag>
          </div>
          <div class="card-actions" @click.stop>
            <el-button
              v-if="book.externalUrl"
              type="primary"
              size="small"
              @click="openExternal(book.externalUrl)"
            >
              打开在线文档
            </el-button>
            <el-button size="small" @click="openLocal(book.id)">本地笔记</el-button>
          </div>
        </div>
      </article>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { listGalleryBooks } from '@/api/gallery'
import { listShelves } from '@/api/shelf'
import { listTags } from '@/api/tag'
import { exportLibraryZip } from '@/api/export'
import { toViewUrl } from '@/utils/fileUrl'
import { ElMessage } from 'element-plus'

const router = useRouter()
const loading = ref(false)
const exporting = ref(false)
const books = ref([])
const shelves = ref([])
const tags = ref([])
const shelfId = ref(null)
const tagId = ref(null)
const keyword = ref('')
const shelfCounts = ref({})

const palette = [
  ['#0f766e', '#134e4a'],
  ['#1d4ed8', '#1e3a8a'],
  ['#b45309', '#78350f'],
  ['#be123c', '#881337'],
  ['#7c3aed', '#4c1d95'],
  ['#0369a1', '#0c4a6e'],
  ['#15803d', '#14532d'],
  ['#c2410c', '#7c2d12'],
]

const shelfChips = computed(() => shelves.value || [])

function coverStyle(book) {
  if (book.coverUrl) return {}
  const idx = Math.abs(hashCode(book.name || String(book.id))) % palette.length
  const [from, to] = palette[idx]
  return {
    background: `linear-gradient(145deg, ${from} 0%, ${to} 100%)`,
  }
}

function hashCode(str) {
  let h = 0
  for (let i = 0; i < str.length; i += 1) {
    h = (h << 5) - h + str.charCodeAt(i)
    h |= 0
  }
  return h
}

function shelfBookCount(id) {
  return shelfCounts.value[id] || 0
}

function selectShelf(id) {
  shelfId.value = id
  loadBooks()
}

function formatDate(value) {
  if (!value) return ''
  return String(value).slice(0, 10)
}

function openExternal(url) {
  if (!url) return
  window.open(url, '_blank', 'noopener,noreferrer')
}

function openLocal(id) {
  router.push({ name: 'book-detail', params: { bookId: id } })
}

function openBook(book) {
  if (book?.externalUrl) {
    openExternal(book.externalUrl)
    return
  }
  openLocal(book.id)
}

function coverSrc(coverUrl) {
  return toViewUrl(coverUrl)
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

async function loadMeta() {
  const [shelfRes, tagRes] = await Promise.all([listShelves(), listTags()])
  shelves.value = shelfRes.data || []
  tags.value = tagRes.data || []
}

async function loadBooks() {
  loading.value = true
  try {
    const res = await listGalleryBooks({
      shelfId: shelfId.value || undefined,
      tagId: tagId.value || undefined,
      keyword: keyword.value.trim() || undefined,
    })
    books.value = res.data || []
    if (!shelfId.value && !tagId.value && !keyword.value.trim()) {
      const map = {}
      for (const b of books.value) {
        map[b.shelfId] = (map[b.shelfId] || 0) + 1
      }
      shelfCounts.value = map
    }
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  await loadMeta()
  await loadBooks()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
  padding: 14px 16px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.shelf-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 18px;
}

.chip {
  border: 1px solid #d1d5db;
  background: #fff;
  color: #374151;
  border-radius: 999px;
  padding: 6px 14px;
  cursor: pointer;
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.chip:hover {
  border-color: #94a3b8;
}

.chip.active {
  background: #1f2a37;
  border-color: #1f2a37;
  color: #fff;
}

.chip .count {
  opacity: 0.7;
  font-size: 12px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 18px;
}

.book-card {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.18s ease, box-shadow 0.18s ease;
  display: flex;
  flex-direction: column;
}

.book-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 24px rgba(15, 23, 42, 0.12);
}

.cover {
  height: 150px;
  position: relative;
  overflow: hidden;
}

.online-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(15, 23, 42, 0.72);
  color: #fff;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
}

.cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-fallback {
  height: 100%;
  padding: 18px 16px;
  color: #fff;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.cover-title {
  font-size: 18px;
  font-weight: 700;
  line-height: 1.35;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.25);
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.cover-shelf {
  font-size: 12px;
  opacity: 0.85;
}

.meta {
  padding: 12px 14px 14px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.name {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.desc {
  margin: 0;
  color: #6b7280;
  font-size: 12px;
  line-height: 1.5;
  min-height: 36px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.stats {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  color: #9ca3af;
  font-size: 12px;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  margin-top: 2px;
}

.card-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 6px;
}
</style>
