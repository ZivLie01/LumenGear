<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>逾期提醒</h1>
        <p>超过应还时间仍未归还的借用，会在这里留下提醒。系统每分钟自动检查，也可以立即检查。</p>
      </div>
      <el-button v-if="auth.role !== 'BORROWER'" type="primary" :loading="scanning" @click="scan">立即检查逾期</el-button>
    </div>
    <section class="panel">
      <el-table :data="rows">
        <el-table-column prop="requestNo" label="单号" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/requests/${row.requestId}`)">{{ row.requestNo }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="borrowerName" label="借用人" width="100" />
        <el-table-column prop="gearName" label="器材" width="180" />
        <el-table-column prop="message" label="提醒" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">{{ reminderStatusLabel[row.status] }}</template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="row.status === 'OPEN' && (auth.role === 'BORROWER' || auth.role === 'STAFF')" link type="primary" @click="ack(row)">确认</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!rows.length" description="目前没有逾期提醒" />
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import { useAuthStore } from '../stores/auth'
import { reminderStatusLabel } from '../utils/labels'

const auth = useAuthStore()
const rows = ref([])
const scanning = ref(false)

async function load() {
  const { data } = await http.get('/overdue-reminders')
  rows.value = data
}

async function scan() {
  scanning.value = true
  try {
    const { data } = await http.post('/overdue-reminders/scan')
    ElMessage.success(data.created ? `新生成 ${data.created} 条提醒` : '没有新的逾期借用')
    await load()
  } finally {
    scanning.value = false
  }
}

async function ack(row) {
  await http.post(`/overdue-reminders/${row.id}/acknowledge`)
  await load()
}

onMounted(load)
</script>
