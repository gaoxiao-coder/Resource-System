<template>
  <div class="resource-detail-container" v-loading="loading">
    <div class="page-header">
      <el-page-header @back="router.back()">
        <template #content>
          <span class="title">资源详情</span>
        </template>
      </el-page-header>
      <div class="actions">
        <el-button v-if="canEdit" @click="router.push(`/resources/${id}/edit`)">
          <el-icon><Edit /></el-icon>
          编辑
        </el-button>
        <el-button v-if="canEdit" type="danger" @click="handleDelete">
          <el-icon><Delete /></el-icon>
          删除
        </el-button>
      </div>
    </div>
    
    <div class="content" v-if="resourceDetail">
      <el-card shadow="hover">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
            <el-tag :type="getStatusTagType(resourceDetail.status)">
              {{ getStatusLabel(resourceDetail.status) }}
            </el-tag>
          </div>
        </template>
        
          <el-descriptions :column="2" border>
            <el-descriptions-item label="资源名称">{{ resourceDetail.name }}</el-descriptions-item>
            <el-descriptions-item label="资源编码">{{ resourceDetail.code || '-' }}</el-descriptions-item>
            <el-descriptions-item label="资源类型">
              <el-tag :type="getTypeTagType(resourceDetail.resourceType)">
                {{ getTypeLabel(resourceDetail.resourceType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="可见性">
            {{ getVisibilityLabel(resourceDetail.visibility) }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatTime(resourceDetail.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatTime(resourceDetail.updateTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            {{ resourceDetail.description || '暂无描述' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
      
      <el-card shadow="hover" style="margin-top: 20px;" v-if="resourceDetail.tags && resourceDetail.tags.length">
        <template #header>
          <span>标签</span>
        </template>
        <div class="tags-container">
          <el-tag 
            v-for="tag in resourceDetail.tags" 
            :key="tag"
            :color="getTagColor(tag)"
            effect="dark"
            style="margin-right: 8px; margin-bottom: 8px;"
          >
            {{ tag }}
          </el-tag>
        </div>
      </el-card>
      
      <el-card shadow="hover" style="margin-top: 20px;" v-if="resourceDetail.metadata">
        <template #header>
          <span>元数据</span>
        </template>
        <pre class="metadata-content">{{ JSON.stringify(resourceDetail.metadata, null, 2) }}</pre>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { resource } from '@/api/resource'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const id = route.params.id
const loading = ref(false)
const resourceData = ref(null)

const canEdit = computed(() => {
  return authStore.hasAnyRole(['ADMIN', 'USER'])
})

const resourceDetail = computed(() => resourceData.value)

const getTypeLabel = (type) => {
  const labels = { DOCUMENT: '文档', DATABASE: '数据库', API: 'API', SERVER: '服务器' }
  return labels[type] || type
}

const getTypeTagType = (type) => {
  const types = { DOCUMENT: '', DATABASE: 'success', API: 'warning', SERVER: 'danger' }
  return types[type] || ''
}

const getStatusLabel = (status) => {
  const labels = { DRAFT: '草稿', ACTIVE: '活跃', DEPRECATED: '已废弃', ARCHIVED: '已归档' }
  return labels[status] || status
}

const getStatusTagType = (status) => {
  const types = { DRAFT: 'info', ACTIVE: 'success', DEPRECATED: 'warning', ARCHIVED: 'danger' }
  return types[status] || ''
}

const getVisibilityLabel = (visibility) => {
  const labels = { PRIVATE: '私有', TEAM: '团队', PUBLIC: '公开' }
  return labels[visibility] || visibility
}

const getTagColor = (tag) => {
  const colors = {
    重要: '#FF4D4F',
    内部: '#1890FF',
    公开: '#52C41A',
    测试: '#FAAD14',
    生产: '#722ED1'
  }
  return colors[tag] || '#909399'
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadResource = async () => {
  loading.value = true
  try {
    const res = await resource.getById(id)
    resourceData.value = res.data
  } catch (error) {
    console.error('Failed to load resource:', error)
    ElMessage.error('加载资源详情失败')
  } finally {
    loading.value = false
  }
}

const handleDelete = async () => {
  try {
    await ElMessageBox.confirm('此操作将永久删除该资源, 是否继续?', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await resource.delete(id)
    ElMessage.success('删除成功')
    router.push('/resources')
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete resource:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadResource()
})
</script>

<style lang="scss" scoped>
.resource-detail-container {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    
    .title {
      font-size: 18px;
      font-weight: 500;
    }
    
    .actions {
      display: flex;
      gap: 10px;
    }
  }
  
  .content {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }
    
    .tags-container {
      display: flex;
      flex-wrap: wrap;
    }
    
    .metadata-content {
      background: #f5f7fa;
      padding: 16px;
      border-radius: 4px;
      overflow-x: auto;
      font-size: 13px;
      line-height: 1.5;
    }
  }
}
</style>
