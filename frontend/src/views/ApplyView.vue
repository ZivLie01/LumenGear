<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>提交借用申请</h1>
        <p v-if="gear">{{ gear.assetCode }} · {{ gear.name }}</p>
      </div>
    </div>
    <section class="panel" style="max-width: 640px">
      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="用途">
          <el-input v-model="form.purpose" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="例如：周五校园开放日外拍" />
        </el-form-item>
        <el-form-item label="预计领用时间">
          <el-date-picker v-model="form.expectedCheckoutAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="预计归还时间">
          <el-date-picker v-model="form.expectedReturnAt" type="datetime" value-format="YYYY-MM-DDTHH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-button type="primary" native-type="submit" :loading="loading">提交申请</el-button>
      </el-form>
    </section>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import { shiftDateTime } from '../utils/format'

const route = useRoute()
const router = useRouter()
const gear = ref(null)
const loading = ref(false)
const form = reactive({
  purpose: '',
  expectedCheckoutAt: shiftDateTime(1),
  expectedReturnAt: shiftDateTime(72)
})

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
      expectedCheckoutAt: form.expectedCheckoutAt,
      expectedReturnAt: form.expectedReturnAt
    })
    router.push(`/requests/${data.id}`)
  } catch {
    /* shown */
  } finally {
    loading.value = false
  }
}
</script>
