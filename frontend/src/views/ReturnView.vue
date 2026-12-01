<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>扫码归还</h1>
        <p>再次扫描同一件器材的二维码，核对配件。数量不符或器材损坏时要登记说明。</p>
      </div>
    </header>
    <div class="md-split">
      <section class="md-pane md-stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <h2>{{ previewData.requestNo }} · {{ previewData.gear.name }}</h2>
          <p>借用人 {{ previewData.borrowerName }} · 当前 {{ previewData.requestStatus === 'OVERDUE' ? '已逾期' : '借出中' }}</p>
          <p>应还 {{ formatDateTime(previewData.dueAt) }}</p>
          <AccessoryCheckList :rows="checks" />
          <fieldset class="md-choice">
            <legend>器材状况</legend>
            <label><input v-model="condition" type="radio" name="condition" value="GOOD" />完好</label>
            <label><input v-model="condition" type="radio" name="condition" value="DAMAGED" />损坏</label>
          </fieldset>
          <template v-if="needDamage">
            <fieldset class="md-choice">
              <legend>损坏程度</legend>
              <label><input v-model="severity" type="radio" name="severity" value="MINOR" />轻微</label>
              <label><input v-model="severity" type="radio" name="severity" value="MAJOR" />严重</label>
            </fieldset>
            <MdField v-model="damageDescription" label="损坏说明" multiline :rows="3" placeholder="例如：机身划痕，存储卡少 1 张" />
          </template>
          <MdField v-model="note" label="备注" placeholder="可空" />
          <button class="md-btn md-btn--filled" type="button" :disabled="loading" @click="submit">
            {{ loading ? '正在提交' : '确认归还' }}
          </button>
        </template>
      </section>
      <section class="md-pane md-stack">
        <h2>待归还</h2>
        <div class="md-table-wrap">
          <table class="md-table">
            <thead>
              <tr>
                <th scope="col">单号</th>
                <th scope="col">借用人</th>
                <th scope="col">状态</th>
                <th scope="col">器材</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in queue" :key="row.id">
                <td><button class="md-btn" type="button" @click="useRequest(row)">{{ row.requestNo }}</button></td>
                <td>{{ row.borrowerName }}</td>
                <td><StatusTag :value="row.status" /></td>
                <td>{{ row.gearName }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <p v-if="!queue.length" class="muted">没有待归还器材</p>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import QrScanBox from '../components/QrScanBox.vue'
import AccessoryCheckList from '../components/AccessoryCheckList.vue'
import StatusTag from '../components/StatusTag.vue'
import MdField from '../components/ui/MdField.vue'
import { formatDateTime } from '../utils/format'

const route = useRoute()
const router = useRouter()
const payload = ref('')
const previewData = ref(null)
const checks = ref([])
const note = ref('')
const condition = ref('GOOD')
const severity = ref('MINOR')
const damageDescription = ref('')
const loading = ref(false)
const queue = ref([])

const mismatched = computed(() => checks.value.some((item) => item.actualQuantity !== item.expectedQuantity))
const needDamage = computed(() => condition.value === 'DAMAGED' || mismatched.value)

async function loadQueue() {
  const { data } = await http.get('/borrow-requests')
  queue.value = data.filter((item) => item.status === 'CHECKED_OUT' || item.status === 'OVERDUE')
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
  const { data } = await http.post('/returns/preview', { payload: payload.value })
  previewData.value = data
  checks.value = data.gear.accessories.map((item) => ({
    ...item,
    actualQuantity: item.expectedQuantity
  }))
}

async function submit() {
  if (mismatched.value) condition.value = 'DAMAGED'
  loading.value = true
  try {
    const { data } = await http.post('/returns', {
      payload: payload.value,
      requestId: previewData.value.requestId,
      note: note.value,
      itemCondition: condition.value,
      damageDescription: needDamage.value ? damageDescription.value : null,
      damageSeverity: needDamage.value ? severity.value : null,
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
