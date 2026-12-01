<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>用户与权限</h1>
        <p>借用人、器材管理员和管理员使用同一个登录入口。</p>
      </div>
      <el-button type="primary" @click="openCreate">新建账号</el-button>
    </div>
    <section class="panel">
      <el-table :data="rows">
        <el-table-column prop="username" label="用户名" width="140" />
        <el-table-column prop="displayName" label="姓名" width="120" />
        <el-table-column label="角色" width="120">
          <template #default="{ row }">{{ roleLabel[row.role] }}</template>
        </el-table-column>
        <el-table-column prop="phone" label="电话" width="140" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">{{ row.enabled ? '启用' : '停用' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>
    <el-dialog v-model="open" :title="editing ? '编辑账号' : '新建账号'" width="460px">
      <el-form label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="editing" />
        </el-form-item>
        <el-form-item :label="editing ? '新密码（留空则不修改）' : '密码'">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.displayName" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="借用人" value="BORROWER" />
            <el-option label="器材管理员" value="STAFF" />
            <el-option label="管理员" value="ADMIN" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="editing" label="状态">
          <el-switch v-model="form.enabled" active-text="启用" inactive-text="停用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../../api/http'
import MainLayout from '../../layouts/MainLayout.vue'
import { roleLabel } from '../../utils/labels'

const rows = ref([])
const open = ref(false)
const editing = ref(false)
const currentId = ref(null)
const form = reactive({
  username: '',
  password: '',
  displayName: '',
  phone: '',
  role: 'BORROWER',
  enabled: true
})

async function load() {
  const { data } = await http.get('/users')
  rows.value = data
}

function openCreate() {
  editing.value = false
  currentId.value = null
  Object.assign(form, { username: '', password: '', displayName: '', phone: '', role: 'BORROWER', enabled: true })
  open.value = true
}

function openEdit(row) {
  editing.value = true
  currentId.value = row.id
  Object.assign(form, {
    username: row.username,
    password: '',
    displayName: row.displayName,
    phone: row.phone || '',
    role: row.role,
    enabled: row.enabled
  })
  open.value = true
}

async function save() {
  if (editing.value) {
    await http.put(`/users/${currentId.value}`, {
      displayName: form.displayName,
      phone: form.phone,
      role: form.role,
      enabled: form.enabled,
      password: form.password || null
    })
  } else {
    await http.post('/users', {
      username: form.username,
      password: form.password,
      displayName: form.displayName,
      phone: form.phone,
      role: form.role
    })
  }
  open.value = false
  await load()
}

onMounted(load)
</script>
