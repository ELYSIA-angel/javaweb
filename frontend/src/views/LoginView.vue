<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'

import { useAuthStore } from '@/stores/auth'

interface LoginForm {
  username: string
  password: string
}

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive<LoginForm>({
  username: '',
  password: ''
})

const rules: FormRules<LoginForm> = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const demoAccounts = [
  { label: '超级管理员', username: 'admin' },
  { label: '教务管理员', username: 'jiaowu' },
  { label: '教师', username: 'teacher1' },
  { label: '学生', username: 'student1' }
]

function fillDemo(username: string) {
  form.username = username
  form.password = '123456'
}

async function onSubmit() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) {
    return
  }

  loading.value = true
  try {
    await auth.login(form.username, form.password)
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/dashboard'
    router.replace(redirect)
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <span class="brand-mark">CW</span>
        <div>
          <h1>计算机学科在线作业系统</h1>
          <p>Campus Work · 高校教学作业与考试平台</p>
        </div>
      </div>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        @submit.prevent="onSubmit"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
            autocomplete="current-password"
            @keyup.enter="onSubmit"
          />
        </el-form-item>
        <el-button type="primary" class="submit-btn" :loading="loading" @click="onSubmit">
          登录
        </el-button>
      </el-form>

      <div class="demo-area">
        <div class="demo-title">演示账号（初始密码 123456，点击快速填充）</div>
        <div class="demo-tags">
          <el-button
            v-for="account in demoAccounts"
            :key="account.username"
            size="small"
            round
            @click="fillDemo(account.username)"
          >
            {{ account.label }} · {{ account.username }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 20px;
  background:
    radial-gradient(circle at 15% 20%, rgba(59, 130, 246, 0.25), transparent 45%),
    radial-gradient(circle at 85% 80%, rgba(99, 102, 241, 0.25), transparent 45%),
    #0f172a;
}

.login-card {
  width: min(420px, 100%);
  background: #ffffff;
  border-radius: 14px;
  padding: 32px 28px 24px;
  box-shadow: 0 24px 60px rgba(2, 6, 23, 0.35);
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  color: #ffffff;
  font-size: 16px;
  font-weight: 700;
  flex-shrink: 0;
}

.login-brand h1 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #0f172a;
}

.login-brand p {
  margin: 4px 0 0;
  font-size: 12px;
  color: #6b7280;
}

.submit-btn {
  width: 100%;
  margin-top: 4px;
}

.demo-area {
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px dashed #e5e7eb;
}

.demo-title {
  font-size: 12px;
  color: #6b7280;
  margin-bottom: 10px;
}

.demo-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.demo-tags .el-button + .el-button {
  margin-left: 0;
}
</style>
