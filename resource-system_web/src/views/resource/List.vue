<template>
  <div class="resource-list-container">
    <div class="page-header">
      <h2>资源管理</h2>
      <el-button v-if="canEdit" type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        创建资源
      </el-button>
    </div>
    
    <div class="filter-container">
      <el-form :inline="true" :model="filter" class="filter-form">
        <el-form-item label="资源类型">
          <el-select v-model="filter.resourceType" placeholder="全部" clearable style="width: 140px;">
            <el-option label="文档" value="DOCUMENT" />
            <el-option label="数据库" value="DATABASE" />
            <el-option label="API" value="API" />
            <el-option label="服务器" value="SERVER" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="资源状态">
          <el-select v-model="filter.status" placeholder="全部" clearable style="width: 140px;">
            <el-option label="草稿" value="DRAFT" />
            <el-option label="活跃" value="ACTIVE" />
            <el-option label="已废弃" value="DEPRECATED" />
            <el-option label="已归档" value="ARCHIVED" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="可见性">
          <el-select v-model="filter.visibility" placeholder="全部" clearable style="width: 140px;">
            <el-option label="私有" value="PRIVATE" />
            <el-option label="团队" value="TEAM" />
            <el-option label="公开" value="PUBLIC" />
          </el-select>
        </el-form-item>
        
        <el-form-item>
          <el-input v-model="filter.keyword" placeholder="搜索资源名称/编码" clearable style="width: 200px;">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="handleReset">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <el-table
      :data="resources"
      v-loading="loading"
      stripe
      style="width: 100%"
    >
      <el-table-column prop="name" label="资源名称" min-width="200">
        <template #default="{ row }">
          <el-link type="primary" @click="viewResource(row.id)">{{ row.name }}</el-link>
        </template>
      </el-table-column>
      
      <el-table-column prop="code" label="资源编码" width="150" />
      
      <el-table-column prop="resourceType" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getTypeTagType(row.resourceType)">
            {{ getTypeLabel(row.resourceType) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="getStatusTagType(row.status)">
            {{ getStatusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="visibility" label="可见性" width="100">
        <template #default="{ row }">
          {{ getVisibilityLabel(row.visibility) }}
        </template>
      </el-table-column>
      
      <el-table-column prop="createTime" label="创建时间" width="160">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
        </template>
      </el-table-column>
      
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="viewResource(row.id)">查看</el-button>
          <el-button v-if="canEdit" type="primary" link @click="editResource(row.id)">编辑</el-button>
          <el-button 
            v-if="canEdit && row.status !== 'ACTIVE'"
            type="success" 
            link 
            @click="updateStatus(row.id, 'ACTIVE')"
          >
            发布
          </el-button>
          <el-button v-if="canEdit" type="danger" link @click="deleteResource(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadResources"
        @current-change="loadResources"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { resource } from '@/api/resource'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const loading = ref(false)
const resources = ref([])

const canEdit = computed(() => {
  return authStore.hasAnyRole(['ADMIN', 'USER'])
})

const filter = reactive({
  resourceType: '',
  status: '',
  visibility: '',
  keyword: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getTypeLabel = (type) => {
  const labels = {
    DOCUMENT: '文档',
    DATABASE: '数据库',
    API: 'API',
    SERVER: '服务器'
  }
  return labels[type] || type
}

const getTypeTagType = (type) => {
  const types = {
    DOCUMENT: '',
    DATABASE: 'success',
    API: 'warning',
    SERVER: 'danger'
  }
  return types[type] || ''
}

const getStatusLabel = (status) => {
  const labels = {
    DRAFT: '草稿',
    ACTIVE: '活跃',
    DEPRECATED: '已废弃',
    ARCHIVED: '已归档'
  }
  return labels[status] || status
}

const getStatusTagType = (status) => {
  const types = {
    DRAFT: 'info',
    ACTIVE: 'success',
    DEPRECATED: 'warning',
    ARCHIVED: 'danger'
  }
  return types[status] || ''
}

const getVisibilityLabel = (visibility) => {
  const labels = {
    PRIVATE: '私有',
    TEAM: '团队',
    PUBLIC: '公开'
  }
  return labels[visibility] || visibility
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadResources = async () => {
  loading.value = true
  
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...filter
    }
    
    const res = await resource.getList(params)
    resources.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('Failed to load resources:', error)
    ElMessage.error('加载资源列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadResources()
}

const handleReset = () => {
  filter.resourceType = ''
  filter.status = ''
  filter.visibility = ''
  filter.keyword = ''
  handleSearch()
}

const handleCreate = () => {
  router.push('/resources/create')
}

const viewResource = (id) => {
  router.push(`/resources/${id}`)
}

const editResource = (id) => {
  router.push(`/resources/${id}/edit`)
}

const updateStatus = async (id, status) => {
  try {
    await ElMessageBox.confirm(`确认要将资源状态更新为"${getStatusLabel(status)}"吗？`, '确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await resource.updateStatus(id, status)
    ElMessage.success('状态更新成功')
    loadResources()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to update status:', error)
      ElMessage.error('状态更新失败')
    }
  }
}

const deleteResource = async (id) => {
  try {
    await ElMessageBox.confirm('此操作将永久删除该资源, 是否继续?', '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await resource.delete(id)
    ElMessage.success('删除成功')
    loadResources()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('Failed to delete resource:', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadResources()
})
</script>

<style lang="scss" scoped>
.resource-list-container {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 {
      font-size: 18px;
      font-weight: 500;
      color: #303133;
      margin: 0;
    }
  }
  
  .filter-container {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    margin-bottom: 20px;
    
    .filter-form {
      display: flex;
      flex-wrap: wrap;
      gap: 10px;
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: flex-end;
    margin-top: 20px;
  }
}
</style>
