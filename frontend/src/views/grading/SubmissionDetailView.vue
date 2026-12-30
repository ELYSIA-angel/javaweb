<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getSubmissionDetail, gradeSubmission } from '@/api/assessment'
import { createAppeal, listAppeals } from '@/api/appeal'
import { useAuthStore } from '@/stores/auth'
import type { AnswerDetail, Appeal, SubmissionDetail } from '@/types/models'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const submissionId = Number(route.params.id)

const objectiveTypes = ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_BLANK']

const loading = ref(false)
const detail = ref<SubmissionDetail | null>(null)
const gradeInputs = reactive<Record<number, { score: number; feedback: string }>>({})
const savingGrade = ref(false)
const appeals = ref<Appeal[]>([])
const appealDialogVisible = ref(false)
const appealReason = ref('')
const submittingAppeal = ref(false)

const isStudent = computed(() => auth.role === 'STUDENT')
const isTeacherRole = computed(() =>
  ['SUPER_ADMIN', 'EDU_ADMIN', 'TEACHER'].includes(auth.role)
)
const canGrade = computed(
  () =>
    !!detail.value &&
    isTeacherRole.value &&
    !['ARCHIVED', 'DRAFT'].includes(detail.value.assessmentStatus)
)
const myAppeals = computed(() => appeals.value.filter((item) => item.submissionId === submissionId))
const pendingAppeal = computed(() => myAppeals.value.some((item) => item.status === 'PENDING'))
const canAppeal = computed(
  () =>
    !!detail.value &&
    isStudent.value &&
    detail.value.studentId === auth.user?.id &&
    ['GRADED', 'ARCHIVED'].includes(detail.value.assessmentStatus)
)

const appealStatusLabel: Record<string, string> = {
  PENDING: '待处理',
  ACCEPTED: '已通过',
  REJECTED: '已驳回'
}

function initGradeInputs() {
  if (!detail.value) return
  for (const answer of detail.value.answers) {
    if (!objectiveTypes.includes(answer.type)) {
      gradeInputs[answer.questionId] = {
        score: answer.score ?? 0,
        feedback: answer.feedback ?? ''
      }
    }
  }
}

