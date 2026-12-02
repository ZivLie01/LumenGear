<template>
  <MainLayout>
    <PageHeader kicker="// 借用详情" :title="detail?.requestNo || '借用记录'" :subtitle="detail ? `${detail.assetCode} · ${detail.gearName}` : ''">
      <template v-if="detail">
        <StatusChip :status="detail.status" />
        <button v-if="canCancel" class="btn tonal" type="button" @click="cancel">取消申请</button>
        <button v-if="canReview" class="btn filled" type="button" @click="approve">通过</button>
        <button v-if="canReview" class="btn danger" type="button" @click="rejectOpen = true">驳回</button>
        <button v-if="canCheckout" class="btn filled" type="button" @click="$router.push({ path: '/checkout', query: { requestId: detail.id } })">去领用</button>
        <button v-if="canReturn" class="btn filled" type="button" @click="$router.push({ path: '/return', query: { requestId: detail.id } })">去归还</button>
      </template>
    </PageHeader>
    <div v-if="detail" class="split">
      <section class="card stack">
        <InfoBar :items="[{ label: '借用人 // WHO', value: `${detail.borrowerName} ${detail.borrowerPhone || ''}`.trim(), numeric: false }]" />
        <p>用途：{{ detail.purpose }}</p>
        <div class="row" style="align-items: stretch">
          <DateBlock :date="detail.expectedCheckoutAt" role="借出" size="sm" />
          <span class="muted">→</span>
          <DateBlock :date="detail.expectedReturnAt" role="应还" :variant="detail.status === 'OVERDUE' ? 'crim' : 'ink'" size="sm" />
        </div>
        <p class="xs muted">
          预计领用 <DateText :value="detail.expectedCheckoutAt" with-time />
          · 预计归还 <DateText :value="detail.expectedReturnAt" with-time />
          <template v-if="detail.status === 'OVERDUE' && overdueDayCount(detail.expectedReturnAt)">
            · 逾期 {{ overdueDayCount(detail.expectedReturnAt) }} 天
          </template>
        </p>
        <p v-if="detail.rejectReason">驳回原因：{{ detail.rejectReason }}</p>
        <h2>配件核对</h2>
        <template v-if="detail.checkout">
          <p>领用 <DateText :value="detail.checkout.checkedOutAt" with-time /> · {{ detail.checkout.operatorName }} · 应还 <DateText :value="detail.checkout.dueAt" with-time /></p>
          <CheckTable :rows="detail.checkout.accessories" />
        </template>
        <template v-if="detail.returnRecord">
          <p>归还 <DateText :value="detail.returnRecord.returnedAt" with-time /> · {{ detail.returnRecord.operatorName }} · {{ conditionLabel[detail.returnRecord.itemCondition] }}</p>
          <CheckTable :rows="detail.returnRecord.accessories" />
        </template>
        <p v-if="!detail.checkout" class="muted">尚未领用。</p>
      </section>
      <section class="card">
        <h2>过程</h2>
        <ol class="timeline">
          <li>
            <span class="dt" />
            <div>
              <DateText :value="detail.createdAt" with-time />
              <div>提交申请</div>
            </div>
          </li>
          <li v-if="detail.reviewedAt">
            <span class="dt" />
            <div>
              <DateText :value="detail.reviewedAt" with-time />
              <div>{{ detail.status === 'REJECTED' ? '驳回' : '审核' }} · {{ detail.reviewerName }}</div>
            </div>
          </li>
          <li v-if="detail.checkout">
            <span class="dt" />
            <div>
              <DateText :value="detail.checkout.checkedOutAt" with-time />
              <div>扫码领用 · 配件{{ detail.checkout.accessoryComplete ? '一致' : '不符' }}</div>
            </div>
          </li>
          <li v-for="item in detail.reminders" :key="item.id">
            <span class="dt" />
            <div>
              <DateText :value="item.remindedAt" with-time />
              <div>{{ formatProseDates(item.message) }}</div>
            </div>
          </li>
          <li v-if="detail.returnRecord">
            <span class="dt" />
            <div>
              <DateText :value="detail.returnRecord.returnedAt" with-time />
              <div>扫码归还 · 配件{{ detail.returnRecord.accessoryComplete ? '一致' : '不符' }}</div>
            </div>
          </li>
          <li v-for="item in detail.damages" :key="item.id">
            <span class="dt" />
            <div>
              <DateText :value="item.createdAt" with-time />
              <div>损坏登记（{{ severityLabel[item.severity] }}）· {{ item.description }}</div>
            </div>
          </li>
        </ol>
      </section>
    </div>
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
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
import CheckTable from '../components/CheckTable.vue'
import DateBlock from '../components/ui/DateBlock.vue'
import DateText from '../components/ui/DateText.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import MdDialog from '../components/ui/MdDialog.vue'
import MdField from '../components/ui/MdField.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { useAuthStore } from '../stores/auth'
import { conditionLabel, severityLabel } from '../utils/labels'
import { formatProseDates, overdueDayCount } from '../utils/date'

const route = useRoute()
const auth = useAuthStore()
const detail = ref(null)
const rejectOpen = ref(false)
const reason = ref('')

const canCancel = computed(() => auth.role === 'BORROWER' && ['PENDING', 'APPROVED'].includes(detail.value?.status))
const canReview = computed(() => auth.role === 'STAFF' && detail.value?.status === 'PENDING')
const canCheckout = computed(() => auth.role === 'STAFF' && detail.value?.status === 'APPROVED')
const canReturn = computed(() => auth.role === 'STAFF' && ['CHECKED_OUT', 'OVERDUE'].includes(detail.value?.status))

async function load() {
  const { data } = await http.get(`/borrow-requests/${route.params.id}`)
  detail.value = data
}

async function cancel() {
  await http.post(`/borrow-requests/${detail.value.id}/cancel`)
  await load()
}

async function approve() {
  await http.post(`/borrow-requests/${detail.value.id}/approve`)
  await load()
}

async function reject() {
  await http.post(`/borrow-requests/${detail.value.id}/reject`, { reason: reason.value })
  rejectOpen.value = false
  await load()
}

onMounted(load)
</script>
