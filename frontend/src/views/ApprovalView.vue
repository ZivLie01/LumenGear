<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>待审核</h1>
        <p>通过后器材变为已预约，等待扫码领用。</p>
      </div>
    </div>
    <section class="panel">
      <el-table :data="rows">
        <el-table-column prop="requestNo" label="单号" width="160" />
        <el-table-column prop="borrowerName" label="借用人" width="100" />
        <el-table-column prop="gearName" label="器材" />
        <el-table-column prop="purpose" label="用途" />
        <el-table-column label="预计归还" width="160">
          <template #default="{ row }">{{ formatDateTime(row.expectedReturnAt) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="approve(row)">通过</el-button>
            <el-button link @click="openReject(row)">驳回</el-button>
            <el-button link @click="$router.push(`/requests/${row.id}`)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!rows.length" description="没有待审核申请" />
    </section>
    <el-dialog v-model="rejectOpen" title="驳回申请" width="420px">
      <el-input v-model="reason" type="textarea" :rows="3" placeholder="填写驳回原因" />
      <template #footer>
        <el-button @click="rejectOpen = false">取消</el-button>
        <el-button type="primary" @click="reject">确认驳回</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import { formatDateTime } from '../utils/format'

const rows = ref([])
const rejectOpen = ref(false)
const reason = ref('')
const current = ref(null)

async function load() {
  const { data } = await http.get('/borrow-requests')
  rows.value = data.filter((item) => item.status === 'PENDING')
}

async function approve(row) {
  await http.post(`/borrow-requests/${row.id}/approve`)
  await load()
}

function openReject(row) {
  current.value = row
  reason.value = ''
  rejectOpen.value = true
}

async function reject() {
  await http.post(`/borrow-requests/${current.value.id}/reject`, { reason: reason.value })
  rejectOpen.value = false
  await load()
}

onMounted(load)
</script>
