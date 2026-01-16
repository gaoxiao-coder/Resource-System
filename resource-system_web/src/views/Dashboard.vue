<template>
  <div class="dashboard-container">
    <div class="page-header">
      <h2>控制台</h2>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409EFF;">
            <el-icon :size="28"><Files /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalResources }}</div>
            <div class="stat-label">资源总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67C23A;">
            <el-icon :size="28"><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.activeResources }}</div>
            <div class="stat-label">活跃资源</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #E6A23C;">
            <el-icon :size="28"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.totalUsers }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #F56C6C;">
            <el-icon :size="28"><List /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stats.todayOperations }}</div>
            <div class="stat-label">今日操作</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>资源类型分布</span>
          </template>
          <div class="chart-placeholder">
            <el-table :data="resourceTypeStats" stripe style="width: 100%">
              <el-table-column prop="type" label="资源类型" width="120" />
              <el-table-column prop="count" label="数量" />
              <el-table-column prop="percentage" label="占比">
                <template #default="{ row }">
                  {{ row.percentage }}%
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>最新资源</span>
          </template>
          <el-table :data="latestResources" stripe style="width: 100%">
            <el-table-column prop="name" label="资源名称" />
            <el-table-column prop="resourceType" label="类型" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="160">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="80">
              <template #default="{ row }">
                <el-button type="primary" link @click="viewResource(row.id)">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { resource } from '@/api/resource'

const router = useRouter()

const stats = ref({
  totalResources: 0,
  activeResources: 0,
  totalUsers: 0,
  todayOperations: 0
})

const resourceTypeStats = ref([])
const latestResources = ref([])

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const viewResource = (id) => {
  router.push(`/resources/${id}`)
}

const loadDashboardData = async () => {
  try {
    const res = await resource.getList({ page: 1, size: 1000 })
    const resources = res.data.records || []
    
    stats.value.totalResources = res.data.total || 0
    stats.value.activeResources = resources.filter(r => r.status === 'ACTIVE').length
    
    const typeCount = {}
    resources.forEach(r => {
      typeCount[r.resourceType] = (typeCount[r.resourceType] || 0) + 1
    })
    
    resourceTypeStats.value = Object.entries(typeCount).map(([type, count]) => ({
      type,
      count,
      percentage: ((count / resources.length) * 100).toFixed(1)
    }))
    
    latestResources.value = resources
      .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
      .slice(0, 5)
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
  }
}

onMounted(() => {
  loadDashboardData()
})
</script>

<style lang="scss" scoped>
.dashboard-container {
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      font-size: 18px;
      font-weight: 500;
      color: #303133;
      margin: 0;
    }
  }
}

.stat-card {
  .stat-icon {
    width: 56px;
    height: 56px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    float: left;
    margin-right: 16px;
  }
  
  .stat-content {
    overflow: hidden;
    padding-top: 8px;
  }
  
  .stat-value {
    font-size: 28px;
    font-weight: 600;
    color: #303133;
    line-height: 1.2;
  }
  
  .stat-label {
    font-size: 14px;
    color: #909399;
    margin-top: 4px;
  }
}

.chart-placeholder {
  min-height: 200px;
}
</style>
