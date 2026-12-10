<template>
  <div class="page-card" v-loading="loading">
    <div class="page-header">
      <div>
        <el-button link type="primary" @click="$router.back()">← 返回</el-button>
        <h2>{{ form.title || '收藏详情' }}</h2>
        <p class="muted">
          <a :href="form.url" target="_blank" rel="noopener">{{ form.url }}</a>
          · 状态 {{ form.crawlStatus }}
        </p>
      </div>
      <div>
        <el-button v-if="form.snapshotHtmlKey" @click="snapshotVisible = true">预览快照</el-button>
        <el-button type="success" @click="openSinkDialog">沉淀到文集</el-button>
        <el-button @click="onRecrawl">重新抓取</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </div>
    </div>

    <el-row :gutter="16">
      <el-col :span="14">
        <el-form label-position="top">
          <el-form-item label="标题">
            <el-input v-model="form.title" />
          </el-form-item>
          <el-form-item label="摘要">
            <el-input v-model="form.summary" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="备注">
            <el-input v-model="form.note" type="textarea" :rows="3" />
          </el-form-item>
          <el-form-item label="标签">
            <TagPicker v-if="form.id" target-type="bookmark" :target-id="form.id" />
          </el-form-item>
          <el-form-item>
            <template #label>
              <div class="label-row">
                <span>正文摘录</span>
                <span class="muted tip">选中文字后可添加高亮批注</span>
              </div>
            </template>
            <div
              ref="contentRef"
              class="content-panel"
              @mouseup="onSelectText"
            >{{ form.contentText || '暂无正文，可重新抓取' }}</div>
          </el-form-item>
          <el-alert
            v-if="form.crawlError"
            :title="form.crawlError"
            type="error"
            show-icon
            :closable="false"
          />
        </el-form>
      </el-col>

      <el-col :span="10">
        <div class="side-block">
          <div class="page-header">
            <h3>高亮批注</h3>
            <el-button size="small" @click="openHighlightDialog()">手动添加</el-button>
          </div>
          <el-empty v-if="!highlights.length" description="暂无高亮" :image-size="64" />
          <div v-for="item in highlights" :key="item.id" class="highlight-item">
            <div class="hl-bar" :style="{ background: colorMap[item.color] || item.color }" />
            <div class="hl-body">
              <p class="hl-text">{{ item.selectedText }}</p>
              <p v-if="item.note" class="muted">批注：{{ item.note }}</p>
              <div class="hl-actions">
                <el-button link type="danger" size="small" @click="onDeleteHighlight(item)">删除</el-button>
              </div>
            </div>
          </div>
        </div>

        <div class="side-block" style="margin-top: 16px">
          <div class="page-header">
            <h3>关联笔记</h3>
            <el-button size="small" type="primary" @click="openLinkDialog">关联笔记</el-button>
          </div>
          <el-empty v-if="!linkedPages.length" description="暂无关联" :image-size="64" />
          <el-table v-else :data="linkedPages" size="small">
            <el-table-column prop="title" label="笔记标题" min-width="140" show-overflow-tooltip />
            <el-table-column label="操作" width="140">
              <template #default="{ row }">
                <el-button link type="primary" @click="goPage(row.pageId)">打开</el-button>
                <el-button link type="danger" @click="onUnlink(row)">取消</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="highlightVisible" title="添加高亮批注" width="480px">
      <el-form label-width="80px">
        <el-form-item label="选中文本" required>
          <el-input v-model="highlightForm.selectedText" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="批注">
          <el-input v-model="highlightForm.note" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-radio-group v-model="highlightForm.color">
            <el-radio-button label="yellow">黄</el-radio-button>
            <el-radio-button label="green">绿</el-radio-button>
            <el-radio-button label="pink">粉</el-radio-button>
            <el-radio-button label="blue">蓝</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="highlightVisible = false">取消</el-button>
        <el-button type="primary" :loading="highlightSaving" @click="saveHighlight">保存</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="snapshotVisible" title="网页快照预览" size="70%">
      <iframe
        v-if="snapshotVisible && form.id"
        class="snapshot-frame"
        :src="snapshotSrc"
        title="snapshot"
      />
      <el-empty v-else description="暂无快照" />
    </el-drawer>

    <el-dialog v-model="sinkVisible" title="沉淀到文集" width="480px">
      <p class="muted" style="margin-top: 0">
        将根据收藏标题、摘要、备注与抓取正文生成一篇本地笔记，并自动关联本收藏。
      </p>
      <el-form label-width="80px">
        <el-form-item label="分类">
          <el-select v-model="sinkForm.shelfId" placeholder="选择分类" style="width: 100%" @change="onSinkShelfChange">
            <el-option v-for="s in shelves" :key="s.id" :label="s.name" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="文集" required>
          <el-select v-model="sinkForm.bookId" placeholder="选择文集" style="width: 100%">
            <el-option v-for="b in sinkBooks" :key="b.id" :label="b.name" :value="b.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="章节">
          <el-select v-model="sinkForm.chapterId" clearable placeholder="可不选" style="width: 100%">
            <el-option v-for="c in sinkChapters" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sinkVisible = false">取消</el-button>
        <el-button type="primary" :loading="sinkSaving" @click="onSink">生成笔记</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="linkVisible" title="关联笔记" width="560px">
      <el-input
        v-model="pageKeyword"
        placeholder="搜索笔记标题/内容"
        clearable
        @keyup.enter="searchPages"
      >
        <template #append>
          <el-button @click="searchPages">搜索</el-button>
        </template>
      </el-input>
      <el-table
        v-loading="pageSearching"
        :data="pageHits"
        style="margin-top: 12px"
        size="small"
        @row-click="onPickPage"
      >
        <el-table-column prop="title" label="标题" />
        <el-table-column prop="summary" label="摘要" show-overflow-tooltip />
        <el-table-column label="操作" width="90">
          <template #default="{ row }">
            <el-button link type="primary" @click.stop="onPickPage(row)">关联</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import TagPicker from '@/components/TagPicker.vue'
