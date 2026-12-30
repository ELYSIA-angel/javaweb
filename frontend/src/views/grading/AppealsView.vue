<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { handleAppeal, listAppeals, type AppealAdjustment } from '@/api/appeal'
import { getSubmissionDetail } from '@/api/assessment'
import { useAuthStore } from '@/stores/auth'
import type { AnswerDetail, Appeal, SubmissionDetail } from '@/types/models'

const auth = useAuthStore()
const loading = ref(false)
const rows = ref<Appeal[]>([])
const isStudent = computed(() => auth.role === 'STUDENT')

const statusLabel: Record<string, string> = {
  PENDING: '待处理',
  ACCEPTED: '已通过',
  REJECTED: '已驳回'
}
const statusTag: Record<string, 'warning' | 'success' | 'info'> = {
  PENDING: 'warning',
  ACCEPTED: 'success',
  REJECTED: 'info'
}

async function load() {
  loading.value = true
  try {
    rows.value = await listAppeals()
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

// ---- 处理申诉 ----
const objectiveTypes = ['SINGLE_CHOICE', 'MULTIPLE_CHOICE', 'TRUE_FALSE', 'FILL_BLANK']
const dialogVisible = ref(false)
const handling = ref<Appeal | null>(null)
const accept = ref(true)
const comment = ref('')
const detailLoading = ref(false)
const submission = ref<SubmissionDetail | null>(null)
const adjustScores = reactive<Record<number, number>>({})
const submitting = ref(false)

const adjustableAnswers = computed<AnswerDetail[]>(() => {
  if (!submission.value) return []
  return submission.value.answers.filter((answer) => !objectiveTypes.includes(answer.type))
})

async function openHandle(row: Appeal) {
  handling.value = row
  accept.value = true
  comment.value = ''
  submission.value = null
  dialogVisible.value = true
  detailLoading.value = true
  try {
    const detail = await getSubmissionDetail(row.submissionId)
    submission.value = detail
    for (const answer of detail.answers) {
      if (!objectiveTypes.includes(answer.type)) {
        adjustScores[answer.questionId] = answer.score ?? 0
      }
    }
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    detailLoading.value = false
  }
}

async function submitHandle() {
  if (!handling.value) return
  const adjustments: AppealAdjustment[] = []
  if (accept.value && submission.value) {
    for (const answer of submission.value.answers) {
      if (objectiveTypes.includes(answer.type)) continue
      const newScore = Number(adjustScores[answer.questionId] ?? 0)
      const oldScore = answer.score ?? 0
      if (Math.abs(newScore - oldScore) > 1e-6) {
        adjustments.push({
          questionId: answer.questionId,
          score: newScore,
          feedback: '申诉复核调整'
        })
      }
    }
  }
  submitting.value = true
  try {
    await handleAppeal(handling.value.id, {
      accept: accept.value,
      comment: comment.value.trim() || undefined,
      adjustments: adjustments.length ? adjustments : undefined
    })
    ElMessage.success('申诉已处理')
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>成绩申诉</h2>
        <p class="page-desc">
          {{ isStudent ? '查看自己提交的复核申请及处理结果' : '处理学生提交的成绩复核申请，可直接调整主观题分数' }}
        </p>
      </div>
    </div>

    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="assessmentTitle" label="作业/考试" min-width="180" show-overflow-tooltip />
      <el-table-column v-if="!isStudent" prop="studentName" label="学生" width="100" />
      <el-table-column prop="reason" label="申诉理由" min-width="220" show-overflow-tooltip />
      <el-table-column label="成绩" width="110">
        <template #default="{ row }">{{ row.totalScore }} / {{ row.assessmentTotalScore }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="statusTag[row.status] || 'info'" size="small">
            {{ statusLabel[row.status] || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="handleComment" label="处理意见" min-width="160" show-overflow-tooltip />
      <el-table-column label="提交时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column v-if="!isStudent" label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="row.status === 'PENDING'" link type="primary" @click="openHandle(row)">
            处理
          </el-button>
          <span v-else class="muted">已处理</span>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && rows.length === 0" description="暂无申诉记录" />

    <el-dialog v-model="dialogVisible" title="处理成绩申诉" width="min(600px, 92vw)">
      <template v-if="handling">
        <p class="dialog-reason">申诉理由：{{ handling.reason }}</p>
        <el-form label-width="80px">
          <el-form-item label="处理结果">
            <el-radio-group v-model="accept">
              <el-radio :label="true">接受申诉</el-radio>
              <el-radio :label="false">驳回申诉</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="处理意见">
            <el-input v-model="comment" type="textarea" :rows="2" placeholder="将通知给学生" />
          </el-form-item>
        </el-form>

        <template v-if="accept">
          <div class="adjust-title">可调整分数的主观题（未改动则不调整）</div>
          <div v-loading="detailLoading">
            <div v-for="answer in adjustableAnswers" :key="answer.questionId" class="adjust-row">
              <div class="adjust-title-line">
                <span class="adjust-q">{{ answer.title }}</span>
                <span class="adjust-old">当前 {{ answer.score ?? 0 }} / {{ answer.maxScore }} 分</span>
              </div>
              <el-input-number
                v-model="adjustScores[answer.questionId]"
                :min="0"
                :max="answer.maxScore"
                :step="0.5"
                size="small"
              />
            </div>
            <el-empty v-if="!detailLoading && adjustableAnswers.length === 0" description="没有可调整的主观题" :image-size="60" />
          </div>
        </template>
      </template>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitHandle">提交处理</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.dialog-reason {
  margin: 0 0 14px;
  padding: 10px 12px;
  background: #f8fafc;
  border-radius: 6px;
  font-size: 13px;
  line-height: 1.7;
  color: #334155;
  white-space: pre-wrap;
}

.adjust-title {
  font-size: 13px;
  font-weight: 600;
  margin: 8px 0 10px;
}

.adjust-row {
  padding: 10px 0;
  border-top: 1px solid #f1f5f9;
}

.adjust-title-line {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  font-size: 13px;
  margin-bottom: 6px;
}

.adjust-q {
  color: #334155;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.adjust-old {
  color: #64748b;
  flex-shrink: 0;
}

.muted {
  color: #9ca3af;
  font-size: 13px;
}
</style>
