<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>扫码领用</h1>
        <p>扫描器材二维码，核对镜头、电池、存储卡的实点数量，然后确认领用。</p>
      </div>
    </header>
    <div class="md-split">
      <section class="md-pane md-stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <h2>{{ previewData.requestNo }} · {{ previewData.gear.name }}</h2>
          <p>借用人 {{ previewData.borrowerName }} · 用途 {{ previewData.purpose }}</p>
          <p>应还 {{ formatDateTime(previewData.dueAt) }}</p>
          <AccessoryCheckList :rows="checks" />
          <MdField v-model="note" label="备注" placeholder="可空" />
          <button class="md-btn md-btn--filled" type="button" :disabled="loading" @click="submit">
            {{ loading ? '正在提交' : '确认领用' }}
          </button>
        </template>
      </section>
      <section class="md-pane md-stack">
        <h2>待领用申请</h2>
        <div class="md-table-wrap">
          <table class="md-table">
            <thead>
              <tr>
                <th scope="col">单号</th>
                <th scope="col">借用人</th>
                <th scope="col">器材</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in queue" :key="row.id">
                <td><button class="md-btn" type="button" @click="useRequest(row)">{{ row.requestNo }}</button></td>
                <td>{{ row.borrowerName }}</td>
                <td>{{ row.gearName }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-if="!queue.length" class="muted">没有待领用申请</p>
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
import MdField from '../components/ui/MdField.vue'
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
