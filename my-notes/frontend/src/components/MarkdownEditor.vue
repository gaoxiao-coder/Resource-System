<template>
  <div class="mn-md-editor">
    <div class="quick-bar">
      <span class="quick-label">常用插入：</span>
      <el-button size="small" @click="insertHeading(2)">二级标题</el-button>
      <el-button size="small" @click="insertHeading(3)">三级标题</el-button>
      <el-button size="small" @click="insertList(false)">无序列表</el-button>
      <el-button size="small" @click="insertList(true)">有序列表</el-button>
      <el-button size="small" type="primary" plain @click="insertTable">插入表格</el-button>
      <el-button size="small" @click="insertQuote">引用</el-button>
      <el-button size="small" @click="insertLink">链接</el-button>
      <el-button size="small" link type="primary" @click="helpVisible = true">怎么用？</el-button>
    </div>

    <MdEditor
      ref="editorRef"
      :model-value="modelValue"
      :style="{ height }"
      language="zh-CN"
      :preview="preview"
      preview-theme="github"
      code-theme="github"
      :toolbars="toolbars"
      @update:model-value="onUpdate"
      @onUploadImg="onUploadImg"
    />

    <el-drawer v-model="helpVisible" title="Markdown 怎么用（不用背语法）" size="420px">
      <div class="help">
        <p>两种方式都行：</p>
        <ol>
          <li><b>点上方「常用插入」</b>：一键插入标题、表格、列表模板，再改文字即可。</li>
          <li><b>点编辑器顶栏图标</b>：先选中文字再点加粗/标题，或直接点表格图标。</li>
        </ol>

        <h4>顶栏常见图标含义</h4>
        <ul>
          <li><b>B</b>：加粗</li>
          <li><b>I</b>：斜体</li>
          <li><b>H</b>：标题（一级/二级/三级）</li>
          <li><b>引号</b>：引用块</li>
          <li><b>• 列表 / 1. 列表</b>：无序 / 有序列表</li>
          <li><b>表格图标</b>：插入表格</li>
          <li><b>链接 / 图片</b>：插入链接或图片</li>
          <li><b>预览图标</b>：开关右侧实时预览</li>
        </ul>

        <h4>推荐写法（复制后改内容）</h4>
        <pre>{{ sampleMd }}</pre>
        <el-button type="primary" @click="appendSample">插入这段示例到正文末尾</el-button>

        <p class="tip">左边是原文，右边是效果。改完点页面上的「保存」，再进「阅读模式」看最终排版。</p>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { MdEditor } from 'md-editor-v3'
import 'md-editor-v3/lib/style.css'
import { ElMessage } from 'element-plus'
import { uploadAttachment } from '@/api/attachment'
import { toViewUrl } from '@/utils/fileUrl'

const props = defineProps({
  modelValue: {
    type: String,
    default: '',
  },
  height: {
    type: String,
    default: '520px',
  },
  preview: {
    type: Boolean,
    default: true,
  },
  bizType: {
    type: String,
    default: 'page',
  },
  bizId: {
    type: [Number, String],
    default: null,
  },
})

const emit = defineEmits(['update:modelValue'])
const editorRef = ref()
const helpVisible = ref(false)

const toolbars = [
  'bold',
  'underline',
  'italic',
  'strikeThrough',
  '-',
  'title',
  'quote',
  'unorderedList',
  'orderedList',
  'task',
  '-',
  'codeRow',
  'code',
  'link',
  'image',
  'table',
  '-',
  'revoke',
  'next',
  '=',
  'pageFullscreen',
  'fullscreen',
  'preview',
  'catalog',
]

const sampleMd = `# 学习笔记标题

## 学习目标
- 目标一
- 目标二

## 对照表

| 维度 | 内容 |
| --- | --- |
| 模块 | 说明 |
| 入口 | 菜单位置 |

> 备注：这里写补充说明

1. 第一步
2. 第二步
`

function onUpdate(value) {
  emit('update:modelValue', value)
}

