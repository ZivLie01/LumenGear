<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>{{ auth.role === 'BORROWER' ? '我的借用' : '借用记录' }}</h1>
        <p>从申请到归还的状态都留在同一条记录上。</p>
      </div>
    </header>
    <section class="md-pane">
      <div class="md-table-wrap">
        <table class="md-table">
          <thead>
            <tr>
              <th scope="col">单号</th>
              <th scope="col">编号</th>
              <th scope="col">器材</th>
              <th v-if="auth.role !== 'BORROWER'" scope="col">借用人</th>
              <th scope="col">预计归还</th>
              <th scope="col">状态</th>
              <th scope="col">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.requestNo }}</td>
              <td>{{ row.assetCode }}</td>
              <td>{{ row.gearName }}</td>
              <td v-if="auth.role !== 'BORROWER'">{{ row.borrowerName }}</td>
              <td>{{ formatDateTime(row.expectedReturnAt) }}</td>
              <td><StatusTag :value="row.status" /></td>
              <td><button class="md-btn md-btn--text" type="button" @click="$router.push(`/requests/${row.id}`)">查看</button></td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-if="!rows.length" class="muted">还没有借用记录</p>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
import { useAuthStore } from '../stores/auth'
import { formatDateTime } from '../utils/format'

const auth = useAuthStore()
const rows = ref([])

onMounted(async () => {
  const { data } = await http.get('/borrow-requests')
  rows.value = data
})
</script>
