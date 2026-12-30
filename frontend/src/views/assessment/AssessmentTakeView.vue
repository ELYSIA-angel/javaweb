<script setup lang="ts">
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { autosaveAnswer, getPaper, submitSubmission } from '@/api/assessment'
import type { Paper } from '@/types/models'

const route = useRoute()
const router = useRouter()
const assessmentId = Number(route.params.id)

const loading = ref(false)
const paper = ref<Paper | null>(null)
const errorMsg = ref('')
const answers = reactive<Record<number, string>>({})
const multiAnswers = reactive<Record<number, string[]>>({})
const version = ref(0)
const currentIndex = ref(0)
const saveState = ref<'idle' | 'saving' | 'saved' | 'error'>('idle')
const remainingSeconds = ref(0)
const submitting = ref(false)

const currentQuestion = computed(() => paper.value?.questions[currentIndex.value] ?? null)

const saveText = computed(() => {
  if (saveState.value === 'saving') return '保存中…'
  if (saveState.value === 'saved') return '已自动保存'
  if (saveState.value === 'error') return '保存失败，请重试'
  return '答案自动保存'
})

const formattedRemaining = computed(() => {
  const total = remainingSeconds.value
  const h = Math.floor(total / 3600)
  const m = Math.floor((total % 3600) / 60)
  const s = total % 60
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${pad(h)}:${pad(m)}:${pad(s)}`
})

let timer: number | undefined
let serverOffset = 0
let deadline = 0
let saveTimer: number | undefined
let flushingPromise: Promise<void> | null = null
const dirty = new Set<number>()

async function load() {
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await getPaper(assessmentId)
    paper.value = data
    version.value = data.version
    currentIndex.value = 0
    for (const q of data.questions) {
      answers[q.questionId] = q.savedAnswer ?? ''
      if (q.type === 'MULTIPLE_CHOICE') {
        multiAnswers[q.questionId] = q.savedAnswer ? q.savedAnswer.split(',').filter(Boolean) : []
      }
    }
    startTimer()
  } catch (error) {
    errorMsg.value = error instanceof Error ? error.message : '加载试卷失败'
  } finally {
    loading.value = false
  }
}

function startTimer() {
  stopTimer()
  if (!paper.value) return
  serverOffset = new Date(paper.value.serverTime).getTime() - Date.now()
  deadline = new Date(paper.value.endTime).getTime()
  tick()
  timer = window.setInterval(tick, 1000)
}

function tick() {
  remainingSeconds.value = Math.max(0, Math.floor((deadline - (Date.now() + serverOffset)) / 1000))
  if (
    remainingSeconds.value <= 0 &&
    paper.value &&
    !paper.value.readOnly &&
    !submitting.value
  ) {
    void doSubmit(true)
  }
}

function stopTimer() {
  if (timer) {
    window.clearInterval(timer)
    timer = undefined
  }
}

function onAnswerChange(questionId: number) {
  scheduleSave(questionId)
}

function onMultiChange(questionId: number) {
  answers[questionId] = [...(multiAnswers[questionId] ?? [])].sort().join(',')
  scheduleSave(questionId)
}

function scheduleSave(questionId: number) {
  if (!paper.value || paper.value.readOnly) return
  dirty.add(questionId)
  if (saveTimer) window.clearTimeout(saveTimer)
  saveTimer = window.setTimeout(() => {
    saveTimer = undefined
    void flushSave()
  }, 500)
}

function flushSave(): Promise<void> {
  if (!paper.value || paper.value.readOnly) return Promise.resolve()
  if (saveTimer) {
    window.clearTimeout(saveTimer)
    saveTimer = undefined
  }
  if (flushingPromise) {
    return flushingPromise.then(() => (dirty.size > 0 ? flushSave() : undefined))
  }
  const current = paper.value
  flushingPromise = (async () => {
    while (dirty.size > 0) {
      const questionId = dirty.values().next().value as number
      dirty.delete(questionId)
      saveState.value = 'saving'
      try {
        const res = await autosaveAnswer(current.submissionId, {
          questionId,
          answer: answers[questionId] ?? '',
          expectedVersion: version.value
        })
        version.value = res.version
        saveState.value = 'saved'
      } catch {
        saveState.value = 'error'
        return
      }
    }
  })().finally(() => {
    flushingPromise = null
  })
  return flushingPromise
}

async function onSubmitClick() {
  await doSubmit(false)
}

async function doSubmit(auto: boolean) {
  if (!paper.value || submitting.value || paper.value.readOnly) return
  if (!auto) {
    const unanswered = paper.value.questions.filter(
      (q) => !(answers[q.questionId] ?? '').trim()
    ).length
    const message =
      unanswered > 0
        ? `还有 ${unanswered} 题未作答，确定交卷吗？交卷后不能修改答案。`
        : '确定交卷吗？交卷后不能修改答案。'
    try {
      await ElMessageBox.confirm(message, '交卷确认', {
        type: 'warning',
        confirmButtonText: '确定交卷',
        cancelButtonText: '继续作答'
      })
    } catch {
      return
    }
  }
  submitting.value = true
  try {
    await flushSave()
    if (saveState.value === 'error') {
      ElMessage.error('部分答案保存失败，请检查网络后重试')
      return
    }
    const requestId =
      typeof crypto !== 'undefined' && 'randomUUID' in crypto
        ? crypto.randomUUID()
        : `req-${Date.now()}-${Math.random().toString(16).slice(2)}`
    const res = await submitSubmission(paper.value.submissionId, requestId)
    stopTimer()
    ElMessage.success(
      res.pendingCount > 0
        ? `交卷成功，客观题已自动判分，还有 ${res.pendingCount} 道题待批改`
        : '交卷成功'
    )
    router.replace('/assessments')
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    submitting.value = false
  }
}

onMounted(load)
onUnmounted(stopTimer)
</script>

<template>
  <div class="take-page" v-loading="loading">
    <template v-if="paper">
      <el-alert
        v-if="paper.readOnly"
        type="info"
        :closable="false"
        show-icon
        title="当前为只读状态（已交卷或考试已结束），不能再修改答案"
        class="readonly-tip"
      />

      <div class="take-header page-card">
        <div>
          <h2>{{ paper.title }}</h2>
          <p>
            {{ paper.typeLabel }} · 总分 {{ paper.totalScore }} 分 · 共 {{ paper.questions.length }} 题
            <span v-if="paper.description"> · {{ paper.description }}</span>
          </p>
        </div>
        <div class="take-status">
          <template v-if="!paper.readOnly">
            <div class="countdown" :class="{ danger: remainingSeconds <= 300 }">
              剩余 {{ formattedRemaining }}
            </div>
            <el-tag :type="saveState === 'error' ? 'danger' : 'info'" size="small">{{ saveText }}</el-tag>
          </template>
          <el-tag v-else type="info">只读回顾</el-tag>
        </div>
      </div>

      <div class="take-body">
        <aside class="nav page-card">
          <div class="nav-title">题目导航</div>
          <div class="nav-grid">
            <button
              v-for="(q, idx) in paper.questions"
              :key="q.questionId"
              type="button"
              class="nav-cell"
              :class="{ active: idx === currentIndex, answered: !!(answers[q.questionId] ?? '').trim() }"
              @click="currentIndex = idx"
            >
              {{ idx + 1 }}
            </button>
          </div>
          <div class="nav-legend">
            <span class="legend-dot answered"></span>已答
            <span class="legend-dot"></span>未答
          </div>
          <el-button
            v-if="!paper.readOnly"
            type="primary"
            :loading="submitting"
            class="submit-btn"
            @click="onSubmitClick"
          >
            交卷
          </el-button>
          <el-button v-else class="submit-btn" @click="router.push('/assessments')">返回列表</el-button>
        </aside>

        <section v-if="currentQuestion" class="question-card page-card">
          <div class="q-head">
            <span class="q-index">第 {{ currentIndex + 1 }} 题</span>
            <el-tag size="small">{{ currentQuestion.typeLabel }}</el-tag>
            <span class="q-score">{{ currentQuestion.score }} 分</span>
          </div>
          <div class="q-title">{{ currentQuestion.title }}</div>

          <div class="q-answer">
            <template v-if="currentQuestion.type === 'SINGLE_CHOICE'">
              <el-radio-group
                v-model="answers[currentQuestion.questionId]"
                :disabled="paper.readOnly"
                @change="onAnswerChange(currentQuestion.questionId)"
              >
                <el-radio
                  v-for="opt in currentQuestion.options"
                  :key="opt.key"
                  :label="opt.key"
                  class="opt-item"
                >
                  {{ opt.key }}. {{ opt.text }}
                </el-radio>
              </el-radio-group>
            </template>

            <template v-else-if="currentQuestion.type === 'MULTIPLE_CHOICE'">
              <el-checkbox-group
                v-model="multiAnswers[currentQuestion.questionId]"
                :disabled="paper.readOnly"
                @change="onMultiChange(currentQuestion.questionId)"
              >
                <el-checkbox
                  v-for="opt in currentQuestion.options"
                  :key="opt.key"
                  :label="opt.key"
                  class="opt-item"
                >
                  {{ opt.key }}. {{ opt.text }}
                </el-checkbox>
              </el-checkbox-group>
            </template>

            <template v-else-if="currentQuestion.type === 'TRUE_FALSE'">
              <el-radio-group
                v-model="answers[currentQuestion.questionId]"
                :disabled="paper.readOnly"
                @change="onAnswerChange(currentQuestion.questionId)"
              >
                <el-radio label="true" class="opt-item">正确</el-radio>
                <el-radio label="false" class="opt-item">错误</el-radio>
              </el-radio-group>
            </template>

            <template v-else-if="currentQuestion.type === 'FILL_BLANK'">
              <el-input
                v-model="answers[currentQuestion.questionId]"
                :disabled="paper.readOnly"
                placeholder="请输入答案"
                @input="onAnswerChange(currentQuestion.questionId)"
              />
            </template>

            <template v-else-if="currentQuestion.type === 'SHORT_ANSWER'">
              <el-input
                v-model="answers[currentQuestion.questionId]"
                type="textarea"
                :rows="6"
                :disabled="paper.readOnly"
                placeholder="请输入你的答案"
                @input="onAnswerChange(currentQuestion.questionId)"
              />
            </template>

            <template v-else-if="currentQuestion.type === 'PROGRAMMING'">
              <el-alert
                type="info"
                :closable="false"
                title="演示评测（Mock）：代码含 WRONG 判为答案错误，含 SYNTAX_ERROR 判为编译错误，含 TIMEOUT 判为超时，其余判为通过；交卷后由后台异步评测。"
                class="code-tip"
              />
              <el-input
                v-model="answers[currentQuestion.questionId]"
                type="textarea"
                :rows="12"
                :disabled="paper.readOnly"
                class="code-input"
                placeholder="在此编写代码"
                @input="onAnswerChange(currentQuestion.questionId)"
              />
            </template>
          </div>

          <div class="q-footer">
            <el-button :disabled="currentIndex === 0" @click="currentIndex--">上一题</el-button>
            <el-button :disabled="currentIndex >= paper.questions.length - 1" @click="currentIndex++">
              下一题
            </el-button>
          </div>
        </section>
      </div>
    </template>

    <div v-else-if="!loading" class="page-card">
      <el-result icon="warning" title="无法进入作答" :sub-title="errorMsg || '请返回列表重试'">
        <template #extra>
          <el-button type="primary" @click="router.push('/assessments')">返回列表</el-button>
        </template>
      </el-result>
    </div>
  </div>
</template>

<style scoped>
.take-page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.readonly-tip {
  margin-bottom: 0;
}

.take-header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.take-header h2 {
  margin: 0 0 6px;
  font-size: 19px;
}

.take-header p {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}

.take-status {
  display: flex;
  align-items: center;
  gap: 10px;
}

.countdown {
  font-size: 18px;
  font-weight: 700;
  color: #1d4ed8;
  font-variant-numeric: tabular-nums;
}

.countdown.danger {
  color: #dc2626;
}

.take-body {
  display: flex;
  gap: 14px;
  align-items: flex-start;
}

.nav {
  width: 190px;
  flex-shrink: 0;
  position: sticky;
  top: 0;
}

.nav-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 10px;
}

.nav-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.nav-cell {
  height: 34px;
  border-radius: 6px;
  border: 1px solid #d1d5db;
  background: #ffffff;
  color: #374151;
  cursor: pointer;
  font-size: 13px;
}

.nav-cell.answered {
  background: #dbeafe;
  border-color: #93c5fd;
  color: #1d4ed8;
}

.nav-cell.active {
  border-color: #2563eb;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.18);
}

.nav-legend {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 12px;
  font-size: 12px;
  color: #6b7280;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  border: 1px solid #d1d5db;
  display: inline-block;
  margin-left: 6px;
}

.legend-dot.answered {
  background: #dbeafe;
  border-color: #93c5fd;
}

.submit-btn {
  width: 100%;
  margin-top: 16px;
}

.question-card {
  flex: 1;
  min-width: 0;
}

.q-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
}

.q-index {
  font-weight: 600;
  color: #1d4ed8;
}

.q-score {
  margin-left: auto;
  font-size: 13px;
  color: #6b7280;
}

.q-title {
  font-size: 15px;
  line-height: 1.8;
  white-space: pre-wrap;
  margin-bottom: 16px;
}

.q-answer {
  min-height: 120px;
}

.opt-item {
  display: flex;
  align-items: flex-start;
  margin: 0 0 10px;
  height: auto;
  white-space: normal;
  line-height: 1.7;
}

.code-tip {
  margin-bottom: 10px;
}

.code-input :deep(textarea) {
  font-family: 'Consolas', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
}

.q-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 14px;
  border-top: 1px solid #f1f5f9;
}

@media (max-width: 900px) {
  .take-body {
    flex-direction: column;
  }

  .nav {
    width: 100%;
    position: static;
  }

  .nav-grid {
    grid-template-columns: repeat(auto-fill, minmax(44px, 1fr));
  }
}
</style>
