<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>基础统计</h1>
        <p>只统计借还闭环里已经发生的数量。</p>
      </div>
    </header>
    <div v-if="stats" class="md-stats">
      <div class="md-stat"><span>器材总数</span><b>{{ stats.gearTotal }}</b></div>
      <div class="md-stat"><span>借出中</span><b>{{ stats.activeLoans }}</b></div>
      <div class="md-stat"><span>逾期未还</span><b>{{ stats.overdueLoans }}</b></div>
      <div class="md-stat"><span>待审核</span><b>{{ stats.pendingApprovals }}</b></div>
      <div class="md-stat"><span>未确认提醒</span><b>{{ stats.openReminders }}</b></div>
      <div class="md-stat"><span>损坏记录</span><b>{{ stats.damageTotal }}</b></div>
      <div class="md-stat"><span>在库</span><b>{{ stats.gearByStatus.AVAILABLE || 0 }}</b></div>
      <div class="md-stat"><span>损坏待修</span><b>{{ stats.gearByStatus.DAMAGED || 0 }}</b></div>
    </div>
    <div v-if="stats" class="md-split">
      <section class="md-pane">
        <h2>器材状态</h2>
        <table class="md-table">
          <thead>
            <tr>
              <th scope="col">状态</th>
              <th scope="col">数量</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in gearRows" :key="row.status">
              <td>{{ gearStatusLabel[row.status] }}</td>
              <td>{{ row.count }}</td>
            </tr>
          </tbody>
        </table>
      </section>
      <section class="md-pane">
        <h2>借用状态</h2>
        <table class="md-table">
          <thead>
            <tr>
              <th scope="col">状态</th>
              <th scope="col">数量</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in requestRows" :key="row.status">
              <td>{{ requestStatusLabel[row.status] }}</td>
              <td>{{ row.count }}</td>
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
import MainLayout from '../../layouts/MainLayout.vue'
import { gearStatusLabel, requestStatusLabel } from '../../utils/labels'

const stats = ref(null)

const gearRows = computed(() => Object.entries(stats.value?.gearByStatus || {}).map(([status, count]) => ({ status, count })))
const requestRows = computed(() => Object.entries(stats.value?.requestByStatus || {}).map(([status, count]) => ({ status, count })))

onMounted(async () => {
  const { data } = await http.get('/stats/overview')
  stats.value = data
})
</script>
