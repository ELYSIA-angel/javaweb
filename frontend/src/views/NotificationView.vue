<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import {
  listNotifications,
  markAllNotificationsRead,
  markNotificationRead
} from '@/api/notification'
import type { NotificationItem } from '@/types/models'

const loading = ref(false)
const rows = ref<NotificationItem[]>([])
const unread = ref(0)

const typeLabels: Record<string, string> = {
  ASSESSMENT_PUBLISHED: '新任务',
  GRADE_PUBLISHED: '成绩发布',
  APPEAL_RESULT: '申诉结果',
  SYSTEM: '系统'
}

async function load() {
  loading.value = true
  try {
    rows.value = await listNotifications()
    unread.value = rows.value.filter((item) => !item.read).length
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function formatTime(value: string) {
  const d = new Date(value)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

async function onRead(item: NotificationItem) {
  if (item.read) return
  try {
    await markNotificationRead(item.id)
    item.read = true
    unread.value = rows.value.filter((row) => !row.read).length
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function onReadAll() {
  if (unread.value === 0) return
  try {
    await markAllNotificationsRead()
    rows.value.forEach((row) => (row.read = true))
    unread.value = 0
    ElMessage.success('已全部标为已读')
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>通知中心</h2>
        <p class="page-desc">未读 {{ unread }} 条，共 {{ rows.length }} 条通知</p>
      </div>
      <el-button :disabled="unread === 0" @click="onReadAll">全部标为已读</el-button>
    </div>

    <div v-loading="loading" class="notice-list">
      <div
        v-for="item in rows"
        :key="item.id"
        class="notice-item"
        :class="{ unread: !item.read }"
        @click="onRead(item)"
      >
        <div class="notice-top">
          <el-tag size="small" :type="item.read ? 'info' : 'primary'">
            {{ typeLabels[item.type] || item.type }}
          </el-tag>
          <span class="notice-title">{{ item.title }}</span>
          <span class="notice-time">{{ formatTime(item.createdAt) }}</span>
        </div>
        <div v-if="item.content" class="notice-content">{{ item.content }}</div>
      </div>
      <el-empty v-if="!loading && rows.length === 0" description="暂无通知" />
    </div>
  </div>
</template>

<style scoped>
.notice-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  min-height: 120px;
}

.notice-item {
  padding: 14px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.15s ease;
}

.notice-item.unread {
  background: #eff6ff;
  border-color: #bfdbfe;
}

.notice-top {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.notice-title {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
}

.notice-item.unread .notice-title {
  color: #1d4ed8;
}

.notice-time {
  margin-left: auto;
  font-size: 12px;
  color: #6b7280;
}

.notice-content {
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: #475569;
  white-space: pre-wrap;
}
</style>
