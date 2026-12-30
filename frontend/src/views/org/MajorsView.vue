<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { createMajor, deleteMajor, listMajors, updateMajor } from '@/api/org'
import { useAuthStore } from '@/stores/auth'
import type { Major } from '@/types/models'

const auth = useAuthStore()
const isAdmin = computed(() => ['SUPER_ADMIN', 'EDU_ADMIN'].includes(auth.role))

const rows = ref<Major[]>([])
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    rows.value = await listMajors()
  } catch {
    // 错误提示已由请求拦截器统一处理
  } finally {
    loading.value = false
  }
}

const dialogVisible = ref(false)
const editingId = ref<number | null>(null)
const saving = ref(false)
const form = reactive({ code: '', name: '' })

function openCreate() {
  editingId.value = null
  form.code = ''
  form.name = ''
  dialogVisible.value = true
}

function openEdit(row: Major) {
  editingId.value = row.id
  form.code = row.code
  form.name = row.name
  dialogVisible.value = true
}

async function save() {
  if (!form.code.trim() || !form.name.trim()) {
    ElMessage.warning('请填写专业代码和专业名称')
    return
  }
  saving.value = true
  try {
    const payload = { code: form.code.trim(), name: form.name.trim() }
    if (editingId.value) {
      await updateMajor(editingId.value, payload)
    } else {
      await createMajor(payload)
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

async function remove(row: Major) {
  try {
    await ElMessageBox.confirm(`确定删除专业「${row.name}」吗？`, '删除确认', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteMajor(row.id)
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
        <h2>专业管理</h2>
        <p class="page-desc">共 {{ rows.length }} 个专业{{ isAdmin ? '，可新增、编辑、删除' : '' }}</p>
      </div>
      <el-button v-if="isAdmin" type="primary" @click="openCreate">新建专业</el-button>
    </div>
    <el-table :data="rows" v-loading="loading" stripe>
      <el-table-column prop="id" label="编号" width="90" />
      <el-table-column prop="code" label="专业代码" width="180" />
      <el-table-column prop="name" label="专业名称" />
      <el-table-column v-if="isAdmin" label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑专业' : '新建专业'"
      width="min(460px, 92vw)"
      destroy-on-close
    >
      <el-form label-width="84px">
        <el-form-item label="专业代码" required>
          <el-input v-model="form.code" placeholder="如：CS" maxlength="32" />
        </el-form-item>
        <el-form-item label="专业名称" required>
          <el-input v-model="form.name" placeholder="如：计算机科学与技术" maxlength="64" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
