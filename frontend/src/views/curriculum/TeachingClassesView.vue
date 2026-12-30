<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  createTeachingClass,
  deleteTeachingClass,
  listCourses,
  listTeachingClasses,
  updateTeachingClass
} from '@/api/curriculum'
import { listSemesters, listTeachers } from '@/api/org'
import { useAuthStore } from '@/stores/auth'
import type { Course, Semester, TeacherOption, TeachingClass } from '@/types/models'

const auth = useAuthStore()
const isAdmin = computed(() => ['SUPER_ADMIN', 'EDU_ADMIN'].includes(auth.role))

const rows = ref<TeachingClass[]>([])
const courses = ref<Course[]>([])
const semesters = ref<Semester[]>([])
const teachers = ref<TeacherOption[]>([])
const loading = ref(false)

const scopeHint = computed(() => {
  if (auth.role === 'STUDENT') return '仅显示我选修的教学班'
  if (auth.role === 'TEACHER') return '仅显示我授课的教学班'
  return '显示全部教学班'
})

async function load() {
  loading.value = true
  try {
    rows.value = await listTeachingClasses()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function loadOptions() {
  try {
    const [courseList, semesterList, teacherList] = await Promise.all([
      listCourses(),
      listSemesters(),
      listTeachers()
    ])
    courses.value = courseList
    semesters.value = semesterList
    teachers.value = teacherList
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const form = reactive({
  name: '',
  courseId: undefined as number | undefined,
  semesterId: undefined as number | undefined,
  teacherId: undefined as number | undefined
})

function openCreate() {
  editingId.value = null
  form.name = ''
  form.courseId = undefined
  form.semesterId = semesters.value.find((item) => item.active)?.id
  form.teacherId = undefined
  dialogVisible.value = true
}

function openEdit(row: TeachingClass) {
  editingId.value = row.id
  form.name = row.name
  form.courseId = row.courseId
  form.semesterId = row.semesterId
  form.teacherId = row.teacherId
  dialogVisible.value = true
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写教学班名称')
    return
  }
  if (!form.courseId || !form.semesterId || !form.teacherId) {
    ElMessage.warning('请选择课程、学期和任课教师')
    return
  }
  saving.value = true
  try {
    const payload = {
      name: form.name.trim(),
      courseId: form.courseId,
      semesterId: form.semesterId,
      teacherId: form.teacherId
    }
    if (editingId.value) {
      await updateTeachingClass(editingId.value, payload)
    } else {
      await createTeachingClass(payload)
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

async function remove(row: TeachingClass) {
  try {
    await ElMessageBox.confirm(`确定删除教学班「${row.name}」吗？已有作业/考试的教学班无法删除。`, '删除确认', {
      type: 'warning'
    })
  } catch {
    return
  }
  try {
    await deleteTeachingClass(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

onMounted(() => {
  load()
  if (isAdmin.value) {
    loadOptions()
  }
})
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>教学班</h2>
        <p class="page-desc">{{ scopeHint }}，共 {{ rows.length }} 个{{ isAdmin ? '，可新增、编辑、删除' : '' }}</p>
      </div>
      <el-button v-if="isAdmin" type="primary" @click="openCreate">新建教学班</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="id" label="编号" width="90" />
      <el-table-column prop="name" label="教学班名称" width="180" />
      <el-table-column prop="courseName" label="课程" width="160" />
      <el-table-column prop="semesterName" label="学期" width="200" />
      <el-table-column prop="teacherName" label="任课教师" width="120" />
      <el-table-column prop="studentCount" label="选课人数" width="110" />
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑教学班' : '新建教学班'"
      width="min(520px, 92vw)"
      destroy-on-close
    >
      <el-form label-width="92px">
        <el-form-item label="教学班名称" required>
          <el-input v-model="form.name" placeholder="如：数据结构 B 班" maxlength="64" />
        </el-form-item>
        <el-form-item label="课程" required>
          <el-select v-model="form.courseId" placeholder="请选择课程" style="width: 100%">
            <el-option v-for="item in courses" :key="item.id" :label="`${item.name}（${item.code}）`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期" required>
          <el-select v-model="form.semesterId" placeholder="请选择学期" style="width: 100%">
            <el-option v-for="item in semesters" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="任课教师" required>
          <el-select v-model="form.teacherId" placeholder="请选择教师" style="width: 100%">
            <el-option
              v-for="item in teachers"
              :key="item.id"
              :label="`${item.realName}（${item.username}）`"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
