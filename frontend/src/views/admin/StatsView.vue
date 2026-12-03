<template>
  <MainLayout>
    <PageHeader kicker="// 管理概览" title="基础统计" subtitle="只统计借还闭环里已经发生的数量。">
      <template #subtitle>
        <DateText :value="today" /> {{ weekday(today) }} · 只统计借还闭环里已经发生的数量
      </template>
    </PageHeader>
    <div v-if="stats" class="stats-grid">
      <StatCard k="// 器材总数" :value="stats.gearTotal" unit="件" />
      <StatCard k="// 在库可借" :value="stats.gearByStatus.AVAILABLE || 0" unit="件" variant="teal" />
      <StatCard k="// 借出中" :value="stats.activeLoans" unit="件" variant="ink" />
      <StatCard k="// 待审核" :value="stats.pendingApprovals" unit="项" :corner="stats.pendingApprovals > 0" />
      <StatCard k="// 已逾期" :value="stats.overdueLoans" unit="件" :variant="stats.overdueLoans ? 'crim' : ''" />
      <StatCard k="// 未确认提醒" :value="stats.openReminders" unit="条" />
      <StatCard k="// 损坏记录" :value="stats.damageTotal" unit="条" />
      <StatCard k="// 损坏待修" :value="stats.gearByStatus.DAMAGED || 0" unit="件" />
    </div>
    <div v-if="stats" class="split">
      <section class="card">
        <h2>器材状态</h2>
        <table class="tbl">
          <thead>
            <tr>
              <th scope="col">状态</th>
              <th scope="col">数量</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in gearRows" :key="row.status">
              <td data-label="状态"><StatusChip kind="gear" :status="row.status" /></td>
              <td class="num" data-label="数量">{{ row.count }}</td>
            </tr>
          </tbody>
        </table>
      </section>
      <section class="card">
        <h2>借用状态</h2>
        <table class="tbl">
          <thead>
            <tr>
              <th scope="col">状态</th>
              <th scope="col">数量</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in requestRows" :key="row.status" :class="{ warn: row.status === 'OVERDUE' && row.count }">
              <td data-label="状态"><StatusChip :status="row.status" /></td>
              <td class="num" data-label="数量">{{ row.count }}</td>
            </tr>
          </tbody>
        </table>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import http from '../../api/http'
import DateText from '../../components/ui/DateText.vue'
import PageHeader from '../../components/ui/PageHeader.vue'
import StatCard from '../../components/ui/StatCard.vue'
import StatusChip from '../../components/ui/StatusChip.vue'
import MainLayout from '../../layouts/MainLayout.vue'
import { weekday } from '../../utils/date'

const stats = ref(null)
const today = new Date()

const gearRows = computed(() => Object.entries(stats.value?.gearByStatus || {}).map(([status, count]) => ({ status, count })))
const requestRows = computed(() => Object.entries(stats.value?.requestByStatus || {}).map(([status, count]) => ({ status, count })))

onMounted(async () => {
  const { data } = await http.get('/stats/overview')
  stats.value = data
})
</script>
