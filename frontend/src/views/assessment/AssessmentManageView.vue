<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  archiveAssessment,
  closeAssessment,
  getAssessmentDetail,
  publishAssessment,
  publishGrades
} from '@/api/assessment'
import type { AssessmentDetail } from '@/types/models'

const route = useRoute()
const router = useRouter()
const id = Number(route.params.id)
const loading = ref(false)
const detail = ref<AssessmentDetail | null>(null)

const statusTagType: Record<string, 'info' | 'success' | 'warning' | 'danger' | 'primary'> = {
  DRAFT: 'info',
  PUBLISHED: 'warning',
  RUNNING: 'success',
  CLOSED: 'primary',
  GRADING: 'warning',
  GRADED: 'success',
  ARCHIVED: 'info'
}

async function load() {
  loading.value = true
  try {
    detail.value = await getAssessmentDetail(id)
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

async function run(action: () => Promise<unknown>, message: string) {
  try {
    await ElMessageBox.confirm(message, '操作确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await action()
    ElMessage.success('操作成功')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <div class="page-card" v-if="detail">
      <div class="page-header">
        <div>
          <h2>{{ detail.assessment.title }}</h2>
          <p class="page-desc">
            {{ detail.assessment.typeLabel }} · {{ detail.assessment.teachingClassName }} ·
            {{ detail.assessment.courseName }} · 任课教师 {{ detail.assessment.teacherName }}
          </p>
        </div>
        <div class="actions">
          <el-button @click="router.push('/assessments')">返回列表</el-button>
          <el-button
            v-if="['DRAFT', 'PUBLISHED', 'RUNNING', 'CLOSED', 'GRADING', 'GRADED', 'ARCHIVED'].includes(detail.assessment.status)"
            type="primary"
            plain
            @click="router.push(`/assessments/${id}/submissions`)"
          >
            提交记录（{{ detail.assessment.submittedCount }}）
          </el-button>
          <el-button
            v-if="detail.assessment.status === 'DRAFT'"
            type="success"
            @click="run(() => publishAssessment(id), '发布后学生将收到通知，确定发布吗？')"
          >
            发布
          </el-button>
          <el-button
            v-if="['PUBLISHED', 'RUNNING'].includes(detail.assessment.status)"
            type="warning"
            @click="run(() => closeAssessment(id), '结束后学生无法继续作答，确定结束收卷吗？')"
          >
            结束收卷
          </el-button>
          <el-button
            v-if="['CLOSED', 'GRADING'].includes(detail.assessment.status)"
            type="success"
            @click="run(() => publishGrades(id), '发布后学生可查看分数并申请复核，确定发布成绩吗？')"
          >
            发布成绩
          </el-button>
          <el-button
            v-if="detail.assessment.status === 'GRADED'"
            type="info"
            @click="run(() => archiveAssessment(id), '归档后不能再批改，确定归档吗？')"
          >
            归档
          </el-button>
        </div>
      </div>

      <el-descriptions :column="3" border size="small">
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType[detail.assessment.status] || 'info'">
            {{ detail.assessment.statusLabel }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="总分">{{ detail.assessment.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="时长">{{ detail.assessment.durationMinutes }} 分钟</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatTime(detail.assessment.startTime) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatTime(detail.assessment.endTime) }}</el-descriptions-item>
        <el-descriptions-item label="题目数">{{ detail.assessment.questionCount }}</el-descriptions-item>
        <el-descriptions-item label="说明" :span="3">{{ detail.assessment.description || '无' }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card section" v-if="detail">
      <div class="page-header">
        <h2>试卷题目</h2>
        <p class="page-desc">共 {{ detail.questions.length }} 题</p>
      </div>
      <el-table :data="detail.questions" stripe>
        <el-table-column type="index" label="#" width="60" />
        <el-table-column prop="title" label="题干" min-width="260" show-overflow-tooltip />
        <el-table-column prop="typeLabel" label="题型" width="100" />
        <el-table-column prop="score" label="分值" width="80" />
        <el-table-column prop="knowledgePoint" label="知识点" width="140" />
        <el-table-column prop="standardAnswer" label="标准答案 / 参考" min-width="180" show-overflow-tooltip />
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.section {
  margin-top: 16px;
}
</style>
