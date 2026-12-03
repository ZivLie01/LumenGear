<template>
  <MainLayout>
    <PageHeader kicker="// 扫码领用" title="扫码领用" subtitle="扫描器材二维码，核对镜头、电池、存储卡的实点数量，然后确认领用。">
      <InfoBar :items="[{ label: '待领用 // QUEUE', value: `${queue.length} 件` }]" />
    </PageHeader>
    <div class="split">
      <section class="stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <section class="card stack">
            <h2 class="mono">{{ previewData.requestNo }}</h2>
            <h3 style="margin: 0">{{ previewData.gear.name }}</h3>
            <p>借用人 {{ previewData.borrowerName }} · 用途 {{ previewData.purpose }}</p>
            <DateBlock :date="previewData.dueAt" role="应还" variant="ink" size="sm" />
            <p class="xs muted">应还 <DateText :value="previewData.dueAt" with-time /></p>
            <AccessoryCheckList :rows="checks" />
            <MdField v-model="note" label="备注" placeholder="可空" />
            <button class="btn filled lg" type="button" :disabled="loading" @click="submit">
              {{ loading ? '正在提交' : '确认领用' }}
            </button>
          </section>
        </template>
      </section>
      <section class="card stack">
        <h2>待领用申请</h2>
        <table class="tbl tbl-stack">
          <thead>
            <tr>
              <th scope="col">单号</th>
              <th scope="col">借用人</th>
              <th scope="col">器材</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in queue" :key="row.id">
              <td data-label="单号"><button class="btn text" type="button" @click="useRequest(row)">{{ row.requestNo }}</button></td>
              <td data-label="借用人">{{ row.borrowerName }}</td>
              <td data-label="器材">{{ row.gearName }}</td>
            </tr>
          </tbody>
        </table>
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
import AccessoryCheckList from '../components/AccessoryCheckList.vue'
import QrScanBox from '../components/QrScanBox.vue'
import DateBlock from '../components/ui/DateBlock.vue'
import DateText from '../components/ui/DateText.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import MdField from '../components/ui/MdField.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import MainLayout from '../layouts/MainLayout.vue'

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
