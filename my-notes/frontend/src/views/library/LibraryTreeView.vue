<template>
  <div class="library-layout" v-loading="loading">
    <aside class="tree-pane page-card">
      <div class="page-header">
        <h2>知识库</h2>
        <div>
          <el-button size="small" type="primary" @click="$router.push('/gallery')">资料馆</el-button>
          <el-button size="small" @click="loadTree">刷新</el-button>
          <el-button size="small" @click="$router.push('/shelves')">管理分类</el-button>
        </div>
      </div>
      <el-input
        v-model="filterText"
        placeholder="过滤树节点"
        clearable
        size="small"
        style="margin-bottom: 10px"
      />
      <el-tree
        ref="treeRef"
        :data="treeData"
        node-key="key"
        :props="treeProps"
        highlight-current
        default-expand-all
        :filter-node-method="filterNode"
        @node-click="onNodeClick"
      >
        <template #default="{ data }">
          <span class="tree-node">
            <el-icon v-if="data.type === 'shelf'"><Folder /></el-icon>
            <el-icon v-else-if="data.type === 'book'"><Notebook /></el-icon>
            <el-icon v-else-if="data.type === 'chapter'"><CollectionTag /></el-icon>
            <el-icon v-else><Document /></el-icon>
            <span>{{ data.name }}</span>
          </span>
        </template>
      </el-tree>
      <el-empty v-if="!treeData.length" description="暂无内容，先去管理分类创建" :image-size="72" />
    </aside>

    <section class="content-pane page-card">
      <div class="page-header">
        <div>
          <h2>{{ panelTitle }}</h2>
          <p class="muted">{{ panelHint }}</p>
        </div>
        <div v-if="current?.type === 'book'">
          <el-button type="primary" @click="goBook(current.id)">打开文集</el-button>
        </div>
        <div v-else-if="current?.type === 'shelf'">
          <el-button type="primary" @click="goShelfBooks(current.id)">查看文集</el-button>
        </div>
      </div>

      <template v-if="current?.type === 'page'">
        <el-skeleton v-if="pageLoading" rows="6" animated />
        <div v-else-if="pageDetail">
          <el-descriptions :column="2" border size="small">
            <el-descriptions-item label="标题">{{ pageDetail.title }}</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ pageDetail.updatedAt }}</el-descriptions-item>
            <el-descriptions-item label="摘要" :span="2">{{ pageDetail.summary || '-' }}</el-descriptions-item>
          </el-descriptions>
          <div class="preview-wrap">
            <MarkdownPreview
              :model-value="pageDetail.contentMd || ''"
              :editor-id="`tree-page-${pageDetail.id}`"
            />
          </div>
          <div style="margin-top: 12px">
            <el-button type="primary" @click="goPage(pageDetail.id)">打开笔记</el-button>
          </div>
        </div>
      </template>

      <template v-else-if="current?.type === 'book' || current?.type === 'chapter'">
        <el-table :data="childPages" size="small" @row-click="(row) => goPage(row.id)">
          <el-table-column prop="name" label="笔记" />
          <el-table-column label="操作" width="100">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="goPage(row.id)">打开</el-button>
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-if="!childPages.length" description="该节点下暂无笔记" :image-size="64" />
      </template>

      <template v-else-if="current?.type === 'shelf'">
        <el-table :data="current.children || []" size="small" @row-click="onNodeClick">
          <el-table-column prop="name" label="文集" />
          <el-table-column label="操作" width="120">
            <template #default="{ row }">
              <el-button link type="primary" @click.stop="goBook(row.id)">打开</el-button>
            </template>
          </el-table-column>
        </el-table>
      </template>

      <el-empty v-else description="请选择左侧树节点" :image-size="80" />
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import MarkdownPreview from '@/components/MarkdownPreview.vue'
import { getLibraryTree } from '@/api/library'
import { getPage } from '@/api/page'

const router = useRouter()
const loading = ref(false)
const filterText = ref('')
const treeRef = ref()
const treeData = ref([])
const current = ref(null)
const pageDetail = ref(null)
const pageLoading = ref(false)

const treeProps = { children: 'children', label: 'name' }

const panelTitle = computed(() => current.value?.name || '知识浏览')
const panelHint = computed(() => {
  const type = current.value?.type
  if (type === 'shelf') return '分类下的文集'
  if (type === 'book') return '文集目录与直属笔记'
  if (type === 'chapter') return '章节下的笔记'
  if (type === 'page') return '笔记预览'
  return '点击左侧树快速定位'
})

const childPages = computed(() => {
  if (!current.value) return []
  if (current.value.type === 'chapter') {
    return (current.value.children || []).filter((n) => n.type === 'page')
  }
  if (current.value.type === 'book') {
    const pages = []
    for (const child of current.value.children || []) {
      if (child.type === 'page') pages.push(child)
      if (child.type === 'chapter') {
        pages.push(...(child.children || []).filter((n) => n.type === 'page'))
      }
    }
    return pages
  }
  return []
})

function mapTree(nodes) {
  return (nodes || []).map((n) => ({
    ...n,
    key: `${n.type}-${n.id}`,
    children: mapTree(n.children),
  }))
}

async function loadTree() {
  loading.value = true
  try {
    const { data } = await getLibraryTree()
    treeData.value = mapTree(data || [])
  } finally {
    loading.value = false
  }
}

function filterNode(value, data) {
  if (!value) return true
  return String(data.name || '').toLowerCase().includes(String(value).toLowerCase())
}

async function onNodeClick(data) {
  current.value = data
  pageDetail.value = null
  if (data.type === 'page') {
    pageLoading.value = true
    try {
      const { data: page } = await getPage(data.id)
      pageDetail.value = page
    } finally {
      pageLoading.value = false
    }
  }
}

function goPage(id) {
  router.push({ name: 'page-detail', params: { pageId: id } })
}

function goBook(id) {
  router.push({ name: 'book-detail', params: { bookId: id } })
}

function goShelfBooks(id) {
  router.push({ name: 'books', params: { shelfId: id } })
}

watch(filterText, (val) => {
  treeRef.value?.filter(val)
})

onMounted(loadTree)
</script>

<style scoped>
.library-layout {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 16px;
  min-height: calc(100vh - 120px);
}

.tree-pane,
.content-pane {
  min-height: 560px;
}

.tree-node {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.preview-wrap {
  margin-top: 12px;
  padding: 12px 14px;
  background: #f8fafc;
  border-radius: 8px;
  max-height: 520px;
  overflow: auto;
}

@media (max-width: 960px) {
  .library-layout {
    grid-template-columns: 1fr;
  }
}
</style>
