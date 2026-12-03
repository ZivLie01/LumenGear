<template>
  <MainLayout>
    <PageHeader
      kicker="// 借用记录"
      :title="auth.role === 'BORROWER' ? '我的借还记录' : '借用记录'"
      subtitle="从申请到归还的状态都留在同一条记录上。"
    />
    <div v-if="rows.length" class="stats-grid">
      <StatCard k="// 借用中" :value="count('CHECKED_OUT', 'OVERDUE')" unit="件" variant="ink" />
      <StatCard k="// 已逾期" :value="count('OVERDUE')" unit="件" :variant="count('OVERDUE') ? 'crim' : ''" />
      <StatCard k="// 待审核" :value="count('PENDING')" unit="件" :corner="count('PENDING') > 0" />
      <StatCard k="// 已归还" :value="count('RETURNED')" unit="件" />
    </div>
    <section class="card">
      <table class="tbl tbl-stack">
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
          <tr v-for="row in rows" :key="row.id" :class="{ warn: row.status === 'OVERDUE' }">
            <td data-label="单号" class="mono">{{ row.requestNo }}</td>
            <td data-label="编号" class="mono">{{ row.assetCode }}</td>
            <td data-label="器材" class="nm">{{ row.gearName }}</td>
            <td v-if="auth.role !== 'BORROWER'" data-label="借用人">{{ row.borrowerName }}</td>
            <td data-label="预计归还">
              <DateText :value="row.expectedReturnAt" with-time />
              <div v-if="row.status === 'OVERDUE' && overdueDayCount(row.expectedReturnAt)" class="xs">逾期 {{ overdueDayCount(row.expectedReturnAt) }} 天</div>
            </td>
            <td data-label="状态"><StatusChip :status="row.status" /></td>
            <td data-label="操作" class="tbl-act"><button class="btn text" type="button" @click="$router.push(`/requests/${row.id}`)">查看</button></td>
          </tr>
        </tbody>
      </table>
      <p v-if="!rows.length" class="muted">还没有借用记录</p>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import DateText from '../components/ui/DateText.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import StatCard from '../components/ui/StatCard.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { useAuthStore } from '../stores/auth'
import { overdueDayCount } from '../utils/date'

const auth = useAuthStore()
const rows = ref([])

function count(...statuses) {
  return rows.value.filter((item) => statuses.includes(item.status)).length
}

onMounted(async () => {
  const { data } = await http.get('/borrow-requests')
  rows.value = data
})
</script>
