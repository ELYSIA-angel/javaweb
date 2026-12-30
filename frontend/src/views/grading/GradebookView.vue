<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { listAssessments, publishGrades } from '@/api/assessment'
import { useAuthStore } from '@/stores/auth'
import type { Assessment } from '@/types/models'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(false)
const rows = ref<Assessment[]>([])

const isStudent = computed(() => auth.role === 'STUDENT')

const visibleRows = computed(() => {
  if (isStudent.value) {
    return rows.value.filter((item) => item.gradedVisible && item.mySubmissionId)
  }
  return rows.value.filter((item) => item.status !== 'DRAFT')
})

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

async function onPublishGrades(row: Assessment) {
  try {
    await ElMessageBox.confirm('发布后学生可查看分数并申请复核，确定发布成绩吗？', '操作确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await publishGrades(row.id)
    ElMessage.success('成绩已发布')
    await load()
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
        <h2>成绩管理</h2>
        <p class="page-desc">
          {{ isStudent ? '查看已发布的成绩与答卷，有疑问可申请复核' : '查看各次作业/考试的提交与批改进度' }}
        </p>
      </div>
    </div>

    <el-table :data="visibleRows" v-loading="loading" stripe>
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="typeLabel" label="类型" width="80" />
      <el-table-column label="课程 / 教学班" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ row.courseName }} · {{ row.teachingClassName }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag size="small">{{ row.statusLabel }}</el-tag>
        </template>
      </el-table-column>

      <template v-if="isStudent">
        <el-table-column label="我的成绩" width="130">
          <template #default="{ row }">
            {{ row.myScore ?? 0 }} / {{ row.totalScore }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/submissions/${row.mySubmissionId}`)">
              查看成绩
            </el-button>
          </template>
        </el-table-column>
      </template>

      <template v-else>
        <el-table-column label="已提交" width="90">
          <template #default="{ row }">{{ row.submittedCount }}</template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="router.push(`/assessments/${row.id}/submissions`)">
              提交 / 批改
            </el-button>
            <el-button
              v-if="['CLOSED', 'GRADING'].includes(row.status)"
              link
              type="success"
              @click="onPublishGrades(row)"
            >
              发布成绩
            </el-button>
          </template>
        </el-table-column>
      </template>
    </el-table>

    <el-empty v-if="!loading && visibleRows.length === 0" :description="isStudent ? '暂无已发布的成绩' : '暂无成绩数据'" />
  </div>
</template>
