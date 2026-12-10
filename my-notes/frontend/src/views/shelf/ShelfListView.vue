<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <el-button link type="primary" @click="$router.push('/library')">← 返回知识库树</el-button>
        <h2>分类管理</h2>
      </div>
      <el-button type="primary" @click="openDialog()">新建分类</el-button>
    </div>

    <el-table v-loading="loading" :data="list" @row-click="goBooks">
      <el-table-column prop="name" label="名称" min-width="160" />
      <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="updatedAt" label="更新时间" width="180" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click.stop="openDialog(row)">编辑</el-button>
          <el-button link type="danger" @click.stop="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '编辑分类' : '新建分类'" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" maxlength="128" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" maxlength="512" />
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
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createShelf, deleteShelf, listShelves, updateShelf } from '@/api/shelf'

const router = useRouter()
const loading = ref(false)
const saving = ref(false)
const visible = ref(false)
const list = ref([])
const form = reactive({
  id: null,
  name: '',
  description: '',
  sortOrder: 0,
})

async function load() {
  loading.value = true
  try {
    const { data } = await listShelves()
    list.value = data || []
  } finally {
    loading.value = false
  }
}

function openDialog(row) {
  form.id = row?.id || null
  form.name = row?.name || ''
  form.description = row?.description || ''
  form.sortOrder = row?.sortOrder ?? 0
  visible.value = true
}

async function onSave() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      description: form.description,
      sortOrder: form.sortOrder,
    }
    if (form.id) {
      await updateShelf(form.id, payload)
    } else {
      await createShelf(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await ElMessageBox.confirm(`确认删除分类「${row.name}」？`, '提示', { type: 'warning' })
  await deleteShelf(row.id)
  ElMessage.success('已删除')
  await load()
}

function goBooks(row) {
  router.push({ name: 'books', params: { shelfId: row.id } })
}

onMounted(load)
</script>
