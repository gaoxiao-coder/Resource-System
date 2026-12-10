<template>
  <div class="page-card" v-loading="loading">
    <div class="page-header">
      <div>
        <el-button link type="primary" @click="$router.back()">← 返回</el-button>
        <h2>{{ form.title || '笔记详情' }}</h2>
        <p class="muted">版本 {{ form.versionNo || 1 }} · 更新于 {{ form.updatedAt || '-' }}</p>
      </div>
      <div>
        <el-button type="primary" plain @click="readMode = !readMode">
          {{ readMode ? '编辑' : '阅读模式' }}
        </el-button>
        <el-button @click="loadVersions">版本历史</el-button>
        <el-button v-if="!readMode" type="primary" :loading="saving" @click="onSave">保存</el-button>
        <el-button type="danger" plain @click="onDelete">删除</el-button>
      </div>
    </div>

    <template v-if="readMode">
      <div class="read-meta">
        <h1 class="read-title">{{ form.title }}</h1>
        <p v-if="form.summary" class="muted">{{ form.summary }}</p>
        <div class="tag-row">
          <TagPicker v-if="form.id" target-type="page" :target-id="form.id" />
        </div>
      </div>
      <div class="read-body">
        <MarkdownPreview :model-value="form.contentMd || ''" :editor-id="`page-read-${form.id || 'x'}`" />
      </div>
      <p class="muted tip-line">
        提示：阅读模式按 Markdown 渲染。标题用 # / ##，表格用 | 列 |，列表用 - 或 1.；可用工具栏插入格式。
      </p>
    </template>

    <el-form v-else label-position="top">
      <el-form-item label="标题">
        <el-input v-model="form.title" maxlength="256" />
      </el-form-item>
      <el-form-item label="摘要">
        <el-input v-model="form.summary" maxlength="512" />
      </el-form-item>
      <el-form-item label="标签">
        <TagPicker v-if="form.id" target-type="page" :target-id="form.id" />
      </el-form-item>
      <el-form-item label="Markdown 正文">
        <MarkdownEditor
          v-model="form.contentMd"
          height="640px"
          :biz-id="form.id"
          biz-type="page"
        />
      </el-form-item>
      <el-form-item label="变更说明">
        <el-input v-model="form.changeSummary" maxlength="256" placeholder="可选，写入版本历史" />
      </el-form-item>
    </el-form>

    <el-divider />
    <div class="page-header">
      <h2>附件</h2>
      <el-upload :show-file-list="false" :http-request="onUpload">
        <el-button>上传附件</el-button>
      </el-upload>
    </div>
    <el-table :data="attachments" size="small">
      <el-table-column prop="fileName" label="文件名" />
      <el-table-column prop="fileSize" label="大小" width="120" />
      <el-table-column prop="createdAt" label="上传时间" width="180" />
      <el-table-column label="操作" width="100">
        <template #default="{ row }">
          <el-button link type="danger" @click="onDeleteAttachment(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-drawer v-model="versionVisible" title="版本历史" size="40%">
      <el-timeline>
        <el-timeline-item
          v-for="v in versions"
          :key="v.id"
          :timestamp="v.createdAt"
          placement="top"
        >
          <p>v{{ v.versionNo }} · {{ v.title }}</p>
          <p class="muted">{{ v.changeSummary || '无说明' }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import MarkdownPreview from '@/components/MarkdownPreview.vue'
import TagPicker from '@/components/TagPicker.vue'
import { deletePage, getPage, listPageVersions, updatePage } from '@/api/page'
import { deleteAttachment, listAttachments, uploadAttachment } from '@/api/attachment'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const readMode = ref(true)
const versionVisible = ref(false)
const versions = ref([])
const attachments = ref([])
const form = reactive({
  id: null,
  bookId: null,
  chapterId: null,
  title: '',
  summary: '',
  contentMd: '',
  changeSummary: '',
  versionNo: 1,
  updatedAt: '',
})

const pageId = () => Number(route.params.pageId)

async function load() {
  loading.value = true
  try {
    const { data } = await getPage(pageId())
    Object.assign(form, data || {})
    form.changeSummary = ''
    readMode.value = true
    await loadAttachments()
  } finally {
    loading.value = false
  }
}

async function loadAttachments() {
  const { data } = await listAttachments('page', pageId())
  attachments.value = data || []
}

async function onSave() {
  saving.value = true
  try {
    const { data } = await updatePage(pageId(), {
      bookId: form.bookId,
      chapterId: form.chapterId,
      title: form.title,
      summary: form.summary,
      contentMd: form.contentMd,
      changeSummary: form.changeSummary,
    })
    Object.assign(form, data || {})
    form.changeSummary = ''
    ElMessage.success('已保存')
    readMode.value = true
  } finally {
    saving.value = false
  }
}

async function onDelete() {
  await ElMessageBox.confirm('确认删除该笔记？', '提示', { type: 'warning' })
  await deletePage(pageId())
  ElMessage.success('已删除')
  router.back()
}

async function loadVersions() {
  const { data } = await listPageVersions(pageId())
  versions.value = data || []
  versionVisible.value = true
}

async function onUpload(option) {
  await uploadAttachment('page', pageId(), option.file)
  ElMessage.success('上传成功')
  await loadAttachments()
}

async function onDeleteAttachment(row) {
  await deleteAttachment(row.id)
  ElMessage.success('附件已删除')
  await loadAttachments()
}

watch(() => route.params.pageId, load)
onMounted(load)
</script>

<style scoped>
.read-meta {
  margin-bottom: 12px;
}

.read-title {
  margin: 0 0 8px;
  font-size: 28px;
  line-height: 1.3;
}

.tag-row {
  margin-top: 10px;
}

.read-body {
  padding: 8px 4px 20px;
  border-top: 1px solid #f1f5f9;
  margin-top: 12px;
}

.tip-line {
  margin-top: 8px;
}
</style>
