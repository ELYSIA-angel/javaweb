<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { createCourse, deleteCourse, listCourses, updateCourse } from '@/api/curriculum'
import { useAuthStore } from '@/stores/auth'
import type { Course } from '@/types/models'

const auth = useAuthStore()
const isAdmin = computed(() => ['SUPER_ADMIN', 'EDU_ADMIN'].includes(auth.role))

const rows = ref<Course[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = await listCourses()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const form = reactive({
  code: '',
  name: '',
  credits: 3,
  description: ''
})

function openCreate() {
  editingId.value = null
  form.code = ''
  form.name = ''
  form.credits = 3
  form.description = ''
  dialogVisible.value = true
}

function openEdit(row: Course) {
  editingId.value = row.id
  form.code = row.code
  form.name = row.name
  form.credits = Number(row.credits)
  form.description = row.description || ''
  dialogVisible.value = true
}

async function save() {
  if (!form.code.trim() || !form.name.trim()) {
    ElMessage.warning('请填写课程代码和课程名称')
    return
  }
  saving.value = true
  try {
    const payload = {
      code: form.code.trim(),
      name: form.name.trim(),
      credits: form.credits,
      description: form.description.trim() || undefined
    }
    if (editingId.value) {
      await updateCourse(editingId.value, payload)
    } else {
      await createCourse(payload)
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

async function remove(row: Course) {
  try {
    await ElMessageBox.confirm(`确定删除课程「${row.name}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteCourse(row.id)
    ElMessage.success('已删除')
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
        <h2>课程管理</h2>
        <p class="page-desc">共 {{ rows.length }} 门课程{{ isAdmin ? '，可新增、编辑、删除' : '' }}</p>
      </div>
      <el-button v-if="isAdmin" type="primary" @click="openCreate">新建课程</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="id" label="编号" width="90" />
      <el-table-column prop="code" label="课程代码" width="130" />
      <el-table-column prop="name" label="课程名称" width="200" />
      <el-table-column prop="credits" label="学分" width="100" />
      <el-table-column prop="description" label="课程简介" show-overflow-tooltip />
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑课程' : '新建课程'"
      width="min(520px, 92vw)"
      destroy-on-close
    >
      <el-form label-width="84px">
        <el-form-item label="课程代码" required>
          <el-input v-model="form.code" placeholder="如：CS109" maxlength="32" />
        </el-form-item>
        <el-form-item label="课程名称" required>
          <el-input v-model="form.name" placeholder="如：编译原理" maxlength="128" />
        </el-form-item>
        <el-form-item label="学分">
          <el-input-number v-model="form.credits" :min="0" :max="99.5" :step="0.5" style="width: 100%" />
        </el-form-item>
        <el-form-item label="课程简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="可选" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
