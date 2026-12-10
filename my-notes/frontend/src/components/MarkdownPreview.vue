<template>
  <div class="mn-md-preview" :class="{ 'is-empty': !modelValue }">
    <MdPreview
      v-if="modelValue"
      :editor-id="editorId"
      :model-value="modelValue"
      language="zh-CN"
      preview-theme="github"
      code-theme="github"
      :show-code-row-number="true"
    />
    <div v-else class="empty muted">（暂无正文）</div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  editorId: {
    type: String,
    default: '',
  },
})

const editorId = computed(() => props.editorId || `mn-preview-${Math.random().toString(36).slice(2, 9)}`)
</script>

<style scoped>
.mn-md-preview {
  line-height: 1.75;
  font-size: 15px;
  color: #1f2937;
}

.empty {
  padding: 24px 0;
}

/* 强化预览排版：标题 / 表格 / 列表 / 代码块 */
.mn-md-preview :deep(.md-editor-preview-wrapper) {
  padding: 0;
}

.mn-md-preview :deep(.md-editor-preview) {
  font-size: 15px;
  line-height: 1.75;
  color: #1f2937;
}

.mn-md-preview :deep(.md-editor-preview h1),
.mn-md-preview :deep(.md-editor-preview h2),
.mn-md-preview :deep(.md-editor-preview h3),
.mn-md-preview :deep(.md-editor-preview h4) {
  margin: 1.4em 0 0.6em;
  font-weight: 700;
  line-height: 1.35;
  color: #111827;
}

.mn-md-preview :deep(.md-editor-preview h1) {
  font-size: 1.75em;
  border-bottom: 1px solid #e5e7eb;
  padding-bottom: 0.3em;
}

.mn-md-preview :deep(.md-editor-preview h2) {
  font-size: 1.4em;
  border-bottom: 1px solid #f3f4f6;
  padding-bottom: 0.25em;
}

.mn-md-preview :deep(.md-editor-preview h3) {
  font-size: 1.2em;
}

.mn-md-preview :deep(.md-editor-preview p) {
  margin: 0.75em 0;
}

.mn-md-preview :deep(.md-editor-preview ul),
.mn-md-preview :deep(.md-editor-preview ol) {
  padding-left: 1.6em;
  margin: 0.75em 0;
}

.mn-md-preview :deep(.md-editor-preview li + li) {
  margin-top: 0.25em;
}

.mn-md-preview :deep(.md-editor-preview blockquote) {
  margin: 1em 0;
  padding: 0.4em 0.9em;
  border-left: 4px solid #93c5fd;
  background: #f8fafc;
  color: #475569;
}

.mn-md-preview :deep(.md-editor-preview table) {
  width: 100%;
  border-collapse: collapse;
  margin: 1em 0;
  display: block;
  overflow-x: auto;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
}

.mn-md-preview :deep(.md-editor-preview th),
.mn-md-preview :deep(.md-editor-preview td) {
  border: 1px solid #e5e7eb;
  padding: 10px 12px;
  text-align: left;
  vertical-align: top;
  min-width: 80px;
}

.mn-md-preview :deep(.md-editor-preview th) {
  background: #f3f4f6;
  font-weight: 600;
}

.mn-md-preview :deep(.md-editor-preview tr:nth-child(even) td) {
  background: #fafafa;
}

.mn-md-preview :deep(.md-editor-preview code) {
  font-family: Consolas, "Courier New", monospace;
  background: #f3f4f6;
  padding: 0.15em 0.4em;
  border-radius: 4px;
  font-size: 0.92em;
}

.mn-md-preview :deep(.md-editor-preview pre) {
  background: #0f172a !important;
  border-radius: 8px;
  padding: 14px 16px;
  overflow-x: auto;
}

.mn-md-preview :deep(.md-editor-preview pre code) {
  background: transparent;
  color: #e2e8f0;
  padding: 0;
}

.mn-md-preview :deep(.md-editor-preview a) {
  color: #2563eb;
  text-decoration: underline;
}

.mn-md-preview :deep(.md-editor-preview hr) {
  border: none;
  border-top: 1px solid #e5e7eb;
  margin: 1.5em 0;
}

.mn-md-preview :deep(.md-editor-preview img) {
  max-width: 100%;
  border-radius: 6px;
}
</style>
