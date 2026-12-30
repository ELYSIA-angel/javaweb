<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { deleteFile, fileDownloadUrl, listFiles, uploadFile } from '@/api/file'
import type { FileAssetItem } from '@/types/models'

const rows = ref<FileAssetItem[]>([])
const loading = ref(false)
const uploading = ref(false)
const fileInput = ref<HTMLInputElement | null>(null)

async function load() {
  loading.value = true
  try {
    rows.value = await listFiles()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function triggerUpload() {
  fileInput.value?.click()
}

async function onFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) {
    return
  }
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.warning('文件大小不能超过 20MB')
    return
  }
  uploading.value = true
  try {
    await uploadFile(file)
    ElMessage.success('上传成功')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    uploading.value = false
  }
}

function download(row: FileAssetItem) {
  window.open(fileDownloadUrl(row.id), '_blank')
}

async function remove(row: FileAssetItem) {
  try {
    await ElMessageBox.confirm(`确定删除文件「${row.originalName}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteFile(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

function formatSize(size: number): string {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(2)} MB`
}

function formatTime(value: string): string {
  return value ? new Date(value).toLocaleString() : '-'
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>文件中心</h2>
        <p class="page-desc">
          共 {{ rows.length }} 个文件，单个文件不超过 20MB，支持图片、文档、表格、压缩包、代码等格式；普通用户仅可管理自己的文件，管理员可管理全部文件
        </p>
      </div>
      <div class="header-actions">
        <el-button type="primary" :loading="uploading" @click="triggerUpload">上传文件</el-button>
        <input
          ref="fileInput"
          type="file"
          class="hidden-file"
          accept=".png,.jpg,.jpeg,.gif,.webp,.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.zip,.txt,.md,.csv,.json,.java,.py,.cpp,.c,.js,.sql"
          @change="onFileChange"
        />
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="originalName" label="文件名" min-width="240" show-overflow-tooltip />
      <el-table-column prop="contentType" label="类型" width="170" show-overflow-tooltip />
      <el-table-column label="大小" width="110">
        <template #default="{ row }">{{ formatSize(row.size) }}</template>
      </el-table-column>
      <el-table-column prop="uploaderName" label="上传人" width="110" />
      <el-table-column label="上传时间" width="180">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="download(row)">下载</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-empty v-if="!loading && rows.length === 0" description="还没有上传任何文件" />

    <div class="upload-tip">
      也可以把 Excel 题库文件放到题库管理的「导入 Excel」中批量导入题目。
    </div>
  </div>
</template>

<style scoped>
.header-actions {
  display: flex;
  gap: 8px;
}

.hidden-file {
  display: none;
}

.upload-tip {
  margin-top: 14px;
  font-size: 12px;
  color: #6b7280;
}
</style>