async function loadAppeals() {
  if (!canAppeal.value) return
  try {
    appeals.value = await listAppeals()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

async function load() {
  loading.value = true
  try {
    detail.value = await getSubmissionDetail(submissionId)
    initGradeInputs()
    await loadAppeals()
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

function choiceText(answer: AnswerDetail, keys: string | null) {
  if (!keys) return ''
  return keys
    .split(',')
    .map((key) => {
      const option = answer.options.find((item) => item.key === key.trim())
      return option ? `${option.key}. ${option.text}` : key
    })
    .join('；')
}

function studentAnswerText(answer: AnswerDetail) {
  if (!answer.answer || !answer.answer.trim()) return '未作答'
  if (answer.type === 'SINGLE_CHOICE' || answer.type === 'MULTIPLE_CHOICE') {
    return choiceText(answer, answer.answer)
  }
  if (answer.type === 'TRUE_FALSE') {
    return answer.answer === 'true' ? '正确' : '错误'
  }
  return answer.answer
}

function standardAnswerText(answer: AnswerDetail) {
  if (!answer.standardAnswer) return '无'
  if (answer.type === 'SINGLE_CHOICE' || answer.type === 'MULTIPLE_CHOICE') {
    return choiceText(answer, answer.standardAnswer)
  }
  if (answer.type === 'TRUE_FALSE') {
    return answer.standardAnswer === 'true' ? '正确' : '错误'
  }
  return answer.standardAnswer
}

async function saveGrade() {
  if (!detail.value) return
  const items = detail.value.answers
    .filter((answer) => !objectiveTypes.includes(answer.type))
    .map((answer) => ({
      questionId: answer.questionId,
      score: Number(gradeInputs[answer.questionId]?.score ?? 0),
      feedback: gradeInputs[answer.questionId]?.feedback || undefined
    }))
  if (items.length === 0) {
    ElMessage.info('本试卷没有需要人工批改的题目')
    return
  }
  savingGrade.value = true
  try {
    detail.value = await gradeSubmission(submissionId, items)
    initGradeInputs()
    ElMessage.success('批改已保存')
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    savingGrade.value = false
  }
}

function openAppeal() {
  appealReason.value = ''
  appealDialogVisible.value = true
}

async function submitAppeal() {
  if (!appealReason.value.trim()) {
    ElMessage.warning('请填写申诉理由')
    return
  }
  submittingAppeal.value = true
  try {
    await createAppeal(submissionId, appealReason.value.trim())
    ElMessage.success('申诉已提交，等待教师处理')
    appealDialogVisible.value = false
    await loadAppeals()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submittingAppeal.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="submission-detail" v-loading="loading">
    <div class="page-card" v-if="detail">
      <div class="page-header">
        <div>
          <h2>{{ detail.assessmentTitle }}</h2>
          <p class="page-desc">
            学生 {{ detail.studentName }}
            <span v-if="detail.studentNo">（{{ detail.studentNo }}）</span>
            <span v-if="detail.className"> · {{ detail.className }}</span>
            · 状态：{{ detail.statusLabel }}
          </p>
        </div>
        <div class="header-actions">
          <el-button @click="router.back()">返回</el-button>
          <el-button v-if="canGrade" type="primary" :loading="savingGrade" @click="saveGrade">
            保存批改
          </el-button>
        </div>
      </div>

      <div class="score-row">
        <div class="score-main">
          <span class="score-value">{{ detail.totalScore }}</span>
          <span class="score-max">/ {{ detail.totalScoreMax }} 分</span>
        </div>
        <div class="score-breakdown">
          <span>客观题 {{ detail.objectiveScore }} 分</span>
          <span>编程题 {{ detail.judgeScore }} 分</span>
          <span>主观题 {{ detail.subjectiveScore }} 分</span>
        </div>
        <div class="time-info">
          <span>开始：{{ formatTime(detail.startedAt) }}</span>
          <span>交卷：{{ formatTime(detail.submittedAt) }}</span>
        </div>
      </div>

      <div v-if="canAppeal" class="appeal-box">
        <div class="appeal-head">
          <strong>成绩复核</strong>
          <el-button type="warning" plain size="small" :disabled="pendingAppeal" @click="openAppeal">
            {{ pendingAppeal ? '申诉处理中' : '申请复核' }}
          </el-button>
        </div>
        <div v-for="appeal in myAppeals" :key="appeal.id" class="appeal-item">
          <div class="appeal-line">
            <el-tag
              size="small"
              :type="appeal.status === 'PENDING' ? 'warning' : appeal.status === 'ACCEPTED' ? 'success' : 'info'"
            >
              {{ appealStatusLabel[appeal.status] || appeal.status }}
            </el-tag>
            <span class="appeal-time">{{ formatTime(appeal.createdAt) }}</span>
          </div>
          <div class="appeal-reason">申诉理由：{{ appeal.reason }}</div>
          <div v-if="appeal.handleComment" class="appeal-reason">处理意见：{{ appeal.handleComment }}</div>
        </div>
      </div>
    </div>

    <div v-if="detail" class="answer-list">
      <div v-for="(answer, idx) in detail.answers" :key="answer.questionId" class="answer-card page-card">
        <div class="answer-head">
          <span class="answer-index">第 {{ idx + 1 }} 题</span>
          <el-tag size="small">{{ answer.typeLabel }}</el-tag>
          <el-tag v-if="answer.correct === true" type="success" size="small">正确</el-tag>
          <el-tag v-else-if="answer.correct === false" type="danger" size="small">错误</el-tag>
          <el-tag v-else-if="!answer.graded" type="warning" size="small">待批改</el-tag>
          <span class="answer-score">
            得分：{{ answer.score ?? '-' }} / {{ answer.maxScore }} 分
          </span>
        </div>

        <div class="answer-title">{{ answer.title }}</div>

        <div v-if="answer.options.length" class="option-list">
          <div
            v-for="opt in answer.options"
            :key="opt.key"
            class="option-line"
            :class="{ selected: (answer.standardAnswer || '').split(',').includes(opt.key) }"
          >
            {{ opt.key }}. {{ opt.text }}
          </div>
        </div>

        <div class="answer-block">
          <div class="block-label">学生作答</div>
          <div class="block-content" :class="{ code: answer.type === 'PROGRAMMING' }">
            {{ studentAnswerText(answer) }}
          </div>
        </div>

        <div v-if="answer.type !== 'PROGRAMMING'" class="answer-block">
          <div class="block-label">标准答案 / 参考</div>
          <div class="block-content">{{ standardAnswerText(answer) }}</div>
        </div>

        <div v-if="answer.feedback" class="feedback-line">
          评语 / 评测结果：{{ answer.feedback }}
        </div>

        <div v-if="canGrade && !objectiveTypes.includes(answer.type)" class="grade-area">
          <div class="grade-row">
            <span class="grade-label">给分</span>
            <el-input-number
              v-model="gradeInputs[answer.questionId].score"
              :min="0"
              :max="answer.maxScore"
              :step="0.5"
              size="small"
            />
            <span class="grade-max">/ {{ answer.maxScore }} 分</span>
          </div>
          <el-input
            v-model="gradeInputs[answer.questionId].feedback"
            size="small"
            placeholder="评语（可选）"
            style="margin-top: 8px"
          />
        </div>
      </div>
    </div>

    <el-dialog v-model="appealDialogVisible" title="申请成绩复核" width="min(480px, 92vw)">
      <el-input
        v-model="appealReason"
        type="textarea"
        :rows="4"
        placeholder="请说明你认为评分有误的题目和理由"
      />
      <template #footer>
        <el-button @click="appealDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submittingAppeal" @click="submitAppeal">提交申诉</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.submission-detail {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.score-row {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 24px;
  padding: 14px 16px;
  background: #f8fafc;
  border-radius: 8px;
}

.score-main {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.score-value {
  font-size: 30px;
  font-weight: 700;
  color: #1d4ed8;
}

.score-max {
  font-size: 14px;
  color: #64748b;
}

.score-breakdown {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
  font-size: 13px;
  color: #334155;
}

.time-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: 12px;
  color: #64748b;
  margin-left: auto;
}

.appeal-box {
  margin-top: 14px;
  padding: 12px 14px;
  border: 1px dashed #f59e0b;
  border-radius: 8px;
  background: #fffbeb;
}

.appeal-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.appeal-item {
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px dashed #fde68a;
  font-size: 13px;
  color: #78350f;
}

.appeal-line {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.appeal-time {
  color: #92400e;
  font-size: 12px;
}

.appeal-reason {
  line-height: 1.7;
  white-space: pre-wrap;
}

.answer-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.answer-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.answer-index {
  font-weight: 600;
  color: #1d4ed8;
}

.answer-score {
  margin-left: auto;
  font-size: 13px;
  color: #475569;
}

.answer-title {
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 10px;
}

.option-list {
  margin-bottom: 10px;
  font-size: 13px;
  color: #374151;
}

.option-line {
  line-height: 1.8;
}

.option-line.selected {
  color: #15803d;
  font-weight: 600;
}

.answer-block {
  margin-top: 8px;
}

.block-label {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 4px;
}

.block-content {
  padding: 10px 12px;
  background: #f8fafc;
  border-radius: 6px;
  font-size: 14px;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}

.block-content.code {
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 13px;
}

.feedback-line {
  margin-top: 8px;
  font-size: 13px;
  color: #475569;
}

.grade-area {
  margin-top: 12px;
  padding: 12px;
  border-radius: 8px;
  background: #f1f5f9;
}

.grade-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.grade-label {
  font-size: 13px;
  color: #334155;
}

.grade-max {
  font-size: 12px;
  color: #64748b;
}
</style>
