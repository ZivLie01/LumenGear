<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>{{ gear?.name || '器材' }}</h1>
        <p>{{ gear?.assetCode }}</p>
      </div>
      <button class="md-btn md-btn--outlined" type="button" @click="$router.back()">返回</button>
    </header>
    <div v-if="gear" class="md-split">
      <section class="md-pane md-stack">
        <div class="md-actions">
          <StatusTag kind="gear" :value="gear.status" />
          <span class="muted">{{ gear.category }}</span>
        </div>
        <p>{{ gear.brand }} {{ gear.model }}</p>
        <p class="muted">序列号 {{ gear.serialNo || '—' }} · 位置 {{ gear.location || '—' }}</p>
        <p>{{ gear.description || '暂无说明' }}</p>
        <h2>配件档案</h2>
        <div class="md-table-wrap">
          <table class="md-table">
            <thead>
              <tr>
                <th scope="col">类型</th>
                <th scope="col">名称</th>
                <th scope="col">数量</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in gear.accessories" :key="row.id">
                <td>{{ accessoryTypeLabel[row.accessoryType] }}</td>
                <td>{{ row.name }}</td>
                <td>{{ row.expectedQuantity }}</td>
              </tr>
            </tbody>
          </table>
        </div>
        <div v-if="auth.role === 'BORROWER'">
          <button class="md-btn md-btn--filled" type="button" :disabled="gear.status !== 'AVAILABLE'" @click="$router.push(`/apply/${gear.id}`)">
            {{ gear.status === 'AVAILABLE' ? '申请借用' : '当前不可申请' }}
          </button>
        </div>
      </section>
      <section class="md-pane md-stack">
        <h2>器材二维码</h2>
        <div class="qr-box"><img v-if="qrUrl" :src="qrUrl" alt="器材二维码" /></div>
        <template v-if="auth.role !== 'BORROWER'">
          <p class="mono">{{ gear.qrPayload }}</p>
          <button class="md-btn md-btn--outlined" type="button" @click="copy">复制二维码内容</button>
        </template>
        <p v-else class="muted">二维码贴在器材上，由器材管理员在领用和归还时扫描。</p>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
import { showMessage } from '../ui/snackbar'
import { useAuthStore } from '../stores/auth'
import { accessoryTypeLabel } from '../utils/labels'
import { copyText } from '../utils/format'

const route = useRoute()
const auth = useAuthStore()
const gear = ref(null)
const qrUrl = ref('')

async function load() {
  const { data } = await http.get(`/gear/${route.params.id}`)
  gear.value = data
  const image = await http.get(`/gear/${route.params.id}/qr.png`, { responseType: 'blob' })
  qrUrl.value = URL.createObjectURL(image.data)
}

async function copy() {
  await copyText(gear.value.qrPayload)
  showMessage('已复制二维码内容')
}

onMounted(load)
onBeforeUnmount(() => {
  if (qrUrl.value) URL.revokeObjectURL(qrUrl.value)
})
</script>
