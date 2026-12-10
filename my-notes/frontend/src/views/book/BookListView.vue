<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <el-button link type="primary" @click="$router.push('/shelves')">← 返回分类</el-button>
        <h2>文集列表</h2>
      </div>
      <el-button type="primary" @click="openDialog()">新建文集</el-button>
    </div>

    <el-table v-loading="loading" :data="list" @row-click="goDetail">
      <el-table-column prop="name" label="名称" min-width="160" />
      <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
      <el-table-column label="在线地址" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">
          <el-link
            v-if="row.externalUrl"
            type="primary"
            :href="row.externalUrl"
            target="_blank"
            rel="noopener noreferrer"
            @click.stop
          >
            {{ row.externalUrl }}
          </el-link>
          <span v-else class="muted">未设置</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.externalUrl"
            link
            type="success"
            @click.stop="openExternal(row.externalUrl)"
          >
            在线
          </el-button>
          <el-button link type="primary" @click.stop="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click.stop="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑文集' : '新建文集'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" maxlength="512" />
        </el-form-item>
        <el-form-item label="在线地址">
          <el-input
            v-model="form.externalUrl"
            placeholder="https://... 官方文档或在线文档地址"
            maxlength="1024"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sortOrder" :min="0" />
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
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createBook, deleteBook, listBooks, updateBook } from '@/api/book'

const route = useRoute()
const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const list = ref([])
const form = reactive({
  id: null,
  name: '',
  description: '',
  externalUrl: '',
  sortOrder: 0,
})

const shelfId = () => Number(route.params.shelfId)

async function load() {
  loading.value = true
  try {
    const { data } = await listBooks(shelfId())
    list.value = data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row?.id || null
  form.name = row?.name || ''
  form.description = row?.description || ''
  form.externalUrl = row?.externalUrl || ''
  form.sortOrder = row?.sortOrder ?? 0
  visible.value = true
}

function openExternal(url) {
  window.open(url, '_blank', 'noopener,noreferrer')
}

async function onSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      shelfId: shelfId(),
      name: form.name.trim(),
      description: form.description,
      externalUrl: form.externalUrl.trim(),
      sortOrder: form.sortOrder,
    }
    if (form.id) {
      await updateBook(form.id, payload)
    } else {
      await createBook(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除文集「${row.name}」？`, '提示', { type: 'warning' })
  await deleteBook(row.id)
  ElMessage.success('已删除')
  await load()
}

function goDetail(row) {
  router.push({ name: 'book-detail', params: { bookId: row.id } })
}

watch(() => route.params.shelfId, load)
onMounted(load)
</script>
