<template>
  <MainLayout>
    <PageHeader kicker="// 借用申请" title="提交借用申请" :subtitle="gear ? `${gear.assetCode} · ${gear.name}` : ''" />
    <form class="card stack" style="max-width: 40rem" @submit.prevent="submit">
      <div class="row" style="align-items: stretch">
        <DateBlock :date="form.expectedCheckoutAt" role="借出" />
        <AppIcon name="arrow" />
        <DateBlock :date="form.expectedReturnAt" role="应还" variant="ink" />
      </div>
      <MdField v-model="form.purpose" label="用途" multiline :rows="3" maxlength="500" placeholder="例如：周五校园开放日外拍" />
      <MdField v-model="form.expectedCheckoutAt" label="预计领用时间" type="datetime-local" />
      <p class="xs muted">已选 <DateText :value="form.expectedCheckoutAt" with-time /></p>
      <MdField v-model="form.expectedReturnAt" label="预计归还时间" type="datetime-local" />
      <p class="xs muted">已选 <DateText :value="form.expectedReturnAt" with-time /></p>
      <button class="btn signal lg" type="submit" :disabled="loading">{{ loading ? '正在提交' : '提交申请' }}</button>
    </form>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import AppIcon from '../components/ui/AppIcon.vue'
import DateBlock from '../components/ui/DateBlock.vue'
import DateText from '../components/ui/DateText.vue'
import MdField from '../components/ui/MdField.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { shiftDateTime } from '../utils/format'

const route = useRoute()
const router = useRouter()
const gear = ref(null)
const loading = ref(false)
const form = reactive({
  purpose: '',
  expectedCheckoutAt: shiftDateTime(1).slice(0, 16),
  expectedReturnAt: shiftDateTime(72).slice(0, 16)
})

function apiTime(value) {
  return value && value.length === 16 ? `${value}:00` : value
}

onMounted(async () => {
  const { data } = await http.get(`/gear/${route.params.gearId}`)
  gear.value = data
})

async function submit() {
  loading.value = true
  try {
    const { data } = await http.post('/borrow-requests', {
      gearItemId: Number(route.params.gearId),
      purpose: form.purpose,
      expectedCheckoutAt: apiTime(form.expectedCheckoutAt),
      expectedReturnAt: apiTime(form.expectedReturnAt)
    })
    router.push(`/requests/${data.id}`)
  } catch {
    /* shown */
  } finally {
    loading.value = false
  }
}
</script>