function doInsert(builder) {
  const editor = editorRef.value
  if (editor && typeof editor.insert === 'function') {
    editor.insert(builder)
    return
  }
  // 兜底：追加到末尾
  const selected = ''
  const result = builder(selected)
  const base = props.modelValue || ''
  const next = `${base}${base && !base.endsWith('\n') ? '\n\n' : ''}${result.targetValue}`
  emit('update:modelValue', next)
}

function insertHeading(level) {
  const marks = '#'.repeat(level)
  doInsert((selected) => {
    const text = (selected || '标题文字').trim()
    return {
      targetValue: `\n${marks} ${text}\n\n`,
      select: true,
      deviationStart: level + 2,
      deviationEnd: 0,
    }
  })
}

function insertList(ordered) {
  doInsert((selected) => {
    const lines = (selected || '条目一\n条目二').split('\n').filter(Boolean)
    const body = lines
      .map((line, idx) => (ordered ? `${idx + 1}. ${line.replace(/^\d+\.\s*/, '')}` : `- ${line.replace(/^[-*]\s*/, '')}`))
      .join('\n')
    return {
      targetValue: `\n${body}\n\n`,
      select: false,
    }
  })
}

function insertTable() {
  doInsert(() => ({
    targetValue: `\n| 列1 | 列2 | 列3 |\n| --- | --- | --- |\n| 内容 | 内容 | 内容 |\n| 内容 | 内容 | 内容 |\n\n`,
    select: false,
  }))
  ElMessage.success('已插入表格模板，直接改单元格文字即可')
}

function insertQuote() {
  doInsert((selected) => {
    const text = selected || '这里写引用/备注'
    return {
      targetValue: `\n> ${text}\n\n`,
      select: true,
      deviationStart: 2,
      deviationEnd: 0,
    }
  })
}

function insertLink() {
  doInsert((selected) => {
    const text = selected || '链接文字'
    return {
      targetValue: `[${text}](https://)`,
      select: true,
      deviationStart: text.length + 3,
      deviationEnd: 1,
    }
  })
}

function appendSample() {
  const base = props.modelValue || ''
  const next = `${base}${base && !base.endsWith('\n') ? '\n\n' : ''}${sampleMd}`
  emit('update:modelValue', next)
  helpVisible.value = false
  ElMessage.success('示例已插入，可在右侧预览看效果')
}

async function onUploadImg(files, callback) {
  if (!props.bizId) {
    ElMessage.warning('请先保存笔记后再上传图片，或直接粘贴图片链接')
    callback([])
    return
  }
  try {
    const urls = []
    for (const file of files) {
      const { data } = await uploadAttachment(props.bizType, props.bizId, file)
      if (data?.storageKey) {
        urls.push(toViewUrl(data.storageKey))
      } else {
        urls.push(toViewUrl(`/api/v1/attachments/${data.id}/download`))
      }
    }
    callback(urls)
  } catch (e) {
    callback([])
  }
}
</script>

<style scoped>
.quick-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  padding: 8px 10px;
  background: #f8fafc;
  border: 1px solid #eef2f7;
  border-radius: 8px;
}

.quick-label {
  color: #64748b;
  font-size: 13px;
  margin-right: 2px;
}

.help h4 {
  margin: 16px 0 8px;
}

.help ul,
.help ol {
  padding-left: 1.2em;
  line-height: 1.7;
}

.help pre {
  background: #0f172a;
  color: #e2e8f0;
  padding: 12px;
  border-radius: 8px;
  overflow: auto;
  font-size: 12px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.help .tip {
  margin-top: 14px;
  color: #64748b;
  font-size: 13px;
}

.mn-md-editor :deep(.md-editor-preview table) {
  border-collapse: collapse;
  width: 100%;
  margin: 0.8em 0;
}

.mn-md-editor :deep(.md-editor-preview th),
.mn-md-editor :deep(.md-editor-preview td) {
  border: 1px solid #e5e7eb;
  padding: 8px 10px;
}

.mn-md-editor :deep(.md-editor-preview th) {
  background: #f3f4f6;
}

.mn-md-editor :deep(.md-editor-preview h1),
.mn-md-editor :deep(.md-editor-preview h2),
.mn-md-editor :deep(.md-editor-preview h3) {
  font-weight: 700;
  margin: 1.1em 0 0.5em;
}
</style>
