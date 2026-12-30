<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  archiveAssessment,
  closeAssessment,
  deleteAssessment,
  listAssessments,
  publishAssessment,
  publishGrades
} from '@/api/assessment'
import { useAuthStore } from '@/stores/auth'
import type { Assessment } from '@/types/models'
import AssessmentFormDialog from './AssessmentFormDialog.vue'

const router = useRouter()
const auth = useAuthStore()

const loading = ref(false)
const rows = ref<Assessment[]>([])
const formVisible = ref(false)
const editingId = ref<number | null>(null)

const isStudent = computed(() => auth.role === 'STUDENT')
const isTeachingRole = computed(() =>
  ['SUPER_ADMIN', 'EDU_ADMIN', 'TEACHER'].includes(auth.role)
)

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
    rows.value = await listAssessments()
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

function openCreate() {
  editingId.value = null
  formVisible.value = true
}

function openEdit(row: Assessment) {
  editingId.value = row.id
  formVisible.value = true
}

async function confirmAction(message: string) {
  try {
    await ElMessageBox.confirm(message, '操作确认', { type: 'warning' })
    return true
  } catch {
    return false
  }
}

async function onPublish(row: Assessment) {
  if (!(await confirmAction(`发布后学生将收到通知，确定发布「${row.title}」吗？`))) return
  try {
    await publishAssessment(row.id)
    ElMessage.success('已发布')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function onClose(row: Assessment) {
  if (!(await confirmAction('结束后学生将无法继续作答，未交卷的作答会自动交卷。确定结束吗？'))) return
  try {
    await closeAssessment(row.id)
    ElMessage.success('已结束收卷')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function onPublishGrades(row: Assessment) {
  if (!(await confirmAction('发布成绩后学生可以查看分数并申请复核，确定发布吗？'))) return
  try {
    await publishGrades(row.id)
    ElMessage.success('成绩已发布')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function onArchive(row: Assessment) {
  if (!(await confirmAction('归档后不能再批改，确定归档吗？'))) return
  try {
    await archiveAssessment(row.id)
    ElMessage.success('已归档')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function onDelete(row: Assessment) {
  if (!(await confirmAction(`确定删除草稿「${row.title}」吗？`))) return
  try {
    await deleteAssessment(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

function goTake(row: Assessment) {
  router.push(`/assessments/${row.id}/take`)
}

function goResult(row: Assessment) {
  if (row.mySubmissionId) {
    router.push(`/submissions/${row.mySubmissionId}`)
  }
}

function studentButtonLabel(row: Assessment): string | null {
  if (row.status === 'PUBLISHED') return '未开始'
  if (row.status === 'RUNNING') {
    if (!row.mySubmissionId || row.mySubmissionStatus === 'IN_PROGRESS') return '进入作答'
    return '查看作答'
  }
  if (row.status === 'GRADED' || row.status === 'ARCHIVED') {
    return row.mySubmissionId ? '查看成绩' : null
  }
  if (row.status === 'CLOSED' || row.status === 'GRADING') {
    return row.mySubmissionId && row.mySubmissionStatus !== 'IN_PROGRESS' ? '查看作答' : null
  }
  return null
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>作业与考试</h2>
        <p class="page-desc">
          {{ isStudent ? '查看老师发布的作业与考试，按时作答' : '创建、发布、收卷、批改与发布成绩' }}
        </p>
      </div>
      <el-button v-if="isTeachingRole" type="primary" @click="openCreate">新建作业/考试</el-button>
    </div>

    <!-- 教师 / 管理员视图 -->
    <el-table v-if="isTeachingRole" :data="rows" v-loading="loading" stripe>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="typeLabel" label="类型" width="80" />
      <el-table-column label="教学班 / 课程" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">{{ row.teachingClassName }} / {{ row.courseName }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType[row.status] || 'info'" size="small">{{ row.statusLabel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="时间窗口" min-width="210">
        <template #default="{ row }">
          <div class="time-cell">
            <span>{{ formatTime(row.startTime) }}</span>
            <span>{{ formatTime(row.endTime) }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="题 / 提交" width="100">
        <template #default="{ row }">{{ row.questionCount }} / {{ row.submittedCount }}</template>
      </el-table-column>
      <el-table-column label="操作" width="290" fixed="right">
        <template #default="{ row }">
          <template v-if="row.status === 'DRAFT'">
            <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button link type="success" size="small" @click="onPublish(row)">发布</el-button>
            <el-button link type="danger" size="small" @click="onDelete(row)">删除</el-button>
          </template>
          <template v-else-if="row.status === 'PUBLISHED' || row.status === 'RUNNING'">
            <el-button link type="warning" size="small" @click="onClose(row)">结束收卷</el-button>
            <el-button link type="primary" size="small" @click="router.push(`/assessments/${row.id}`)">查看</el-button>
          </template>
          <template v-else-if="row.status === 'CLOSED' || row.status === 'GRADING'">
            <el-button link type="primary" size="small" @click="router.push(`/assessments/${row.id}/submissions`)">提交/批改</el-button>
            <el-button link type="success" size="small" @click="onPublishGrades(row)">发布成绩</el-button>
          </template>
          <template v-else-if="row.status === 'GRADED'">
            <el-button link type="primary" size="small" @click="router.push(`/assessments/${row.id}/submissions`)">提交/批改</el-button>
            <el-button link type="info" size="small" @click="onArchive(row)">归档</el-button>
          </template>
          <template v-else>
            <el-button link type="primary" size="small" @click="router.push(`/assessments/${row.id}/submissions`)">提交记录</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>

    <!-- 学生视图 -->
    <el-table v-else :data="rows" v-loading="loading" stripe>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="typeLabel" label="类型" width="80" />
      <el-table-column label="课程 / 教学班" min-width="190" show-overflow-tooltip>
        <template #default="{ row }">{{ row.courseName }} · {{ row.teachingClassName }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusTagType[row.status] || 'info'" size="small">{{ row.statusLabel }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="截止时间" min-width="170">
        <template #default="{ row }">{{ formatTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="我的提交" width="110">
        <template #default="{ row }">
          <span v-if="row.mySubmissionStatus === 'IN_PROGRESS'">作答中</span>
          <span v-else-if="row.mySubmissionStatus === 'SUBMITTED'">已交卷</span>
          <span v-else-if="row.mySubmissionStatus === 'GRADED'">已判分</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="成绩" width="110">
        <template #default="{ row }">
          <span v-if="row.gradedVisible && row.mySubmissionId">{{ row.myScore ?? 0 }} / {{ row.totalScore }}</span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="130" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="studentButtonLabel(row)"
            :type="row.status === 'RUNNING' && (!row.mySubmissionId || row.mySubmissionStatus === 'IN_PROGRESS') ? 'primary' : 'default'"
            size="small"
            :disabled="row.status === 'PUBLISHED'"
            @click="row.status === 'GRADED' || row.status === 'ARCHIVED' ? goResult(row) : goTake(row)"
          >
            {{ studentButtonLabel(row) }}
          </el-button>
          <span v-else class="muted">未参加</span>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && rows.length === 0" description="暂无作业或考试" />

    <AssessmentFormDialog v-model="formVisible" :editing-id="editingId" @saved="load" />
  </div>
</template>

<style scoped>
.time-cell {
  display: flex;
  flex-direction: column;
  font-size: 12px;
  line-height: 1.6;
  color: #475569;
}

.muted {
  color: #9ca3af;
  font-size: 13px;
}
</style>
