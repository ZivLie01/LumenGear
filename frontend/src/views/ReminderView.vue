<template>
  <MainLayout>
    <PageHeader kicker="// 逾期提醒" title="逾期提醒" subtitle="超过应还时间仍未归还的借用，会在这里留下提醒。系统每分钟自动检查，也可以立即检查。">
      <button v-if="auth.role !== 'BORROWER'" class="btn filled" type="button" :disabled="scanning" @click="scan">
        {{ scanning ? '正在检查' : '立即检查逾期' }}
      </button>
    </PageHeader>
    <section class="card">
      <table class="tbl tbl-stack">
        <thead>
          <tr>
            <th scope="col">单号</th>
            <th scope="col">借用人</th>
            <th scope="col">器材</th>
            <th scope="col">提醒</th>
            <th scope="col">状态</th>
            <th scope="col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in rows" :key="row.id" :class="{ warn: row.status === 'OPEN' }">
            <td data-label="单号"><button class="btn text" type="button" @click="$router.push(`/requests/${row.requestId}`)">{{ row.requestNo }}</button></td>
            <td data-label="借用人">{{ row.borrowerName }}</td>
            <td data-label="器材">{{ row.gearName }}</td>
            <td data-label="提醒">{{ formatProseDates(row.message) }}</td>
            <td data-label="状态"><StatusChip kind="reminder" :status="row.status" /></td>
            <td data-label="操作" class="tbl-act">
              <button
                v-if="row.status === 'OPEN' && (auth.role === 'BORROWER' || auth.role === 'STAFF')"
                class="btn tonal sm"
                type="button"
                @click="ack(row)"
              >
                确认
              </button>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="!rows.length" class="muted">目前没有逾期提醒</p>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import PageHeader from '../components/ui/PageHeader.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { showMessage } from '../ui/snackbar'
import { useAuthStore } from '../stores/auth'
import { formatProseDates } from '../utils/date'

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
    showMessage(data.created ? `新生成 ${data.created} 条提醒` : '没有新的逾期借用')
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
