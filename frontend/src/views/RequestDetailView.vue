<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>{{ detail?.requestNo || '借用记录' }}</h1>
        <p v-if="detail">{{ detail.assetCode }} · {{ detail.gearName }}</p>
      </div>
      <div v-if="detail" class="md-toolbar__actions">
        <StatusTag :value="detail.status" />
        <button v-if="canCancel" class="md-btn md-btn--outlined" type="button" @click="cancel">取消申请</button>
        <button v-if="canReview" class="md-btn md-btn--filled" type="button" @click="approve">通过</button>
        <button v-if="canReview" class="md-btn md-btn--outlined" type="button" @click="rejectOpen = true">驳回</button>
        <button v-if="canCheckout" class="md-btn md-btn--filled" type="button" @click="$router.push({ path: '/checkout', query: { requestId: detail.id } })">去领用</button>
        <button v-if="canReturn" class="md-btn md-btn--filled" type="button" @click="$router.push({ path: '/return', query: { requestId: detail.id } })">去归还</button>
      </div>
    </header>
    <div v-if="detail" class="md-split">
      <section class="md-pane md-stack">
        <p>借用人：{{ detail.borrowerName }} {{ detail.borrowerPhone || '' }}</p>
        <p>用途：{{ detail.purpose }}</p>
        <p>预计领用 {{ formatDateTime(detail.expectedCheckoutAt) }} · 预计归还 {{ formatDateTime(detail.expectedReturnAt) }}</p>
        <p v-if="detail.rejectReason">驳回原因：{{ detail.rejectReason }}</p>
        <h2>配件核对</h2>
        <template v-if="detail.checkout">
          <p>领用 {{ formatDateTime(detail.checkout.checkedOutAt) }} · {{ detail.checkout.operatorName }} · 应还 {{ formatDateTime(detail.checkout.dueAt) }}</p>
          <CheckTable :rows="detail.checkout.accessories" />
        </template>
        <template v-if="detail.returnRecord">
          <p>归还 {{ formatDateTime(detail.returnRecord.returnedAt) }} · {{ detail.returnRecord.operatorName }} · {{ conditionLabel[detail.returnRecord.itemCondition] }}</p>
          <CheckTable :rows="detail.returnRecord.accessories" />
        </template>
        <p v-if="!detail.checkout" class="muted">尚未领用。</p>
      </section>
      <section class="md-pane">
        <h2>过程</h2>
        <ol class="timeline">
          <li>
            <time>{{ formatDateTime(detail.createdAt) }}</time>
            <div>提交申请</div>
          </li>
          <li v-if="detail.reviewedAt">
            <time>{{ formatDateTime(detail.reviewedAt) }}</time>
            <div>{{ detail.status === 'REJECTED' ? '驳回' : '审核' }} · {{ detail.reviewerName }}</div>
          </li>
          <li v-if="detail.checkout">
            <time>{{ formatDateTime(detail.checkout.checkedOutAt) }}</time>
            <div>扫码领用 · 配件{{ detail.checkout.accessoryComplete ? '一致' : '不符' }}</div>
          </li>
          <li v-for="item in detail.reminders" :key="item.id">
            <time>{{ formatDateTime(item.remindedAt) }}</time>
            <div>{{ item.message }}</div>
          </li>
          <li v-if="detail.returnRecord">
            <time>{{ formatDateTime(detail.returnRecord.returnedAt) }}</time>
            <div>扫码归还 · 配件{{ detail.returnRecord.accessoryComplete ? '一致' : '不符' }}</div>
          </li>
          <li v-for="item in detail.damages" :key="item.id">
            <time>{{ formatDateTime(item.createdAt) }}</time>
            <div>损坏登记（{{ severityLabel[item.severity] }}）· {{ item.description }}</div>
          </li>
        </ol>
      </section>
    </div>
    <MdDialog v-model:open="rejectOpen" title="驳回申请" class="md-dialog--narrow">
      <MdField v-model="reason" label="驳回原因" multiline :rows="3" placeholder="填写驳回原因" />
      <template #actions>
        <button class="md-btn md-btn--text" type="button" @click="rejectOpen = false">取消</button>
        <button class="md-btn md-btn--filled" type="button" @click="reject">确认驳回</button>
      </template>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
import CheckTable from '../components/CheckTable.vue'
import MdDialog from '../components/ui/MdDialog.vue'
import MdField from '../components/ui/MdField.vue'
import { useAuthStore } from '../stores/auth'
import { conditionLabel, severityLabel } from '../utils/labels'
import { formatDateTime } from '../utils/format'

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
