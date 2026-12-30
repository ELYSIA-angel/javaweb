<script setup lang="ts">
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage, type TableInstance } from 'element-plus'

import {
  createAssessment,
  getAssessmentDetail,
  updateAssessment,
  type AssessmentPayload
} from '@/api/assessment'
import { listTeachingClasses } from '@/api/curriculum'
import { listQuestions } from '@/api/question'
import type { Question, TeachingClass } from '@/types/models'

const props = defineProps<{
  modelValue: boolean
  editingId: number | null
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', value: boolean): void
  (e: 'saved'): void
}>()

const visible = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value)
})

const typeOptions = [
  { value: 'EXAM', label: '考试' },
  { value: 'HOMEWORK', label: '作业' }
]
const questionTypeOptions = [
  { value: 'SINGLE_CHOICE', label: '单选题' },
  { value: 'MULTIPLE_CHOICE', label: '多选题' },
  { value: 'TRUE_FALSE', label: '判断题' },
  { value: 'FILL_BLANK', label: '填空题' },
  { value: 'SHORT_ANSWER', label: '简答题' },
  { value: 'PROGRAMMING', label: '编程题' }
]
const difficultyOptions = [
  { value: 'EASY', label: '简单' },
  { value: 'MEDIUM', label: '中等' },
  { value: 'HARD', label: '困难' }
]

const classes = ref<TeachingClass[]>([])
const saving = ref(false)

interface SelectedQuestion {
  questionId: number
  title: string
  typeLabel: string
  score: number
}

const form = reactive({
  title: '',
  type: 'EXAM',
  teachingClassId: undefined as number | undefined,
  timeRange: [] as [Date, Date] | [],
  durationMinutes: 60,
  description: '',
  assembly: 'MANUAL' as 'MANUAL' | 'RANDOM',
  questions: [] as SelectedQuestion[],
  randomType: '',
  randomDifficulty: '',
  randomKnowledgePoint: '',
  randomCount: 5,
  totalScore: 100
})

const manualTotal = computed(() =>
  form.questions.reduce((sum, item) => sum + Number(item.score || 0), 0)
)

