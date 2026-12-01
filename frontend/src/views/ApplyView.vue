<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>提交借用申请</h1>
        <p v-if="gear">{{ gear.assetCode }} · {{ gear.name }}</p>
      </div>
    </header>
    <form class="md-pane md-stack" style="max-width: 40rem" @submit.prevent="submit">
      <MdField v-model="form.purpose" label="用途" multiline :rows="3" maxlength="500" placeholder="例如：周五校园开放日外拍" />
      <MdField v-model="form.expectedCheckoutAt" label="预计领用时间" type="datetime-local" />
      <MdField v-model="form.expectedReturnAt" label="预计归还时间" type="datetime-local" />
      <button class="md-btn md-btn--filled" type="submit" :disabled="loading">{{ loading ? '正在提交' : '提交申请' }}</button>
    </form>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import MdField from '../components/ui/MdField.vue'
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
