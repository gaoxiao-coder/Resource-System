<template>
  <div class="resource-edit-container" v-loading="loading">
    <div class="page-header">
      <el-page-header @back="router.back()">
        <template #content>
          <span class="title">编辑资源</span>
        </template>
      </el-page-header>
    </div>
    
    <div class="content">
      <el-card shadow="hover" v-if="resource">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-position="top"
          @submit.prevent="handleSubmit"
        >
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="资源名称" prop="name">
                <el-input v-model="form.name" placeholder="请输入资源名称" />
              </el-form-item>
            </el-col>
            
            <el-col :span="12">
              <el-form-item label="资源编码" prop="code">
                <el-input v-model="form.code" placeholder="请输入资源编码（唯一）" disabled />
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="8">
              <el-form-item label="资源类型" prop="resourceType">
                <el-select v-model="form.resourceType" placeholder="请选择资源类型" style="width: 100%;">
                  <el-option label="文档" value="DOCUMENT" />
                  <el-option label="数据库" value="DATABASE" />
                  <el-option label="API" value="API" />
                  <el-option label="服务器" value="SERVER" />
                </el-select>
              </el-form-item>
            </el-col>
            
            <el-col :span="8">
              <el-form-item label="可见性" prop="visibility">
                <el-select v-model="form.visibility" placeholder="请选择可见性" style="width: 100%;">
                  <el-option label="私有" value="PRIVATE" />
                  <el-option label="团队" value="TEAM" />
                  <el-option label="公开" value="PUBLIC" />
                </el-select>
              </el-form-item>
            </el-col>
            
            <el-col :span="8">
              <el-form-item label="状态" prop="status">
                <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%;">
                  <el-option label="草稿" value="DRAFT" />
                  <el-option label="活跃" value="ACTIVE" />
                  <el-option label="已废弃" value="DEPRECATED" />
                  <el-option label="已归档" value="ARCHIVED" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
          
          <el-form-item label="描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请输入资源描述"
            />
          </el-form-item>
          
          <el-form-item label="标签">
            <el-select
              v-model="form.tags"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="请选择或创建标签"
              style="width: 100%;"
            >
              <el-option label="重要" value="重要" />
              <el-option label="内部" value="内部" />
              <el-option label="公开" value="公开" />
              <el-option label="测试" value="测试" />
              <el-option label="生产" value="生产" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="元数据">
            <el-input
              v-model="metadataJson"
              type="textarea"
              :rows="6"
              placeholder="请输入JSON格式的元数据"
            />
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" native-type="submit" :loading="submitting">
              {{ submitting ? '保存中...' : '保 存' }}
            </el-button>
            <el-button @click="router.back()">取 消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { resource } from '@/api/resource'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()
const id = route.params.id

const canEdit = authStore.hasAnyRole(['ADMIN', 'USER'])

if (!canEdit) {
  ElMessage.error('您没有操作权限')
  router.back()
}

const formRef = ref(null)
const loading = ref(false)
const submitting = ref(false)
const resourceData = ref(null)
const metadataJson = ref('')

const form = reactive({
  name: '',
  code: '',
  resourceType: '',
  visibility: 'PRIVATE',
  status: 'DRAFT',
  description: '',
  tags: [],
  metadata: null
})

const rules = {
  name: [
    { required: true, message: '请输入资源名称', trigger: 'blur' },
    { min: 2, max: 200, message: '资源名称长度为2-200个字符', trigger: 'blur' }
  ],
  resourceType: [
    { required: true, message: '请选择资源类型', trigger: 'change' }
  ]
}

watch(metadataJson, (val) => {
  if (val) {
    try {
      form.metadata = JSON.parse(val)
    } catch (e) {
      // Invalid JSON, ignore
    }
  } else {
    form.metadata = null
  }
})

const loadResource = async () => {
  loading.value = true
  try {
    const res = await resource.getById(id)
    resourceData.value = res.data
    
    Object.assign(form, {
      name: res.data.name,
      code: res.data.code,
      resourceType: res.data.resourceType,
      visibility: res.data.visibility,
      status: res.data.status,
      description: res.data.description,
      tags: res.data.tags || [],
      metadata: res.data.metadata
    })
    
    metadataJson.value = res.data.metadata 
      ? JSON.stringify(res.data.metadata, null, 2) 
      : ''
  } catch (error) {
    console.error('Failed to load resource:', error)
    ElMessage.error('加载资源详情失败')
  } finally {
    loading.value = false
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitting.value = true
    
    try {
      await resource.update(id, form)
      ElMessage.success('保存成功')
      router.push(`/resources/${id}`)
    } catch (error) {
      console.error('Failed to update resource:', error)
    } finally {
      submitting.value = false
    }
  })
}

onMounted(() => {
  loadResource()
})
</script>

<style lang="scss" scoped>
.resource-edit-container {
  .page-header {
    margin-bottom: 20px;
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    
    .title {
      font-size: 18px;
      font-weight: 500;
    }
  }
  
  .content {
    :deep(.el-card) {
      border: none;
    }
  }
}
</style>