import {
  addHighlight,
  deleteHighlight,
  getBookmark,
  linkPage,
  listHighlights,
  listLinkedPages,
  recrawlBookmark,
  sinkBookmarkToBook,
  unlinkPage,
  updateBookmark,
} from '@/api/bookmark'
import { listBooks } from '@/api/book'
import { listChapters } from '@/api/chapter'
import { getPage } from '@/api/page'
import { listShelves } from '@/api/shelf'
import { search } from '@/api/search'
import { bookmarkSnapshotUrl } from '@/utils/fileUrl'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const contentRef = ref()
const highlights = ref([])
const linkedPages = ref([])

const highlightVisible = ref(false)
const highlightSaving = ref(false)
const highlightForm = reactive({
  selectedText: '',
  note: '',
  color: 'yellow',
  startOffset: null,
  endOffset: null,
})

const linkVisible = ref(false)
const pageKeyword = ref('')
const pageSearching = ref(false)
const pageHits = ref([])

const snapshotVisible = ref(false)
const sinkVisible = ref(false)
const sinkSaving = ref(false)
const shelves = ref([])
const sinkBooks = ref([])
const sinkChapters = ref([])
const sinkForm = reactive({
  shelfId: null,
  bookId: null,
  chapterId: null,
})

const snapshotSrc = computed(() => (form.id ? bookmarkSnapshotUrl(form.id) : ''))

const colorMap = {
  yellow: '#fde047',
  green: '#86efac',
  pink: '#f9a8d4',
  blue: '#93c5fd',
}

const form = reactive({
  id: null,
  url: '',
  title: '',
  summary: '',
  note: '',
  contentText: '',
  crawlStatus: '',
  crawlError: '',
  snapshotHtmlKey: '',
})

const bookmarkId = () => Number(route.params.bookmarkId)

async function load() {
  loading.value = true
  try {
    const { data } = await getBookmark(bookmarkId())
    Object.assign(form, data || {})
    await Promise.all([loadHighlights(), loadLinkedPages()])
  } finally {
    loading.value = false
  }
}

async function loadHighlights() {
  const { data } = await listHighlights(bookmarkId())
  highlights.value = data || []
}

async function loadLinkedPages() {
  const { data } = await listLinkedPages(bookmarkId())
  const rels = data || []
  const rows = []
  for (const rel of rels) {
    try {
      const pageRes = await getPage(rel.pageId)
      rows.push({
        id: rel.id,
        pageId: rel.pageId,
        title: pageRes.data?.title || `笔记 #${rel.pageId}`,
        createdAt: rel.createdAt,
      })
    } catch (e) {
      rows.push({
        id: rel.id,
        pageId: rel.pageId,
        title: `笔记 #${rel.pageId}`,
        createdAt: rel.createdAt,
      })
    }
  }
  linkedPages.value = rows
}

async function onSave() {
  saving.value = true
  try {
    const { data } = await updateBookmark(bookmarkId(), {
      title: form.title,
      summary: form.summary,
      note: form.note,
    })
    Object.assign(form, data || {})
    ElMessage.success('已保存')
  } finally {
    saving.value = false
  }
}

async function onRecrawl() {
  await recrawlBookmark(bookmarkId())
  ElMessage.success('已触发重新抓取')
  await load()
}

function onSelectText() {
  const selection = window.getSelection()
  if (!selection || selection.isCollapsed) return
  const text = selection.toString().trim()
  if (!text || text.length < 2) return
  if (!contentRef.value?.contains(selection.anchorNode)) return

  const full = form.contentText || ''
  const start = full.indexOf(text)
  openHighlightDialog({
    selectedText: text,
    startOffset: start >= 0 ? start : null,
    endOffset: start >= 0 ? start + text.length : null,
  })
}

