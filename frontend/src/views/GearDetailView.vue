<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>{{ gear?.name || '器材' }}</h1>
        <p>{{ gear?.assetCode }}</p>
      </div>
      <el-button @click="$router.back()">返回</el-button>
    </div>
    <div v-if="gear" class="split">
      <section class="panel stack">
        <div class="row-actions">
          <StatusTag kind="gear" :value="gear.status" />
          <span class="muted">{{ gear.category }}</span>
        </div>
        <p>{{ gear.brand }} {{ gear.model }}</p>
        <p class="muted">序列号 {{ gear.serialNo || '—' }} · 位置 {{ gear.location || '—' }}</p>
        <p>{{ gear.description || '暂无说明' }}</p>
        <h3>配件档案</h3>
        <el-table :data="gear.accessories" size="small">
          <el-table-column label="类型" width="120">
            <template #default="{ row }">{{ accessoryTypeLabel[row.accessoryType] }}</template>
          </el-table-column>
          <el-table-column prop="name" label="名称" />
          <el-table-column prop="expectedQuantity" label="数量" width="80" />
        </el-table>
        <div v-if="auth.role === 'BORROWER'">
          <el-button type="primary" :disabled="gear.status !== 'AVAILABLE'" @click="$router.push(`/apply/${gear.id}`)">
            {{ gear.status === 'AVAILABLE' ? '申请借用' : '当前不可申请' }}
          </el-button>
        </div>
      </section>
      <section class="panel stack">
        <h3>器材二维码</h3>
        <div class="qr-box"><img v-if="qrUrl" :src="qrUrl" alt="器材二维码" /></div>
        <template v-if="auth.role !== 'BORROWER'">
          <p class="mono">{{ gear.qrPayload }}</p>
          <el-button @click="copy">复制二维码内容</el-button>
        </template>
        <p v-else class="muted">二维码贴在器材上，由器材管理员在领用和归还时扫描。</p>
      </section>
    </div>
  </MainLayout>
</template>

<script setup>
import { onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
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
  ElMessage.success('已复制二维码内容')
}

onMounted(load)
onBeforeUnmount(() => {
  if (qrUrl.value) URL.revokeObjectURL(qrUrl.value)
})
</script>
