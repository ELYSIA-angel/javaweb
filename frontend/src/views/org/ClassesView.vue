<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { createClass, deleteClass, listClasses, listMajors, updateClass } from '@/api/org'
import { useAuthStore } from '@/stores/auth'
import type { ClassGroup, Major } from '@/types/models'

const auth = useAuthStore()
const isAdmin = computed(() => ['SUPER_ADMIN', 'EDU_ADMIN'].includes(auth.role))

const rows = ref<ClassGroup[]>([])
const majors = ref<Major[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = await listClasses()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

async function loadMajors() {
  try {
    majors.value = await listMajors()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const form = reactive({
  name: '',
  grade: 2023,
  majorId: undefined as number | undefined
})

function openCreate() {
  editingId.value = null
  form.name = ''
  form.grade = new Date().getFullYear()
  form.majorId = undefined
  dialogVisible.value = true
}

function openEdit(row: ClassGroup) {
  editingId.value = row.id
  form.name = row.name
  form.grade = row.grade
  form.majorId = row.majorId
  dialogVisible.value = true
}

async function save() {
  if (!form.name.trim()) {
    ElMessage.warning('请填写班级名称')
    return
  }
  if (!form.majorId) {
    ElMessage.warning('请选择所属专业')
    return
  }
  saving.value = true
  try {
    const payload = { name: form.name.trim(), grade: form.grade, majorId: form.majorId }
    if (editingId.value) {
      await updateClass(editingId.value, payload)
    } else {
      await createClass(payload)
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

async function remove(row: ClassGroup) {
  try {
    await ElMessageBox.confirm(`确定删除班级「${row.name}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteClass(row.id)
    ElMessage.success('已删除')
    await load()
  } catch {
    // 错误提示已由请求拦截器统一处理
  }
}

onMounted(() => {
  load()
  if (isAdmin.value) {
    loadMajors()
  }
})
</script>

<template>
  <div class="page-card">
    <div class="page-header">
      <div>
        <h2>班级管理</h2>
        <p class="page-desc">共 {{ rows.length }} 个行政班级{{ isAdmin ? '，可新增、编辑、删除' : '' }}</p>
      </div>
      <el-button v-if="isAdmin" type="primary" @click="openCreate">新建班级</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="id" label="编号" width="90" />
      <el-table-column prop="name" label="班级名称" />
      <el-table-column prop="grade" label="年级" width="120" />
      <el-table-column prop="majorName" label="所属专业" />
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑班级' : '新建班级'"
      width="min(480px, 92vw)"
      destroy-on-close
    >
      <el-form label-width="84px">
        <el-form-item label="班级名称" required>
          <el-input v-model="form.name" placeholder="如：计科2303" maxlength="64" />
        </el-form-item>
        <el-form-item label="年级" required>
          <el-input-number v-model="form.grade" :min="2000" :max="2100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="所属专业" required>
          <el-select v-model="form.majorId" placeholder="请选择专业" style="width: 100%">
            <el-option v-for="item in majors" :key="item.id" :label="`${item.name}（${item.code}）`" :value="item.id" />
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
