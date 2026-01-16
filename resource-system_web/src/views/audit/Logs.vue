<template>
  <div class="audit-logs-container">
    <div class="page-header">
      <h2>审计日志</h2>
    </div>
    
    <div class="filter-container">
      <el-form :inline="true" :model="filter" class="filter-form">
        <el-form-item label="操作类型">
          <el-select v-model="filter.operation" placeholder="全部" clearable style="width: 140px;">
            <el-option label="创建" value="CREATE" />
            <el-option label="更新" value="UPDATE" />
            <el-option label="删除" value="DELETE" />
            <el-option label="查询" value="QUERY" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="资源类型">
          <el-select v-model="filter.resourceType" placeholder="全部" clearable style="width: 140px;">
            <el-option label="文档" value="DOCUMENT" />
            <el-option label="数据库" value="DATABASE" />
            <el-option label="API" value="API" />
            <el-option label="服务器" value="SERVER" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="filter.timeRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 260px;"
          />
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
      :data="logs"
      v-loading="loading"
      stripe
      style="width: 100%"
    >
      <el-table-column prop="id" label="ID" width="80" />
      
      <el-table-column prop="userId" label="用户ID" width="100" />
      
      <el-table-column prop="operation" label="操作类型" width="100">
        <template #default="{ row }">
          <el-tag :type="getOperationTagType(row.operation)" size="small">
            {{ getOperationLabel(row.operation) }}
          </el-tag>
        </template>
      </el-table-column>
      
      <el-table-column prop="resourceType" label="资源类型" width="100">
        <template #default="{ row }">
          {{ getResourceTypeLabel(row.resourceType) }}
        </template>
      </el-table-column>
      
      <el-table-column prop="resourceId" label="资源ID" width="100" />
      
      <el-table-column prop="detail" label="操作详情" min-width="200" show-overflow-tooltip />
      
      <el-table-column prop="ip" label="IP地址" width="140" />
      
      <el-table-column prop="createTime" label="操作时间" width="160">
        <template #default="{ row }">
          {{ formatTime(row.createTime) }}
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
        @size-change="loadLogs"
        @current-change="loadLogs"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { audit } from '@/api/audit'

const loading = ref(false)
const logs = ref([])

const filter = reactive({
  operation: '',
  resourceType: '',
  timeRange: []
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const getOperationLabel = (operation) => {
  const labels = { CREATE: '创建', UPDATE: '更新', DELETE: '删除', QUERY: '查询' }
  return labels[operation] || operation
}

const getOperationTagType = (operation) => {
  const types = { CREATE: 'success', UPDATE: 'warning', DELETE: 'danger', QUERY: 'info' }
  return types[operation] || ''
}

const getResourceTypeLabel = (type) => {
  const labels = { DOCUMENT: '文档', DATABASE: '数据库', API: 'API', SERVER: '服务器' }
  return labels[type] || type
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const loadLogs = async () => {
  loading.value = true
  
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      operation: filter.operation || undefined,
      resourceType: filter.resourceType || undefined,
      startTime: filter.timeRange?.[0] || undefined,
      endTime: filter.timeRange?.[1] || undefined
    }
    
    const res = await audit.getLogs(params)
    logs.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('Failed to load audit logs:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  loadLogs()
}

const handleReset = () => {
  filter.operation = ''
  filter.resourceType = ''
  filter.timeRange = []
  handleSearch()
}

onMounted(() => {
  loadLogs()
})
</script>

<style lang="scss" scoped>
.audit-logs-container {
  .page-header {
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
