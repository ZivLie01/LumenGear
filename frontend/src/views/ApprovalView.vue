<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>待审核</h1>
        <p>通过后器材变为已预约，等待扫码领用。</p>
      </div>
    </header>
    <section class="md-pane">
      <div class="md-table-wrap">
        <table class="md-table">
          <thead>
            <tr>
              <th scope="col">单号</th>
              <th scope="col">借用人</th>
              <th scope="col">器材</th>
              <th scope="col">用途</th>
              <th scope="col">预计归还</th>
              <th scope="col">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td>{{ row.requestNo }}</td>
              <td>{{ row.borrowerName }}</td>
              <td>{{ row.gearName }}</td>
              <td>{{ row.purpose }}</td>
              <td>{{ formatDateTime(row.expectedReturnAt) }}</td>
              <td>
                <div class="md-actions">
                  <button class="md-btn" type="button" @click="approve(row)">通过</button>
                  <button class="md-btn" type="button" @click="openReject(row)">驳回</button>
                  <button class="md-btn" type="button" @click="$router.push(`/requests/${row.id}`)">详情</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      <p v-if="!rows.length" class="muted">没有待审核申请</p>
    </section>
    <MdDialog v-model:open="rejectOpen" title="驳回申请">
      <MdField v-model="reason" label="驳回原因" multiline :rows="3" placeholder="填写驳回原因" />
      <template #actions>
        <button class="md-btn" type="button" @click="rejectOpen = false">取消</button>
        <button class="md-btn md-btn--filled" type="button" @click="reject">确认驳回</button>
      </template>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import MdDialog from '../components/ui/MdDialog.vue'
import MdField from '../components/ui/MdField.vue'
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
