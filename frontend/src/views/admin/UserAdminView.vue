<template>
  <MainLayout>
    <PageHeader kicker="// 用户与权限" title="用户与权限" subtitle="借用人、器材管理员和管理员使用同一个登录入口。">
      <button class="btn filled" type="button" @click="openCreate">新建账号</button>
    </PageHeader>
    <section class="card">
      <div class="md-table-wrap">
        <table class="tbl tbl-stack">
          <thead>
            <tr>
              <th scope="col">用户名</th>
              <th scope="col">姓名</th>
              <th scope="col">角色</th>
              <th scope="col">电话</th>
              <th scope="col">状态</th>
              <th scope="col">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td data-label="用户名" class="mono">{{ row.username }}</td>
              <td data-label="姓名" class="nm">{{ row.displayName }}</td>
              <td data-label="角色">{{ roleLabel[row.role] }}</td>
              <td data-label="电话" class="mono">{{ row.phone }}</td>
              <td data-label="状态">{{ row.enabled ? '启用' : '停用' }}</td>
              <td data-label="操作" class="tbl-act"><button class="btn tonal sm" type="button" @click="openEdit(row)">编辑</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
    <MdDialog v-model:open="dialogOpen" :title="editing ? '编辑账号' : '新建账号'">
      <MdField v-model="form.username" label="用户名" :disabled="editing" />
      <MdField v-model="form.password" :label="editing ? '新密码（留空则不修改）' : '密码'" type="password" />
      <MdField v-model="form.displayName" label="姓名" />
      <MdField v-model="form.phone" label="电话" />
      <MdSelect v-model="form.role" label="角色" :options="roleOptions" />
      <label v-if="editing" class="md-switch">
        <input v-model="form.enabled" type="checkbox" />
        <span class="md-switch__track" aria-hidden="true" />
        <span>{{ form.enabled ? '启用' : '停用' }}</span>
      </label>
      <template #actions>
        <button class="btn text" type="button" @click="dialogOpen = false">取消</button>
        <button class="btn filled" type="button" @click="save">保存</button>
      </template>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../../api/http'
import MainLayout from '../../layouts/MainLayout.vue'
import MdDialog from '../../components/ui/MdDialog.vue'
import PageHeader from '../../components/ui/PageHeader.vue'
import MdField from '../../components/ui/MdField.vue'
import MdSelect from '../../components/ui/MdSelect.vue'
import { roleLabel } from '../../utils/labels'

const roleOptions = [
  { value: 'BORROWER', label: '借用人' },
  { value: 'STAFF', label: '器材管理员' },
  { value: 'ADMIN', label: '管理员' }
]

const rows = ref([])
const dialogOpen = ref(false)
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
  dialogOpen.value = true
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
  dialogOpen.value = true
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
  dialogOpen.value = false
  await load()
}

onMounted(load)
</script>
