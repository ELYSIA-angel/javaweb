<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  createQuestion,
  deleteQuestion,
  importQuestions,
  listQuestions,
  questionExportUrl,
  questionImportTemplateUrl,
  updateQuestion,
  type QuestionPayload
} from '@/api/question'
import type { Question, QuestionImportResult } from '@/types/models'

const typeOptions = [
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
const languageOptions = ['java', 'python', 'cpp', 'javascript']
const difficultyLabels: Record<string, string> = { EASY: '简单', MEDIUM: '中等', HARD: '困难' }

const loading = ref(false)
const rows = ref<Question[]>([])
const total = ref(0)
const query = reactive({ type: '', difficulty: '', keyword: '', page: 1, size: 10 })

async function load() {
  loading.value = true
  try {
    const res = await listQuestions({
      type: query.type || undefined,
      difficulty: query.difficulty || undefined,
      keyword: query.keyword || undefined,
      page: query.page,
      size: query.size
    })
    rows.value = res.items
    total.value = res.total
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

function resetSearch() {
  query.type = ''
  query.difficulty = ''
  query.keyword = ''
  query.page = 1
  load()
}

function onPageChange(page: number) {
  query.page = page
  load()
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)

interface OptionRow {
  key: string
  text: string
}

const form = reactive({
  type: 'SINGLE_CHOICE',
  title: '',
  difficulty: 'MEDIUM',
  knowledgePoint: '',
  defaultScore: 5,
  options: [] as OptionRow[],
  singleAnswer: '',
  multipleAnswer: [] as string[],
  boolAnswer: 'true',
  textAnswer: '',
  programmingLanguage: 'java'
})

const isChoice = computed(
  () => form.type === 'SINGLE_CHOICE' || form.type === 'MULTIPLE_CHOICE'
)
const isTextAnswer = computed(
  () => form.type === 'FILL_BLANK' || form.type === 'SHORT_ANSWER' || form.type === 'PROGRAMMING'
)

watch(
  () => form.type,
  (type) => {
    if ((type === 'SINGLE_CHOICE' || type === 'MULTIPLE_CHOICE') && form.options.length === 0) {
      form.options = [
        { key: 'A', text: '' },
        { key: 'B', text: '' }
      ]
    }
  }
)

function resetForm() {
  form.type = 'SINGLE_CHOICE'
  form.title = ''
  form.difficulty = 'MEDIUM'
  form.knowledgePoint = ''
  form.defaultScore = 5
  form.options = []
  form.singleAnswer = ''
  form.multipleAnswer = []
  form.boolAnswer = 'true'
  form.textAnswer = ''
  form.programmingLanguage = 'java'
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: Question) {
  editingId.value = row.id
  form.type = row.type
  form.title = row.title
  form.difficulty = row.difficulty || 'MEDIUM'
  form.knowledgePoint = row.knowledgePoint || ''
  form.defaultScore = Number(row.defaultScore)
  form.options = row.options.map((option) => ({ key: option.key, text: option.text }))
  form.singleAnswer = row.type === 'SINGLE_CHOICE' ? row.standardAnswer || '' : ''
  form.multipleAnswer =
    row.type === 'MULTIPLE_CHOICE' && row.standardAnswer
      ? row.standardAnswer.split(',').filter(Boolean)
      : []
  form.boolAnswer = row.standardAnswer === 'false' ? 'false' : 'true'
  form.textAnswer = isTextAnswer.value ? row.standardAnswer || '' : ''
  form.programmingLanguage = row.programmingLanguage || 'java'
  dialogVisible.value = true
}

function addOption() {
  const key = String.fromCharCode(65 + form.options.length)
  form.options.push({ key, text: '' })
}

function removeOption(index: number) {
  form.options.splice(index, 1)
  form.options.forEach((option, i) => {
    option.key = String.fromCharCode(65 + i)
  })
  form.multipleAnswer = form.multipleAnswer.filter((key) =>
    form.options.some((option) => option.key === key)
  )
  if (!form.options.some((option) => option.key === form.singleAnswer)) {
    form.singleAnswer = ''
  }
}

function buildPayload(): QuestionPayload | null {
  if (!form.title.trim()) {
    ElMessage.warning('请填写题干')
    return null
  }
  const payload: QuestionPayload = {
    type: form.type,
    title: form.title.trim(),
    difficulty: form.difficulty,
    knowledgePoint: form.knowledgePoint.trim() || undefined,
    defaultScore: form.defaultScore
  }
  if (isChoice.value) {
    if (form.options.length < 2) {
      ElMessage.warning('选择题至少需要 2 个选项')
      return null
    }
    if (form.options.some((option) => !option.text.trim())) {
      ElMessage.warning('请填写完整的选项内容')
      return null
    }
    payload.options = form.options.map((option) => ({ key: option.key, text: option.text.trim() }))
    if (form.type === 'SINGLE_CHOICE') {
      if (!form.singleAnswer) {
        ElMessage.warning('请选择标准答案')
        return null
      }
      payload.standardAnswer = form.singleAnswer
    } else {
      if (form.multipleAnswer.length === 0) {
        ElMessage.warning('请选择标准答案')
        return null
      }
      payload.standardAnswer = [...form.multipleAnswer].sort().join(',')
    }
  } else if (form.type === 'TRUE_FALSE') {
    payload.standardAnswer = form.boolAnswer
  } else if (form.type === 'FILL_BLANK') {
    if (!form.textAnswer.trim()) {
      ElMessage.warning('请填写填空题答案')
      return null
    }
    payload.standardAnswer = form.textAnswer.trim()
  } else if (form.type === 'SHORT_ANSWER') {
    payload.standardAnswer = form.textAnswer.trim() || undefined
  } else if (form.type === 'PROGRAMMING') {
    payload.programmingLanguage = form.programmingLanguage
    payload.standardAnswer = form.textAnswer.trim() || undefined
  }
  return payload
}

async function save() {
  const payload = buildPayload()
  if (!payload) {
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await updateQuestion(editingId.value, payload)
    } else {
      await createQuestion(payload)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    saving.value = false
  }
}

async function remove(row: Question) {
  try {
    await ElMessageBox.confirm(`确定删除题目「${row.title.slice(0, 20)}」吗？`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteQuestion(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

// ---- Excel 导入导出 ----
const importing = ref(false)
const importInput = ref<HTMLInputElement | null>(null)
const importResultVisible = ref(false)
const importResult = ref<QuestionImportResult | null>(null)

function triggerImport() {
  importInput.value?.click()
}

async function onImportFileChange(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  input.value = ''
  if (!file) {
    return
  }
  if (!file.name.toLowerCase().endsWith('.xlsx')) {
    ElMessage.warning('请选择 .xlsx 格式的 Excel 文件')
    return
  }
  importing.value = true
  try {
    const result = await importQuestions(file)
    importResult.value = result
    importResultVisible.value = true
    if (result.successCount > 0) {
      await load()
    }
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    importing.value = false
  }
}

function exportExcel() {
  window.open(
    questionExportUrl({
      type: query.type || undefined,
      difficulty: query.difficulty || undefined,
      keyword: query.keyword || undefined
    }),
    '_blank'
  )
}

function downloadTemplate() {
  window.open(questionImportTemplateUrl(), '_blank')
}

onMounted(load)
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>题库管理</h2>
        <p class="page-desc">支持单选、多选、判断、填空、简答、编程六种题型，支持 Excel 批量导入导出</p>
      </div>
      <div class="header-actions">
        <el-button :loading="importing" @click="triggerImport">导入 Excel</el-button>
        <el-button @click="exportExcel">导出 Excel</el-button>
        <el-button @click="downloadTemplate">下载模板</el-button>
        <el-button type="primary" @click="openCreate">新建题目</el-button>
        <input
          ref="importInput"
          type="file"
          accept=".xlsx"
          class="hidden-file"
          @change="onImportFileChange"
        />
      </div>
    </div>

    <div class="filter-bar">
      <el-select v-model="query.type" placeholder="题型" clearable style="width: 140px">
        <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
      </el-select>
      <el-select v-model="query.difficulty" placeholder="难度" clearable style="width: 120px">
        <el-option
          v-for="item in difficultyOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
      <el-input
        v-model="query.keyword"
        placeholder="搜索题干 / 知识点"
        clearable
        style="width: 220px"
        @keyup.enter="search"
      />
      <el-button type="primary" plain @click="search">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="title" label="题干" min-width="260" show-overflow-tooltip />
      <el-table-column prop="typeLabel" label="题型" width="100" />
      <el-table-column label="难度" width="90">
        <template #default="{ row }">{{ difficultyLabels[row.difficulty] || row.difficulty }}</template>
      </el-table-column>
      <el-table-column prop="knowledgePoint" label="知识点" width="140" show-overflow-tooltip />
      <el-table-column prop="defaultScore" label="默认分值" width="100" />
      <el-table-column prop="creatorName" label="创建人" width="100" />
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="query.size"
        :current-page="query.page"
        @current-change="onPageChange"
      />
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑题目' : '新建题目'"
      width="min(680px, 92vw)"
      destroy-on-close
    >
      <el-form label-width="92px">
        <el-form-item label="题型" required>
          <el-select v-model="form.type" style="width: 100%">
            <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="题干" required>
          <el-input v-model="form.title" type="textarea" :rows="3" placeholder="请输入题目内容" />
        </el-form-item>
        <el-row :gutter="12">
          <el-col :xs="24" :sm="8">
            <el-form-item label="难度">
              <el-select v-model="form.difficulty" style="width: 100%">
                <el-option
                  v-for="item in difficultyOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="默认分值">
              <el-input-number v-model="form.defaultScore" :min="0.5" :max="100" :step="0.5" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :sm="8">
            <el-form-item label="知识点">
              <el-input v-model="form.knowledgePoint" placeholder="如：进程管理" />
            </el-form-item>
          </el-col>
        </el-row>

        <template v-if="isChoice">
          <el-form-item label="选项" required>
            <div class="option-list">
              <div v-for="(option, index) in form.options" :key="option.key" class="option-row">
                <span class="option-key">{{ option.key }}</span>
                <el-input v-model="option.text" :placeholder="`选项 ${option.key} 内容`" />
                <el-button link type="danger" :disabled="form.options.length <= 2" @click="removeOption(index)">
                  删除
                </el-button>
              </div>
              <el-button text type="primary" @click="addOption">+ 添加选项</el-button>
            </div>
          </el-form-item>
          <el-form-item label="标准答案" required>
            <el-radio-group v-if="form.type === 'SINGLE_CHOICE'" v-model="form.singleAnswer">
              <el-radio v-for="option in form.options" :key="option.key" :label="option.key">
                {{ option.key }}
              </el-radio>
            </el-radio-group>
            <el-checkbox-group v-else v-model="form.multipleAnswer">
              <el-checkbox v-for="option in form.options" :key="option.key" :label="option.key">
                {{ option.key }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
        </template>

        <template v-else-if="form.type === 'TRUE_FALSE'">
          <el-form-item label="标准答案" required>
            <el-radio-group v-model="form.boolAnswer">
              <el-radio label="true">正确</el-radio>
              <el-radio label="false">错误</el-radio>
            </el-radio-group>
          </el-form-item>
        </template>

        <template v-else-if="form.type === 'FILL_BLANK'">
          <el-form-item label="标准答案" required>
            <el-input v-model="form.textAnswer" placeholder="多个可接受答案用 | 分隔，比较时忽略大小写" />
          </el-form-item>
        </template>

        <template v-else-if="form.type === 'SHORT_ANSWER'">
          <el-form-item label="参考答案">
            <el-input v-model="form.textAnswer" type="textarea" :rows="3" placeholder="仅作教师批改参考，可留空" />
          </el-form-item>
        </template>

        <template v-else-if="form.type === 'PROGRAMMING'">
          <el-form-item label="编程语言">
            <el-select v-model="form.programmingLanguage" style="width: 200px">
              <el-option v-for="lang in languageOptions" :key="lang" :label="lang" :value="lang" />
            </el-select>
          </el-form-item>
          <el-form-item label="参考题解">
            <el-input v-model="form.textAnswer" type="textarea" :rows="4" placeholder="可选" />
          </el-form-item>
        </template>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="importResultVisible" title="导入结果" width="min(560px, 92vw)">
      <div v-if="importResult" class="import-result">
        <p>
          成功导入 <strong>{{ importResult.successCount }}</strong> 道题，失败
          <strong>{{ importResult.failedCount }}</strong> 道。
        </p>
        <ul v-if="importResult.errors.length > 0" class="import-errors">
          <li v-for="(error, index) in importResult.errors" :key="index">{{ error }}</li>
        </ul>
      </div>
      <template #footer>
        <el-button type="primary" @click="importResultVisible = false">知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.header-actions {
  display: flex;
  flex-wrap: wrap;
  justify-content: flex-end;
  gap: 8px;
}

.header-actions :deep(.el-button + .el-button) {
  margin-left: 0;
}

.hidden-file {
  display: none;
}

.import-result p {
  margin: 0 0 10px;
  font-size: 14px;
}

.import-errors {
  max-height: 240px;
  overflow-y: auto;
  margin: 0;
  padding: 10px 12px 10px 28px;
  border-radius: 8px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
  line-height: 1.8;
}

.filter-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: center;
  margin-bottom: 16px;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.option-list {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-key {
  width: 24px;
  text-align: center;
  font-weight: 600;
  color: #2563eb;
}
</style>
