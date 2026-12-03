<template>
  <MainLayout>
    <PageHeader kicker="// 扫码归还" title="扫码归还" subtitle="再次扫描同一件器材的二维码，核对配件。数量不符或器材损坏时要登记说明。">
      <InfoBar :items="[{ label: '待归还 // WAITING', value: `${queue.length} 件` }]" />
    </PageHeader>
    <div class="split">
      <section class="stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <section class="card stack">
            <h2 class="mono">{{ previewData.requestNo }}</h2>
            <h3 style="margin: 0">{{ previewData.gear.name }}</h3>
            <p>
              借用人 {{ previewData.borrowerName }} ·
              <StatusChip :status="previewData.requestStatus" />
            </p>
            <DateBlock :date="previewData.dueAt" role="应还" :variant="previewData.requestStatus === 'OVERDUE' ? 'crim' : 'ink'" size="sm" />
            <p class="xs muted">
              应还 <DateText :value="previewData.dueAt" with-time />
              <template v-if="previewData.requestStatus === 'OVERDUE' && lateDays"> · 逾期 {{ lateDays }} 天</template>
            </p>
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
            <button class="btn filled lg" type="button" :disabled="loading" @click="submit">
              {{ loading ? '正在提交' : '确认归还' }}
            </button>
          </section>
        </template>
      </section>
      <section class="card stack">
        <h2>待归还</h2>
        <table class="tbl tbl-stack">
          <thead>
            <tr>
              <th scope="col">单号</th>
              <th scope="col">借用人</th>
              <th scope="col">状态</th>
              <th scope="col">器材</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in queue" :key="row.id" :class="{ warn: row.status === 'OVERDUE' }">
              <td data-label="单号"><button class="btn text" type="button" @click="useRequest(row)">{{ row.requestNo }}</button></td>
              <td data-label="借用人">{{ row.borrowerName }}</td>
              <td data-label="状态"><StatusChip :status="row.status" /></td>
              <td data-label="器材">{{ row.gearName }}</td>
            </tr>
          </tbody>
        </table>
        <p v-if="!queue.length" class="muted">没有待归还器材</p>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import AccessoryCheckList from '../components/AccessoryCheckList.vue'
import QrScanBox from '../components/QrScanBox.vue'
import DateBlock from '../components/ui/DateBlock.vue'
import DateText from '../components/ui/DateText.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import MdField from '../components/ui/MdField.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { overdueDayCount } from '../utils/date'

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
const lateDays = computed(() => overdueDayCount(previewData.value?.dueAt))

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
