<template>
  <MainLayout>
    <PageHeader kicker="// 审批" title="待审核" subtitle="通过后器材变为已预约，等待扫码领用。">
      <InfoBar :items="[{ label: '待办 // TODO', value: `${rows.length} 项`, signal: rows.length > 0 }]" />
    </PageHeader>
    <section class="card">
      <table class="tbl tbl-stack">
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
            <td data-label="单号" class="mono">{{ row.requestNo }}</td>
            <td data-label="借用人" class="nm">{{ row.borrowerName }}</td>
            <td data-label="器材">{{ row.gearName }}</td>
            <td data-label="用途">{{ row.purpose }}</td>
            <td data-label="预计归还"><DateText :value="row.expectedReturnAt" with-time /></td>
            <td data-label="操作" class="tbl-act">
              <div class="row">
                <button class="btn filled sm" type="button" @click="approve(row)">通过</button>
                <button class="btn danger sm" type="button" @click="openReject(row)">驳回</button>
                <button class="btn text sm" type="button" @click="$router.push(`/requests/${row.id}`)">详情</button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
      <p v-if="!rows.length" class="muted">没有待审核申请</p>
    </section>
    <MdDialog v-model:open="rejectOpen" title="驳回申请">
      <MdField v-model="reason" label="驳回原因" multiline :rows="3" placeholder="填写驳回原因" />
      <template #actions>
        <button class="btn text" type="button" @click="rejectOpen = false">取消</button>
        <button class="btn danger" type="button" @click="reject">确认驳回</button>
      </template>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import DateText from '../components/ui/DateText.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import MdDialog from '../components/ui/MdDialog.vue'
import MdField from '../components/ui/MdField.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import MainLayout from '../layouts/MainLayout.vue'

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
