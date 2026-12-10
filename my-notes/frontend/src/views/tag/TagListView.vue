<template>
  <div>
    <div class="page-card">
      <div class="page-header">
        <h2>标签</h2>
        <el-button type="primary" @click="openDialog()">新建标签</el-button>
      </div>

      <div class="tag-cloud" v-loading="loading">
        <el-check-tag
          v-for="tag in list"
          :key="tag.id"
          :checked="activeTagId === tag.id"
          class="cloud-item"
          @change="() => selectTag(tag)"
        >
          <span class="color-dot" :style="dotStyle(tag)" />
          {{ tag.name }}
        </el-check-tag>
        <el-empty v-if="!list.length" description="暂无标签" :image-size="64" />
      </div>
    </div>

    <div class="page-card" style="margin-top: 16px">
      <div class="page-header">
        <h2>{{ activeTag ? `标签「${activeTag.name}」下的内容` : '选择标签查看关联内容' }}</h2>
        <div v-if="activeTag">
          <el-button size="small" @click="openDialog(activeTag)">编辑</el-button>
          <el-button size="small" type="danger" plain @click="onDelete(activeTag)">删除</el-button>
        </div>
      </div>

      <el-tabs v-model="tab">
        <el-tab-pane label="笔记" name="page">
          <el-table :data="pageTargets" size="small" @row-click="(row) => goTarget(row)">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="summary" label="摘要" show-overflow-tooltip />
          </el-table>
          <el-empty v-if="activeTag && !pageTargets.length" description="暂无关联笔记" :image-size="64" />
        </el-tab-pane>
        <el-tab-pane label="收藏" name="bookmark">
          <el-table :data="bookmarkTargets" size="small" @row-click="(row) => goTarget(row)">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="summary" label="摘要" show-overflow-tooltip />
          </el-table>
          <el-empty v-if="activeTag && !bookmarkTargets.length" description="暂无关联收藏" :image-size="64" />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑标签' : '新建标签'" width="420px">
      <el-form label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" maxlength="64" />
        </el-form-item>
        <el-form-item label="颜色">
          <el-color-picker v-model="form.color" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createTag, deleteTag, listTagTargets, listTags, updateTag } from '@/api/tag'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const list = ref([])
const targets = ref([])
const activeTagId = ref(null)
const tab = ref('page')
const form = reactive({ id: null, name: '', color: '#2563eb' })

const activeTag = computed(() => list.value.find((t) => t.id === activeTagId.value) || null)
const pageTargets = computed(() => targets.value.filter((t) => t.targetType === 'page'))
const bookmarkTargets = computed(() => targets.value.filter((t) => t.targetType === 'bookmark'))

function dotStyle(tag) {
  return { background: tag.color || '#94a3b8' }
}

async function load() {
  loading.value = true
  try {
    const { data } = await listTags()
    list.value = data || []
    if (activeTagId.value && !list.value.some((t) => t.id === activeTagId.value)) {
      activeTagId.value = null
      targets.value = []
    }
  } finally {
    loading.value = false
  }
}

async function selectTag(tag) {
  if (activeTagId.value === tag.id) {
    activeTagId.value = null
    targets.value = []
    return
  }
  activeTagId.value = tag.id
  const { data } = await listTagTargets(tag.id)
  targets.value = data || []
}

function openDialog(row) {
  form.id = row?.id || null
  form.name = row?.name || ''
  form.color = row?.color || '#2563eb'
  visible.value = true
}

async function onSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写标签名')
    return
  }
  saving.value = true
  try {
    const payload = { name: form.name.trim(), color: form.color }
    if (form.id) {
      await updateTag(form.id, payload)
    } else {
      await createTag(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除标签「${row.name}」？`, '提示', { type: 'warning' })
  await deleteTag(row.id)
  ElMessage.success('已删除')
  if (activeTagId.value === row.id) {
    activeTagId.value = null
    targets.value = []
  }
  await load()
}

function goTarget(row) {
  if (row.targetType === 'page') {
    router.push({ name: 'page-detail', params: { pageId: row.targetId } })
  } else if (row.targetType === 'bookmark') {
    router.push({ name: 'bookmark-detail', params: { bookmarkId: row.targetId } })
  }
}

onMounted(load)
</script>

<style scoped>
.tag-cloud {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  min-height: 48px;
}

.cloud-item {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.color-dot {
  display: inline-block;
  width: 10px;
  height: 10px;
  border-radius: 50%;
}
</style>
