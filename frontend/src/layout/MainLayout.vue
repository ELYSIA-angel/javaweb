<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

interface MenuItem {
  path: string
  title: string
  roles?: string[]
}

const allMenus: MenuItem[] = [
  { path: '/dashboard', title: '首页' },
  { path: '/org/majors', title: '专业管理', roles: ['SUPER_ADMIN', 'EDU_ADMIN'] },
  { path: '/org/classes', title: '班级管理', roles: ['SUPER_ADMIN', 'EDU_ADMIN'] },
  { path: '/curriculum/courses', title: '课程管理' },
  { path: '/curriculum/classes', title: '教学班' },
  { path: '/question-bank', title: '题库管理', roles: ['SUPER_ADMIN', 'EDU_ADMIN', 'TEACHER'] },
  { path: '/assessments', title: '作业与考试' },
  { path: '/grading', title: '成绩管理' },
  { path: '/appeals', title: '成绩申诉' },
  { path: '/notifications', title: '通知中心' },
  { path: '/files', title: '文件中心' }
]

const roleLabels: Record<string, string> = {
  SUPER_ADMIN: '超级管理员',
  EDU_ADMIN: '教务管理员',
  TEACHER: '教师',
  STUDENT: '学生'
}

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const collapsed = ref(false)
const drawerVisible = ref(false)
const isMobile = ref(false)

const menus = computed(() =>
  allMenus.filter((item) => !item.roles || item.roles.includes(auth.role))
)
const roleLabel = computed(() => roleLabels[auth.role] ?? auth.role)

function syncViewport() {
  isMobile.value = window.innerWidth <= 900
}

function onMenuSelect() {
  drawerVisible.value = false
}

async function onLogout() {
  await auth.logout()
  router.replace('/login')
}

onMounted(() => {
  syncViewport()
  window.addEventListener('resize', syncViewport)
})

onUnmounted(() => {
  window.removeEventListener('resize', syncViewport)
})
</script>

<template>
  <el-container class="layout">
    <el-aside v-if="!isMobile" :width="collapsed ? '64px' : '220px'" class="aside">
      <div class="brand" @click="router.push('/dashboard')">
        <span class="brand-mark">CW</span>
        <span v-show="!collapsed" class="brand-name">计算机在线作业系统</span>
      </div>
      <el-menu
        class="menu"
        :default-active="route.path"
        :collapse="collapsed"
        :collapse-transition="false"
        router
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          {{ item.title }}
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-drawer v-else v-model="drawerVisible" direction="ltr" size="220px" :with-header="false">
      <div class="brand brand-mobile">
        <span class="brand-mark">CW</span>
        <span class="brand-name">计算机在线作业系统</span>
      </div>
      <el-menu
        class="menu"
        :default-active="route.path"
        router
        @select="onMenuSelect"
      >
        <el-menu-item v-for="item in menus" :key="item.path" :index="item.path">
          {{ item.title }}
        </el-menu-item>
      </el-menu>
    </el-drawer>

    <el-container class="body">
      <el-header class="header">
        <div class="header-left">
          <el-button v-if="!isMobile" text @click="collapsed = !collapsed">
            {{ collapsed ? '展开菜单' : '收起菜单' }}
          </el-button>
          <el-button v-else text @click="drawerVisible = true">菜单</el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item>在线作业系统</el-breadcrumb-item>
            <el-breadcrumb-item>{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag size="small" type="info" effect="plain">{{ roleLabel }}</el-tag>
          <span class="user-name">{{ auth.user?.realName }}</span>
          <el-button text type="danger" @click="onLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}

.aside {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border-right: 1px solid #e5e7eb;
  transition: width 0.2s ease;
  overflow: hidden;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 56px;
  padding: 0 16px;
  cursor: pointer;
  flex-shrink: 0;
  border-bottom: 1px solid #f1f5f9;
}

.brand-mobile {
  padding: 0 4px;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: linear-gradient(135deg, #2563eb, #4f46e5);
  color: #ffffff;
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
}

.brand-name {
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
}

.body {
  min-width: 0;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  height: 56px;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-shrink: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
}

.main {
  padding: 20px;
  overflow-y: auto;
}

@media (max-width: 900px) {
  .header {
    padding: 0 12px;
  }

  .main {
    padding: 12px;
  }

  .user-name {
    display: none;
  }
}
</style>
