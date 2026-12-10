<template>
  <div class="page-card" v-loading="loading">
    <div class="page-header">
      <div>
        <el-button link type="primary" @click="$router.back()">← 返回</el-button>
        <h2>{{ book?.name || '文集详情' }}</h2>
        <p class="muted">{{ book?.description || '章节可选；笔记可直接挂靠文集。章节支持改名与删除。' }}</p>
        <p v-if="book?.externalUrl" class="external-line">
          <el-link type="primary" :href="book.externalUrl" target="_blank" rel="noopener noreferrer">
            {{ book.externalUrl }}
          </el-link>
        </p>
      </div>
      <div>
        <el-button v-if="book?.externalUrl" type="success" @click="openExternal">打开在线文档</el-button>
        <el-button @click="openBookSettings">编辑文集</el-button>
        <el-button @click="openChapterDialog()">新建章节</el-button>
        <el-button type="primary" @click="openPageDialog()">新建笔记</el-button>
      </div>
    </div>

    <div class="cover-row" style="margin-bottom: 16px; padding: 12px 16px; border: 1px solid #eef2f7; border-radius: 8px">
      <div class="cover-preview">
        <img v-if="book?.coverUrl" :src="coverSrc(book.coverUrl)" alt="封面" />
        <div v-else class="cover-empty">暂无封面</div>
      </div>
      <div>
        <p class="muted" style="margin: 0 0 8px">资料馆卡片封面（建议横图）</p>
        <el-upload :show-file-list="false" accept="image/png,image/jpeg,image/gif,image/webp" :http-request="onUploadCover">
          <el-button :loading="coverUploading">上传封面</el-button>
        </el-upload>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="8">
        <h3>章节</h3>
        <div class="chapter-list">
          <div
            class="chapter-item"
            :class="{ active: activeChapterId === null }"
            @click="onSelectChapter(null)"
          >
            <span>全部 / 未分章节</span>
          </div>
          <div
            v-for="c in chapters"
            :key="c.id"
            class="chapter-item"
            :class="{ active: activeChapterId === c.id }"
            @click="onSelectChapter(c.id)"
          >
            <span class="chapter-name" :title="c.name">{{ c.name }}</span>
            <span class="chapter-actions" @click.stop>
              <el-button link type="primary" size="small" @click="openChapterDialog(c)">改名</el-button>
              <el-button link type="danger" size="small" @click="onDeleteChapter(c)">删除</el-button>
            </span>
          </div>
        </div>
      </el-col>
      <el-col :span="16">
        <h3>笔记</h3>
        <el-table :data="pages" @row-click="goPage">
          <el-table-column prop="title" label="标题" min-width="180" />
          <el-table-column label="章节" width="140">
            <template #default="{ row }">
              {{ chapterName(row.chapterId) }}
            </template>
          </el-table-column>
          <el-table-column prop="updatedAt" label="更新时间" width="180" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="danger" @click.stop="onDeletePage(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-col>
    </el-row>

    <el-dialog
      v-model="chapterVisible"
      :title="chapterForm.id ? '编辑章节' : '新建章节'"
      width="420px"
    >
      <el-form label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="chapterForm.name" maxlength="128" placeholder="例如：第一节" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="chapterForm.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="chapterForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="chapterVisible = false">取消</el-button>
        <el-button type="primary" :loading="chapterSaving" @click="saveChapter">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="bookVisible" title="编辑文集" width="520px">
      <el-form label-width="90px">
        <el-form-item label="名称" required>
          <el-input v-model="bookForm.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="bookForm.description" type="textarea" maxlength="512" />
        </el-form-item>
        <el-form-item label="在线地址">
          <el-input
            v-model="bookForm.externalUrl"
            placeholder="https://... 官方文档或 bookstack 等在线地址"
            maxlength="1024"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="bookForm.sortOrder" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bookVisible = false">取消</el-button>
        <el-button type="primary" :loading="bookSaving" @click="saveBookSettings">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pageVisible" title="新建笔记" width="860px" top="5vh">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="pageForm.title" />
        </el-form-item>
        <el-form-item label="章节">
          <el-select v-model="pageForm.chapterId" clearable placeholder="可不选，直接挂文集">
            <el-option v-for="c in chapters" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="正文">
          <MarkdownEditor v-model="pageForm.contentMd" height="360px" :preview="true" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pageVisible = false">取消</el-button>
        <el-button type="primary" @click="savePage">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import { getBook, updateBook, uploadBookCover } from '@/api/book'
import { toViewUrl } from '@/utils/fileUrl'
import { createChapter, deleteChapter, listChapters, updateChapter } from '@/api/chapter'
import { createPage, deletePage, listPages } from '@/api/page'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const chapterSaving = ref(false)
const bookSaving = ref(false)
const coverUploading = ref(false)
const bookVisible = ref(false)
const book = ref(null)
const bookForm = reactive({
  name: '',
  description: '',
  externalUrl: '',
  sortOrder: 0,
})
const chapters = ref([])
const pages = ref([])
const activeChapterId = ref(null)
const chapterVisible = ref(false)
const pageVisible = ref(false)
const chapterForm = reactive({
  id: null,
  name: '',
  description: '',
  sortOrder: 0,
})
const pageForm = reactive({ title: '', chapterId: null, contentMd: '' })

const bookId = () => Number(route.params.bookId)