function openHighlightDialog(preset = {}) {
  highlightForm.selectedText = preset.selectedText || ''
  highlightForm.note = ''
  highlightForm.color = 'yellow'
  highlightForm.startOffset = preset.startOffset ?? null
  highlightForm.endOffset = preset.endOffset ?? null
  highlightVisible.value = true
}

async function saveHighlight() {
  if (!highlightForm.selectedText.trim()) {
    ElMessage.warning('请填写选中文本')
    return
  }
  highlightSaving.value = true
  try {
    await addHighlight(bookmarkId(), {
      selectedText: highlightForm.selectedText.trim(),
      note: highlightForm.note,
      color: highlightForm.color,
      startOffset: highlightForm.startOffset,
      endOffset: highlightForm.endOffset,
    })
    ElMessage.success('高亮已添加')
    highlightVisible.value = false
    await loadHighlights()
  } finally {
    highlightSaving.value = false
  }
}

async function onDeleteHighlight(item) {
  await ElMessageBox.confirm('确认删除该高亮？', '提示', { type: 'warning' })
  await deleteHighlight(bookmarkId(), item.id)
  ElMessage.success('已删除')
  await loadHighlights()
}

function openLinkDialog() {
  pageKeyword.value = ''
  pageHits.value = []
  linkVisible.value = true
}

async function searchPages() {
  const q = pageKeyword.value.trim()
  if (!q) {
    ElMessage.warning('请输入关键词')
    return
  }
  pageSearching.value = true
  try {
    const { data } = await search(q, 30)
    pageHits.value = (data || []).filter((item) => item.type === 'page')
  } finally {
    pageSearching.value = false
  }
}

async function onPickPage(row) {
  await linkPage(bookmarkId(), row.id)
  ElMessage.success('已关联笔记')
  linkVisible.value = false
  await loadLinkedPages()
}

async function onUnlink(row) {
  await ElMessageBox.confirm(`取消关联「${row.title}」？`, '提示', { type: 'warning' })
  await unlinkPage(bookmarkId(), row.pageId)
  ElMessage.success('已取消关联')
  await loadLinkedPages()
}

function goPage(pageId) {
  router.push({ name: 'page-detail', params: { pageId } })
}

async function openSinkDialog() {
  sinkForm.shelfId = null
  sinkForm.bookId = null
  sinkForm.chapterId = null
  sinkBooks.value = []
  sinkChapters.value = []
  const { data } = await listShelves()
  shelves.value = data || []
  sinkVisible.value = true
}

async function onSinkShelfChange(shelfId) {
  sinkForm.bookId = null
  sinkForm.chapterId = null
  sinkChapters.value = []
  if (!shelfId) {
    sinkBooks.value = []
    return
  }
  const { data } = await listBooks(shelfId)
  sinkBooks.value = data || []
}

watch(
  () => sinkForm.bookId,
  async (bookId) => {
    sinkForm.chapterId = null
    if (!bookId) {
      sinkChapters.value = []
      return
    }
    const { data } = await listChapters(bookId)
    sinkChapters.value = data || []
  },
)

async function onSink() {
  if (!sinkForm.bookId) {
    ElMessage.warning('请选择文集')
    return
  }
  sinkSaving.value = true
  try {
    const { data } = await sinkBookmarkToBook(bookmarkId(), {
      bookId: sinkForm.bookId,
      chapterId: sinkForm.chapterId || null,
    })
    ElMessage.success('已沉淀为本地笔记')
    sinkVisible.value = false
    await loadLinkedPages()
    if (data?.id) {
      router.push({ name: 'page-detail', params: { pageId: data.id } })
    }
  } finally {
    sinkSaving.value = false
  }
}

watch(() => route.params.bookmarkId, load)
onMounted(load)
</script>

<style scoped>
.label-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tip {
  font-weight: 400;
}

.content-panel {
  min-height: 280px;
  max-height: 520px;
  overflow: auto;
  padding: 12px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fafafa;
  white-space: pre-wrap;
  line-height: 1.7;
  user-select: text;
  cursor: text;
}

.side-block {
  background: #fff;
  border: 1px solid #eef2f7;
  border-radius: 10px;
  padding: 12px 14px;
}

.side-block h3 {
  margin: 0;
  font-size: 16px;
}

.highlight-item {
  display: flex;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px solid #f1f5f9;
}

.highlight-item:last-child {
  border-bottom: none;
}

.hl-bar {
  width: 4px;
  border-radius: 4px;
  flex-shrink: 0;
}

.hl-text {
  margin: 0 0 4px;
  font-size: 13px;
  line-height: 1.5;
}

.hl-actions {
  margin-top: 4px;
}

.snapshot-frame {
  width: 100%;
  height: calc(100vh - 120px);
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  background: #fff;
}
</style>
