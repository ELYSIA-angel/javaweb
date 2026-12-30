import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'

import { useAuthStore } from '@/stores/auth'

const AUTHED_ROLES = ['SUPER_ADMIN', 'EDU_ADMIN', 'TEACHER', 'STUDENT']
const ADMIN_ROLES = ['SUPER_ADMIN', 'EDU_ADMIN']
const TEACHING_ROLES = ['SUPER_ADMIN', 'EDU_ADMIN', 'TEACHER']

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/layout/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'org/majors',
        name: 'majors',
        component: () => import('@/views/org/MajorsView.vue'),
        meta: { title: '专业管理', roles: ADMIN_ROLES }
      },
      {
        path: 'org/classes',
        name: 'classes',
        component: () => import('@/views/org/ClassesView.vue'),
        meta: { title: '班级管理', roles: ADMIN_ROLES }
      },
      {
        path: 'curriculum/courses',
        name: 'courses',
        component: () => import('@/views/curriculum/CoursesView.vue'),
        meta: { title: '课程管理', roles: AUTHED_ROLES }
      },
      {
        path: 'curriculum/classes',
        name: 'teaching-classes',
        component: () => import('@/views/curriculum/TeachingClassesView.vue'),
        meta: { title: '教学班', roles: AUTHED_ROLES }
      },
      {
        path: 'question-bank',
        name: 'question-bank',
        component: () => import('@/views/question/QuestionBankView.vue'),
        meta: { title: '题库管理', roles: TEACHING_ROLES }
      },
      {
        path: 'assessments',
        name: 'assessments',
        component: () => import('@/views/assessment/AssessmentListView.vue'),
        meta: { title: '作业与考试', roles: AUTHED_ROLES }
      },
      {
        path: 'assessments/:id(\\d+)/take',
        name: 'assessment-take',
        component: () => import('@/views/assessment/AssessmentTakeView.vue'),
        meta: { title: '作答', roles: AUTHED_ROLES }
      },
      {
        path: 'assessments/:id(\\d+)/submissions',
        name: 'assessment-submissions',
        component: () => import('@/views/assessment/AssessmentSubmissionsView.vue'),
        meta: { title: '提交记录', roles: TEACHING_ROLES }
      },
      {
        path: 'assessments/:id(\\d+)',
        name: 'assessment-detail',
        component: () => import('@/views/assessment/AssessmentManageView.vue'),
        meta: { title: '试卷详情', roles: TEACHING_ROLES }
      },
      {
        path: 'submissions/:id(\\d+)',
        name: 'submission-detail',
        component: () => import('@/views/grading/SubmissionDetailView.vue'),
        meta: { title: '成绩详情', roles: AUTHED_ROLES }
      },
      {
        path: 'grading',
        name: 'grading',
        component: () => import('@/views/grading/GradebookView.vue'),
        meta: { title: '成绩管理', roles: AUTHED_ROLES }
      },
      {
        path: 'appeals',
        name: 'appeals',
        component: () => import('@/views/grading/AppealsView.vue'),
        meta: { title: '成绩申诉', roles: AUTHED_ROLES }
      },
      {
        path: 'notifications',
        name: 'notifications',
        component: () => import('@/views/NotificationView.vue'),
        meta: { title: '通知中心', roles: AUTHED_ROLES }
      },
      {
        path: 'files',
        name: 'files',
        component: () => import('@/views/file/FileCenterView.vue'),
        meta: { title: '文件中心', roles: AUTHED_ROLES }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  if (!auth.loaded) {
    await auth.fetchMe()
  }

  if (to.meta.public) {
    if (auth.isLoggedIn && to.path === '/login') {
      return '/dashboard'
    }
    return true
  }

  if (!auth.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }

  const roles = to.meta.roles
  if (roles && roles.length > 0 && !roles.includes(auth.role)) {
    return '/dashboard'
  }

  return true
})

export default router