function chapterName(chapterId) {
  if (!chapterId) return '未分章节'
  return chapters.value.find((c) => c.id === chapterId)?.name || `#${chapterId}`
}

async function loadBook() {
  const { data } = await getBook(bookId())
  book.value = data
}

async function loadChapters() {
  const { data } = await listChapters(bookId())
  chapters.value = data || []
}

async function loadPages() {
  const { data } = await listPages(bookId(), activeChapterId.value || undefined)
  pages.value = data || []
}

async function loadAll() {
  loading.value = true
  try {
    await Promise.all([loadBook(), loadChapters(), loadPages()])
  } finally {
    loading.value = false
  }
}

function onSelectChapter(id) {
  activeChapterId.value = id
  loadPages()
}

function openChapterDialog(row) {
  chapterForm.id = row?.id || null
  chapterForm.name = row?.name || ''
  chapterForm.description = row?.description || ''
  chapterForm.sortOrder = row?.sortOrder ?? 0
  chapterVisible.value = true
}

async function saveChapter() {
  if (!chapterForm.name.trim()) {
    ElMessage.warning('请填写章节名')
    return
  }
  chapterSaving.value = true
  try {
    const payload = {
      bookId: bookId(),
      name: chapterForm.name.trim(),
      description: chapterForm.description,
      sortOrder: chapterForm.sortOrder,
    }
    if (chapterForm.id) {
      await updateChapter(chapterForm.id, payload)
      ElMessage.success('章节已更新')
    } else {
      await createChapter(payload)
      ElMessage.success('章节已创建')
    }
    chapterVisible.value = false
    await loadChapters()
  } finally {
    chapterSaving.value = false
  }
}

async function onDeleteChapter(row) {
  await ElMessageBox.confirm(
    `确认删除章节「${row.name}」？其下笔记不会删除，会变为未分章节（仍挂在本文集）。`,
    '提示',
    { type: 'warning' },
  )
  await deleteChapter(row.id)
  if (activeChapterId.value === row.id) {
    activeChapterId.value = null
  }
  ElMessage.success('章节已删除')
  await Promise.all([loadChapters(), loadPages()])
}

function openPageDialog() {
  pageForm.title = ''
  pageForm.chapterId = activeChapterId.value
  pageForm.contentMd = ''
  pageVisible.value = true
}

async function savePage() {
  if (!pageForm.title.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  const { data } = await createPage({
    bookId: bookId(),
    chapterId: pageForm.chapterId || null,
    title: pageForm.title.trim(),
    contentMd: pageForm.contentMd,
  })
  ElMessage.success('笔记已创建')
  pageVisible.value = false
  router.push({ name: 'page-detail', params: { pageId: data.id } })
}

async function onDeletePage(row) {
  await ElMessageBox.confirm(`确认删除笔记「${row.title}」？`, '提示', { type: 'warning' })
  await deletePage(row.id)
  ElMessage.success('已删除')
  await loadPages()
}

function goPage(row) {
  router.push({ name: 'page-detail', params: { pageId: row.id } })
}

function openExternal() {
  if (!book.value?.externalUrl) return
  window.open(book.value.externalUrl, '_blank', 'noopener,noreferrer')
}

function coverSrc(url) {
  return toViewUrl(url)
}

async function onUploadCover(option) {
  coverUploading.value = true
  try {
    const { data } = await uploadBookCover(bookId(), option.file)
    book.value = data
    ElMessage.success('封面已更新')
  } finally {
    coverUploading.value = false
  }
}

function openBookSettings() {
  bookForm.name = book.value?.name || ''
  bookForm.description = book.value?.description || ''
  bookForm.externalUrl = book.value?.externalUrl || ''
  bookForm.sortOrder = book.value?.sortOrder ?? 0
  bookVisible.value = true
}

async function saveBookSettings() {
  if (!bookForm.name.trim()) {
    ElMessage.warning('请填写名称')
    return
  }
  bookSaving.value = true
  try {
    const { data } = await updateBook(bookId(), {
      shelfId: book.value.shelfId,
      name: bookForm.name.trim(),
      description: bookForm.description,
      externalUrl: bookForm.externalUrl.trim(),
      coverUrl: book.value.coverUrl,
      sortOrder: bookForm.sortOrder,
    })
    book.value = data
    bookVisible.value = false
    ElMessage.success('文集已更新')
  } finally {
    bookSaving.value = false
  }
}

watch(() => route.params.bookId, loadAll)
onMounted(loadAll)
</script>

<style scoped>
.external-line {
  margin: 6px 0 0;
  max-width: 640px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cover-row {
  display: flex;
  align-items: center;
  gap: 16px;
}

.cover-preview {
  width: 160px;
  height: 96px;
  border-radius: 8px;
  overflow: hidden;
  background: #e5e7eb;
  flex-shrink: 0;
}

.cover-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.cover-empty {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  font-size: 13px;
}

.chapter-list {
  border: 1px solid #eef2f7;
  border-radius: 8px;
  overflow: hidden;
}

.chapter-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  padding: 10px 12px;
  cursor: pointer;
  border-bottom: 1px solid #f1f5f9;
}

.chapter-item:last-child {
  border-bottom: none;
}

.chapter-item:hover {
  background: #f8fafc;
}

.chapter-item.active {
  background: #eff6ff;
  color: #1d4ed8;
}

.chapter-name {
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chapter-actions {
  flex-shrink: 0;
  opacity: 0.85;
}
</style>
