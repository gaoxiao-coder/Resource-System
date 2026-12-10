<template>
  <div class="tag-picker" v-loading="loading">
    <el-select
      v-model="selectedIds"
      multiple
      filterable
      collapse-tags
      collapse-tags-tooltip
      placeholder="选择标签"
      style="width: 100%"
      @change="persist"
    >
      <el-option
        v-for="tag in allTags"
        :key="tag.id"
        :label="tag.name"
        :value="tag.id"
      >
        <span class="opt">
          <i class="dot" :style="dotStyle(tag)" />
          {{ tag.name }}
        </span>
      </el-option>
    </el-select>
    <div class="create-row">
      <el-input
        v-model="newTagName"
        size="small"
        placeholder="输入新标签名后回车"
        @keyup.enter="createAndBind"
      />
      <el-button size="small" @click="createAndBind">新建</el-button>
    </div>
    <div v-if="selectedTags.length" class="chips">
      <el-tag
        v-for="tag in selectedTags"
        :key="tag.id"
        size="small"
        closable
        @close="removeTag(tag.id)"
      >
        {{ tag.name }}
      </el-tag>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { createTag, listTags, listTagsByTarget, replaceTags } from '@/api/tag'

const props = defineProps({
  targetType: { type: String, required: true },
  targetId: { type: [Number, String], required: true },
})

const loading = ref(false)
const allTags = ref([])
const selectedIds = ref([])
const newTagName = ref('')

const selectedTags = computed(() =>
  allTags.value.filter((t) => selectedIds.value.includes(t.id)),
)

function dotStyle(tag) {
  return { background: tag.color || '#94a3b8' }
}

async function loadAll() {
  const { data } = await listTags()
  allTags.value = data || []
}

async function loadSelected() {
  if (!props.targetId) return
  const { data } = await listTagsByTarget(props.targetType, props.targetId)
  selectedIds.value = (data || []).map((t) => t.id)
}

async function persist() {
  if (!props.targetId) return
  loading.value = true
  try {
    await replaceTags({
      targetType: props.targetType,
      targetId: Number(props.targetId),
      tagIds: selectedIds.value,
    })
  } catch (e) {
    ElMessage.error('标签保存失败')
    await loadSelected()
  } finally {
    loading.value = false
  }
}

async function createAndBind() {
  const name = newTagName.value.trim()
  if (!name) return
  const exists = allTags.value.find((t) => t.name === name)
  if (exists) {
    if (!selectedIds.value.includes(exists.id)) {
      selectedIds.value = [...selectedIds.value, exists.id]
      await persist()
    }
    newTagName.value = ''
    return
  }
  const { data } = await createTag({ name, color: '#2563eb' })
  allTags.value.push(data)
  selectedIds.value = [...selectedIds.value, data.id]
  newTagName.value = ''
  await persist()
  ElMessage.success('标签已创建并绑定')
}

async function removeTag(id) {
  selectedIds.value = selectedIds.value.filter((x) => x !== id)
  await persist()
}

watch(
  () => [props.targetType, props.targetId],
  async () => {
    await loadSelected()
  },
)

onMounted(async () => {
  await loadAll()
  await loadSelected()
})
</script>

<style scoped>
.create-row {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.chips {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-top: 8px;
}

.opt {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  display: inline-block;
}
</style>
