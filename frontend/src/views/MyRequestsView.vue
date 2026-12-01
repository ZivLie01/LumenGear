<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>{{ auth.role === 'BORROWER' ? '我的借用' : '借用记录' }}</h1>
        <p>从申请到归还的状态都留在同一条记录上。</p>
      </div>
    </div>
    <section class="panel">
      <el-table :data="rows" @row-click="open">
        <el-table-column prop="requestNo" label="单号" width="160" />
        <el-table-column prop="assetCode" label="编号" width="130" />
        <el-table-column prop="gearName" label="器材" />
        <el-table-column v-if="auth.role !== 'BORROWER'" prop="borrowerName" label="借用人" width="100" />
        <el-table-column label="预计归还" width="160">
          <template #default="{ row }">{{ formatDateTime(row.expectedReturnAt) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><StatusTag :value="row.status" /></template>
        </el-table-column>
      </el-table>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
import { useAuthStore } from '../stores/auth'
import { formatDateTime } from '../utils/format'

const auth = useAuthStore()
const router = useRouter()
const rows = ref([])

onMounted(async () => {
  const { data } = await http.get('/borrow-requests')
  rows.value = data
})

function open(row) {
  router.push(`/requests/${row.id}`)
}
</script>
