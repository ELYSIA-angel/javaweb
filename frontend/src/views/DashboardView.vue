<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'

import { fetchSummary } from '@/api/dashboard'
import { useAuthStore } from '@/stores/auth'
import type { DashboardSummary } from '@/types/models'

const auth = useAuthStore()
const loading = ref(false)
const summary = ref<DashboardSummary | null>(null)

const roleLabels: Record<string, string> = {
  SUPER_ADMIN: '超级管理员',
  EDU_ADMIN: '教务管理员',
  TEACHER: '教师',
  STUDENT: '学生'
}

const cards = computed(() => {
  const s = summary.value
  if (!s) {
    return [] as { label: string; value: number }[]
  }
  if (auth.role === 'STUDENT') {
    return [
      { label: '待完成作业/考试', value: s.todoAssessments },
      { label: '已提交', value: s.mySubmissions },
      { label: '我的任务总数', value: s.assessments },
      { label: '未读通知', value: s.unread }
    ]
  }
  if (auth.role === 'TEACHER') {
    return [
      { label: '我的作业/考试', value: s.assessments },
      { label: '待批改提交', value: s.toGrade },
      { label: '课程', value: s.courses },
      { label: '未读通知', value: s.unread }
    ]
  }
  return [
    { label: '专业', value: s.majors },
    { label: '行政班级', value: s.classes },
    { label: '课程', value: s.courses },
    { label: '教学班', value: s.teachingClasses },
    { label: '系统账号', value: s.users },
    { label: '作业/考试', value: s.assessments },
    { label: '未读通知', value: s.unread }
  ]
})

onMounted(async () => {
  loading.value = true
  try {
    summary.value = await fetchSummary()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="dashboard">
    <section class="welcome page-card">
      <div>
        <h2>欢迎回来，{{ auth.user?.realName }}</h2>
        <p>
          当前角色：{{ roleLabels[auth.role] ?? auth.role }}，登录账号 {{ auth.user?.username }}
        </p>
      </div>
      <el-tag size="large" effect="plain" type="primary">在线作业与考试系统</el-tag>
    </section>

    <section class="stat-grid" v-loading="loading">
      <div v-for="card in cards" :key="card.label" class="stat-card">
        <div class="stat-value">{{ card.value }}</div>
        <div class="stat-label">{{ card.label }}</div>
      </div>
    </section>

    <section class="page-card">
      <div class="page-header">
        <h2>流程说明</h2>
        <p class="page-desc">从出题到成绩复核的完整闭环</p>
      </div>
      <ul class="stage-list">
        <li>教师：题库管理 → 创建作业/考试（手动或随机组卷）→ 发布 → 结束收卷 → 批改主观题 → 发布成绩 → 归档。</li>
        <li>学生：在「作业与考试」中进入作答 → 答案自动保存（乐观锁）→ 交卷（幂等）→ 客观题自动判分、编程题异步评测 → 查看成绩。</li>
        <li>成绩发布后：学生可申请复核，教师处理申诉并调整分数，结果通过站内通知送达。</li>
        <li>编程题当前使用 Mock 评测适配器（非真实沙箱），后续可替换为 Docker / Judge0。</li>
      </ul>
      <p class="demo-hint">
        演示账号：admin / jiaowu / teacher1 / teacher2 / student1 ~ student8，统一密码 123456。
      </p>
    </section>
  </div>
</template>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.welcome {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.welcome h2 {
  margin: 0 0 6px;
  font-size: 20px;
}

.welcome p {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 16px;
}

.stat-card {
  background: #ffffff;
  border-radius: 10px;
  padding: 18px 20px;
  box-shadow: 0 1px 3px rgba(15, 23, 42, 0.06);
}

.stat-value {
  font-size: 26px;
  font-weight: 700;
  color: #1d4ed8;
}

.stat-label {
  margin-top: 4px;
  font-size: 13px;
  color: #6b7280;
}

.stage-list {
  margin: 0 0 12px;
  padding-left: 20px;
  font-size: 14px;
  line-height: 1.9;
  color: #374151;
}

.demo-hint {
  margin: 0;
  padding: 10px 12px;
  border-radius: 8px;
  background: #f8fafc;
  font-size: 13px;
  color: #475569;
}
</style>
