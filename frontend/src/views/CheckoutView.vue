<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>扫码领用</h1>
        <p>扫描器材二维码，核对镜头、电池、存储卡的实点数量，然后确认领用。</p>
      </div>
    </div>
    <div class="split">
      <section class="panel stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <h3>{{ previewData.requestNo }} · {{ previewData.gear.name }}</h3>
          <p>借用人 {{ previewData.borrowerName }} · 用途 {{ previewData.purpose }}</p>
          <p>应还 {{ formatDateTime(previewData.dueAt) }}</p>
          <AccessoryCheckList :rows="checks" />
          <el-input v-model="note" placeholder="备注，可空" />
          <el-button type="primary" :loading="loading" @click="submit">确认领用</el-button>
        </template>
      </section>
      <section class="panel">
        <h3>待领用申请</h3>
        <el-table :data="queue" size="small" @row-click="useRequest">
          <el-table-column prop="requestNo" label="单号" width="140" />
          <el-table-column prop="borrowerName" label="借用人" width="90" />
          <el-table-column prop="gearName" label="器材" />
        </el-table>
        <p class="muted">点一条记录会填入该器材的二维码内容，仍需识别并核对配件。</p>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import QrScanBox from '../components/QrScanBox.vue'
import AccessoryCheckList from '../components/AccessoryCheckList.vue'
import { formatDateTime } from '../utils/format'

const route = useRoute()
const router = useRouter()
const payload = ref('')
const previewData = ref(null)
const checks = ref([])
const note = ref('')
const loading = ref(false)
const queue = ref([])

async function loadQueue() {
  const { data } = await http.get('/borrow-requests')
  queue.value = data.filter((item) => item.status === 'APPROVED')
  const requestId = route.query.requestId
  if (requestId) {
    const found = queue.value.find((item) => String(item.id) === String(requestId))
    if (found) await useRequest(found)
  }
}

async function useRequest(row) {
  payload.value = row.qrPayload
  await preview()
}

async function preview() {
  const { data } = await http.post('/checkout/preview', { payload: payload.value })
  previewData.value = data
  checks.value = data.gear.accessories.map((item) => ({
    ...item,
    actualQuantity: item.expectedQuantity
  }))
}

async function submit() {
  loading.value = true
  try {
    const { data } = await http.post('/checkout', {
      payload: payload.value,
      requestId: previewData.value.requestId,
      note: note.value,
      accessories: checks.value.map((item) => ({
        accessoryId: item.id,
        actualQuantity: item.actualQuantity
      }))
    })
    router.push(`/requests/${data.id}`)
  } catch {
    /* shown */
  } finally {
    loading.value = false
  }
}

onMounted(loadQueue)
</script>
