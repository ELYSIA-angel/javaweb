<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { listSubmissions } from '@/api/assessment'
import type { SubmissionRow } from '@/types/models'

const route = useRoute()
const router = useRouter()
const assessmentId = Number(route.params.id)
const loading = ref(false)
const rows = ref<SubmissionRow[]>([])

async function load() {
  loading.value = true
  try {
    rows.value = await listSubmissions(assessmentId)
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function formatTime(value: string | null) {
  if (!value) return '-'
  const d = new Date(value)
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>提交记录</h2>
        <p class="page-desc">共 {{ rows.length }} 份作答，点开可查看答卷并批改主观题</p>
      </div>
      <el-button @click="router.push(`/assessments/${assessmentId}`)">返回试卷</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="studentName" label="学生" width="110" />
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="className" label="班级" width="120" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 'GRADED' ? 'success' : 'warning'" size="small">
            {{ row.statusLabel }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatTime(row.submittedAt) }}</template>
      </el-table-column>
      <el-table-column prop="totalScore" label="总分" width="90" />
      <el-table-column label="申诉" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.hasPendingAppeal" type="warning" size="small">待处理</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/submissions/${row.id}`)">
            {{ row.status === 'GRADED' ? '查看' : '批改' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && rows.length === 0" description="暂无学生提交" />
  </div>
</template>
