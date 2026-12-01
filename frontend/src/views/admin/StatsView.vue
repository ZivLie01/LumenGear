<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>基础统计</h1>
        <p>只统计借还闭环里已经发生的数量。</p>
      </div>
    </div>
    <div v-if="stats" class="stat-grid">
      <div class="stat"><span>器材总数</span><b>{{ stats.gearTotal }}</b></div>
      <div class="stat"><span>借出中</span><b>{{ stats.activeLoans }}</b></div>
      <div class="stat"><span>逾期未还</span><b>{{ stats.overdueLoans }}</b></div>
      <div class="stat"><span>待审核</span><b>{{ stats.pendingApprovals }}</b></div>
      <div class="stat"><span>未确认提醒</span><b>{{ stats.openReminders }}</b></div>
      <div class="stat"><span>损坏记录</span><b>{{ stats.damageTotal }}</b></div>
      <div class="stat"><span>在库</span><b>{{ stats.gearByStatus.AVAILABLE || 0 }}</b></div>
      <div class="stat"><span>损坏待修</span><b>{{ stats.gearByStatus.DAMAGED || 0 }}</b></div>
    </div>
    <div v-if="stats" class="split">
      <section class="panel">
        <h3>器材状态</h3>
        <el-table :data="gearRows" size="small">
          <el-table-column label="状态">
            <template #default="{ row }">{{ gearStatusLabel[row.status] }}</template>
          </el-table-column>
          <el-table-column prop="count" label="数量" width="100" />
        </el-table>
      </section>
      <section class="panel">
        <h3>借用状态</h3>
        <el-table :data="requestRows" size="small">
          <el-table-column label="状态">
            <template #default="{ row }">{{ requestStatusLabel[row.status] }}</template>
          </el-table-column>
          <el-table-column prop="count" label="数量" width="100" />
        </el-table>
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
