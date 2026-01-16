<template>
  <div class="search-container">
    <div class="page-header">
      <h2>资源搜索</h2>
    </div>
    
    <div class="search-box">
      <el-input
        v-model="keyword"
        placeholder="请输入搜索关键词"
        size="large"
        clearable
        @keyup.enter="handleSearch"
      >
        <template #append>
          <el-button @click="handleSearch">
            <el-icon><Search /></el-icon>
          </el-button>
        </template>
      </el-input>
    </div>
    
    <div class="filter-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-form-item label="资源类型">
            <el-select v-model="filter.resourceType" placeholder="全部" clearable style="width: 100%;">
              <el-option label="文档" value="DOCUMENT" />
              <el-option label="数据库" value="DATABASE" />
              <el-option label="API" value="API" />
              <el-option label="服务器" value="SERVER" />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="6">
          <el-form-item label="资源状态">
            <el-select v-model="filter.status" placeholder="全部" clearable style="width: 100%;">
              <el-option label="草稿" value="DRAFT" />
              <el-option label="活跃" value="ACTIVE" />
              <el-option label="已废弃" value="DEPRECATED" />
              <el-option label="已归档" value="ARCHIVED" />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="6">
          <el-form-item label="可见性">
            <el-select v-model="filter.visibility" placeholder="全部" clearable style="width: 100%;">
              <el-option label="私有" value="PRIVATE" />
              <el-option label="团队" value="TEAM" />
              <el-option label="公开" value="PUBLIC" />
            </el-select>
          </el-form-item>
        </el-col>
        
        <el-col :span="6">
          <el-form-item label="标签">
            <el-select v-model="filter.tags" multiple placeholder="请选择标签" style="width: 100%;">
              <el-option label="重要" value="重要" />
              <el-option label="内部" value="内部" />
              <el-option label="公开" value="公开" />
              <el-option label="测试" value="测试" />
              <el-option label="生产" value="生产" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
    </div>
    
    <div class="results-section" v-loading="loading">
      <div class="results-header" v-if="results.length">
        <span>找到 {{ pagination.total }} 条结果</span>
      </div>
      
      <div v-if="results.length" class="results-list">
        <el-card 
          v-for="item in results" 
          :key="item.id" 
          shadow="hover" 
          class="result-item"
          @click="viewResource(item.id)"
        >
          <div class="result-title">
            <el-link type="primary">{{ item.name }}</el-link>
            <el-tag :type="getTypeTagType(item.resourceType)" size="small">
              {{ getTypeLabel(item.resourceType) }}
            </el-tag>
          </div>
          <div class="result-meta">
            <span>编码: {{ item.code || '-' }}</span>
            <span>状态: {{ getStatusLabel(item.status) }}</span>
            <span>可见性: {{ getVisibilityLabel(item.visibility) }}</span>
          </div>
          <div class="result-desc" v-if="item.description">
            {{ item.description }}
          </div>
          <div class="result-tags" v-if="item.tags && item.tags.length">
            <el-tag 
              v-for="tag in item.tags" 
              :key="tag" 
              size="small"
              :color="getTagColor(tag)"
              effect="dark"
              style="margin-right: 8px;"
            >
              {{ tag }}
            </el-tag>
          </div>
          <div class="result-time">
            创建时间: {{ formatTime(item.createTime) }}
          </div>
        </el-card>
      </div>
      
      <el-empty v-else-if="!loading && (keyword || hasFilters)" description="未找到相关资源" />
      <el-empty v-else description="请输入关键词搜索资源" />
      
      <div class="pagination-container" v-if="results.length">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          layout="total, prev, pager, next"
          @current-change="handleSearch"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { search } from '@/api/search'

const router = useRouter()

const keyword = ref('')
const loading = ref(false)
const results = ref([])

const filter = reactive({
  resourceType: '',
  status: '',
  visibility: '',
  tags: []
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const hasFilters = computed(() => {
  return filter.resourceType || filter.status || filter.visibility || filter.tags.length
})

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

const getVisibilityLabel = (visibility) => {
  const labels = { PRIVATE: '私有', TEAM: '团队', PUBLIC: '公开' }
  return labels[visibility] || visibility
}

const getTagColor = (tag) => {
  const colors = { 重要: '#FF4D4F', 内部: '#1890FF', 公开: '#52C41A', 测试: '#FAAD14', 生产: '#722ED1' }
  return colors[tag] || '#909399'
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const viewResource = (id) => {
  router.push(`/resources/${id}`)
}

const handleSearch = async () => {
  if (!keyword.value && !hasFilters.value) return
  
  loading.value = true
  
  try {
    const params = {
      keyword: keyword.value,
      page: pagination.page,
      size: pagination.size,
      ...filter,
      tags: filter.tags.join(',')
    }
    
    const res = await search(params)
    results.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('Search failed:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style lang="scss" scoped>
.search-container {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      font-size: 18px;
      font-weight: 500;
      color: #303133;
      margin: 0;
    }
  }
  
  .search-box {
    margin-bottom: 20px;
  }
  
  .filter-section {
    background: #fff;
    padding: 20px;
    border-radius: 4px;
    margin-bottom: 20px;
  }
  
  .results-section {
    .results-header {
      margin-bottom: 16px;
      color: #909399;
      font-size: 14px;
    }
    
    .results-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }
    
    .result-item {
      cursor: pointer;
      transition: all 0.3s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }
      
      .result-title {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;
        font-size: 16px;
        font-weight: 500;
      }
      
      .result-meta {
        display: flex;
        gap: 20px;
        color: #909399;
        font-size: 13px;
        margin-bottom: 12px;
      }
      
      .result-desc {
        color: #606266;
        font-size: 14px;
        line-height: 1.6;
        margin-bottom: 12px;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
        overflow: hidden;
      }
      
      .result-tags {
        margin-bottom: 12px;
      }
      
      .result-time {
        color: #C0C4CC;
        font-size: 12px;
      }
    }
  }
  
  .pagination-container {
    display: flex;
    justify-content: center;
    margin-top: 20px;
  }
}
</style>
