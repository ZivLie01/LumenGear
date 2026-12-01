<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>扫码归还</h1>
        <p>再次扫描同一件器材的二维码，核对配件。数量不符或器材损坏时要登记说明。</p>
      </div>
    </div>
    <div class="split">
      <section class="panel stack">
        <QrScanBox v-model="payload" @recognize="preview" />
        <template v-if="previewData">
          <h3>{{ previewData.requestNo }} · {{ previewData.gear.name }}</h3>
          <p>借用人 {{ previewData.borrowerName }} · 当前 {{ previewData.requestStatus === 'OVERDUE' ? '已逾期' : '借出中' }}</p>
          <p>应还 {{ formatDateTime(previewData.dueAt) }}</p>
          <AccessoryCheckList :rows="checks" />
          <el-form label-position="top">
            <el-form-item label="器材状况">
              <el-radio-group v-model="condition">
                <el-radio value="GOOD">完好</el-radio>
                <el-radio value="DAMAGED">损坏</el-radio>
              </el-radio-group>
            </el-form-item>
            <template v-if="needDamage">
              <el-form-item label="损坏程度">
                <el-radio-group v-model="severity">
                  <el-radio value="MINOR">轻微</el-radio>
                  <el-radio value="MAJOR">严重</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="损坏说明">
                <el-input v-model="damageDescription" type="textarea" :rows="3" placeholder="例如：机身划痕，存储卡少 1 张" />
              </el-form-item>
            </template>
            <el-input v-model="note" placeholder="备注，可空" />
          </el-form>
          <el-button type="primary" :loading="loading" @click="submit">确认归还</el-button>
        </template>
      </section>
      <section class="panel">
        <h3>待归还</h3>
        <el-table :data="queue" size="small" @row-click="useRequest">
          <el-table-column prop="requestNo" label="单号" width="140" />
          <el-table-column prop="borrowerName" label="借用人" width="90" />
          <el-table-column label="状态" width="90">
            <template #default="{ row }"><StatusTag :value="row.status" /></template>
          </el-table-column>
          <el-table-column prop="gearName" label="器材" />
        </el-table>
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