async function loadClasses() {
  try {
    classes.value = await listTeachingClasses()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

function resetForm() {
  form.title = ''
  form.type = 'EXAM'
  form.teachingClassId = undefined
  form.timeRange = []
  form.durationMinutes = 60
  form.description = ''
  form.assembly = 'MANUAL'
  form.questions = []
  form.randomType = ''
  form.randomDifficulty = ''
  form.randomKnowledgePoint = ''
  form.randomCount = 5
  form.totalScore = 100
}

async function init() {
  resetForm()
  await loadClasses()
  if (props.editingId) {
    try {
      const detail = await getAssessmentDetail(props.editingId)
      const a = detail.assessment
      form.title = a.title
      form.type = a.type
      form.teachingClassId = a.teachingClassId
      form.timeRange = [new Date(a.startTime), new Date(a.endTime)]
      form.durationMinutes = a.durationMinutes
      form.description = a.description || ''
      form.assembly = 'MANUAL'
      form.questions = detail.questions.map((q) => ({
        questionId: q.questionId,
        title: q.title,
        typeLabel: q.typeLabel,
        score: Number(q.score)
      }))
    } catch {
      // 错误提示已由请求拦截器统一处理
    }
  }
}

watch(
  () => props.modelValue,
  (open) => {
    if (open) {
      init()
    }
  }
)

// ---- 选择题目 ----
const pickerVisible = ref(false)
const pickerLoading = ref(false)
const pickerQuestions = ref<Question[]>([])
const pickerSelection = ref<Question[]>([])
const pickerTable = ref<TableInstance>()
const pickerKeyword = ref('')

const availableQuestions = computed(() => {
  const used = new Set(form.questions.map((item) => item.questionId))
  const keyword = pickerKeyword.value.trim()
  return pickerQuestions.value.filter(
    (q) => !used.has(q.id) && (!keyword || q.title.includes(keyword))
  )
})

async function openPicker() {
  pickerVisible.value = true
  pickerSelection.value = []
  pickerLoading.value = true
  try {
    const res = await listQuestions({ page: 1, size: 100 })
    pickerQuestions.value = res.items
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    pickerLoading.value = false
  }
}

function onPickerSelection(rows: Question[]) {
  pickerSelection.value = rows
}

function confirmPicker() {
  for (const q of pickerSelection.value) {
    form.questions.push({
      questionId: q.id,
      title: q.title,
      typeLabel: q.typeLabel,
      score: Number(q.defaultScore)
    })
  }
  pickerVisible.value = false
}

function removeQuestion(index: number) {
  form.questions.splice(index, 1)
}

async function save() {
  if (!form.title.trim()) {
    ElMessage.warning('请填写标题')
    return
  }
  if (!form.teachingClassId) {
    ElMessage.warning('请选择教学班')
    return
  }
  if (!form.timeRange || form.timeRange.length !== 2) {
    ElMessage.warning('请选择开始和结束时间')
    return
  }
  if (new Date(form.timeRange[1]).getTime() <= new Date(form.timeRange[0]).getTime()) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return
  }
  if (form.assembly === 'MANUAL' && form.questions.length === 0) {
    ElMessage.warning('请至少添加一道题目')
    return
  }
  if (form.assembly === 'RANDOM' && (!form.randomCount || form.randomCount < 1)) {
    ElMessage.warning('请填写随机抽题数量')
    return
  }

  const payload: AssessmentPayload = {
    title: form.title.trim(),
    type: form.type,
    teachingClassId: form.teachingClassId,
    startTime: new Date(form.timeRange[0]).toISOString(),
    endTime: new Date(form.timeRange[1]).toISOString(),
    durationMinutes: form.durationMinutes,
    description: form.description.trim() || undefined,
    assembly: form.assembly
  }
  if (form.assembly === 'MANUAL') {
    payload.questions = form.questions.map((item) => ({
      questionId: item.questionId,
      score: Number(item.score)
    }))
    payload.totalScore = manualTotal.value
  } else {
    payload.totalScore = form.totalScore
    payload.randomRule = {
      type: form.randomType || undefined,
      difficulty: form.randomDifficulty || undefined,
      knowledgePoint: form.randomKnowledgePoint.trim() || undefined,
      count: form.randomCount
    }
  }

  saving.value = true
  try {
    if (props.editingId) {
      await updateAssessment(props.editingId, payload)
    } else {
      await createAssessment(payload)
    }
    ElMessage.success('保存成功')
    visible.value = false
    emit('saved')
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    :title="editingId ? '编辑作业/考试' : '新建作业/考试'"
    width="min(860px, 94vw)"
    destroy-on-close
  >
    <el-form label-width="92px">
      <el-row :gutter="12">
        <el-col :xs="24" :sm="14">
          <el-form-item label="标题" required>
            <el-input v-model="form.title" placeholder="如：数据结构第一章测验" />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="10">
          <el-form-item label="类型" required>
            <el-select v-model="form.type" style="width: 100%">
              <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="教学班" required>
        <el-select v-model="form.teachingClassId" placeholder="请选择教学班" style="width: 100%">
          <el-option
            v-for="item in classes"
            :key="item.id"
            :label="`${item.name}（${item.courseName} · ${item.semesterName}）`"
            :value="item.id"
          />
        </el-select>
      </el-form-item>

      <el-row :gutter="12">
        <el-col :xs="24" :sm="14">
          <el-form-item label="时间窗口" required>
            <el-date-picker
              v-model="form.timeRange"
              type="datetimerange"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              format="YYYY-MM-DD HH:mm"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :xs="24" :sm="10">
          <el-form-item label="考试时长">
            <el-input-number v-model="form.durationMinutes" :min="1" :max="600" style="width: 100%" />
          </el-form-item>
        </el-col>
      </el-row>

      <el-form-item label="说明">
        <el-input v-model="form.description" type="textarea" :rows="2" placeholder="可选" />
      </el-form-item>

      <el-form-item label="组卷方式">
        <el-radio-group v-model="form.assembly">
          <el-radio-button label="MANUAL">手动组卷</el-radio-button>
          <el-radio-button label="RANDOM">随机组卷</el-radio-button>
        </el-radio-group>
      </el-form-item>

      <template v-if="form.assembly === 'MANUAL'">
        <el-form-item label="试卷题目" required>
          <div class="selected-wrap">
            <div class="selected-toolbar">
              <span class="total-tip">已选 {{ form.questions.length }} 题，总分 {{ manualTotal }}</span>
              <el-button type="primary" plain size="small" @click="openPicker">选择题目</el-button>
            </div>
            <el-table v-if="form.questions.length" :data="form.questions" size="small" border>
              <el-table-column type="index" width="50" />
              <el-table-column prop="title" label="题干" min-width="220" show-overflow-tooltip />
              <el-table-column prop="typeLabel" label="题型" width="90" />
              <el-table-column label="分值" width="140">
                <template #default="{ row }">
                  <el-input-number v-model="row.score" :min="0.5" :max="100" :step="0.5" size="small" style="width: 110px" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="80">
                <template #default="{ $index }">
                  <el-button link type="danger" size="small" @click="removeQuestion($index)">移除</el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-else description="尚未选择题目" :image-size="60" />
          </div>
        </el-form-item>
      </template>

      <template v-else>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="8">
            <el-form-item label="题型">
              <el-select v-model="form.randomType" placeholder="不限" clearable style="width: 100%">
                <el-option v-for="item in questionTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="难度">
              <el-select v-model="form.randomDifficulty" placeholder="不限" clearable style="width: 100%">
                <el-option v-for="item in difficultyOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="知识点">
              <el-input v-model="form.randomKnowledgePoint" placeholder="可选，模糊匹配" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="8">
            <el-form-item label="抽题数量" required>
              <el-input-number v-model="form.randomCount" :min="1" :max="50" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="试卷总分">
              <el-input-number v-model="form.totalScore" :min="1" :max="1000" :step="5" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <p class="random-hint">随机组卷会根据条件抽题，并将总分平均分配到各题（无法整除时差额计入最后一题）。</p>
      </template>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="save">保存</el-button>
    </template>

    <el-dialog v-model="pickerVisible" title="选择题目" width="min(760px, 92vw)" append-to-body>
      <div class="picker-toolbar">
        <el-input v-model="pickerKeyword" placeholder="按题干关键字过滤" clearable style="width: 240px" />
      </div>
      <el-table
        ref="pickerTable"
        :data="availableQuestions"
        v-loading="pickerLoading"
        max-height="360"
        @selection-change="onPickerSelection"
      >
        <el-table-column type="selection" width="46" />
        <el-table-column prop="title" label="题干" min-width="240" show-overflow-tooltip />
        <el-table-column prop="typeLabel" label="题型" width="90" />
        <el-table-column prop="difficultyLabel" label="难度" width="80" />
        <el-table-column prop="defaultScore" label="默认分值" width="90" />
      </el-table>
      <template #footer>
        <el-button @click="pickerVisible = false">取消</el-button>
        <el-button type="primary" :disabled="pickerSelection.length === 0" @click="confirmPicker">
          添加所选（{{ pickerSelection.length }}）
        </el-button>
      </template>
    </el-dialog>
  </el-dialog>
</template>

<style scoped>
.selected-wrap {
  width: 100%;
}

.selected-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.total-tip {
  font-size: 13px;
  color: #475569;
}

.random-hint {
  margin: 0 0 8px 92px;
  font-size: 12px;
  color: #6b7280;
}

.picker-toolbar {
  margin-bottom: 10px;
}
</style>
