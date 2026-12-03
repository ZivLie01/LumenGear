<template>
  <MainLayout>
    <PageHeader kicker="// 器材详情" :title="gear?.name || '器材'" :subtitle="gear ? `${gear.category} · ${gear.brand || ''} ${gear.model || ''}` : ''">
      <button class="btn tonal sm" type="button" @click="$router.back()">返回</button>
    </PageHeader>
    <div v-if="gear" class="detail-grid">
      <div class="stack">
        <div class="hero-plate" :class="{ hatch: gear.status === 'DAMAGED' || gear.status === 'RETIRED' }">
          <svg class="reg" viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
            <path d="M0 8V0h8M92 0h8v8M100 92v8h-8M8 100H0v-8" fill="none" stroke="currentColor" stroke-width="1.4" />
          </svg>
          <StatusChip kind="gear" :status="gear.status" />
          <GearArt class="hero-art" :category="gear.category" :name="gear.name" interactive />
          <span class="code">{{ gear.assetCode }}</span>
        </div>
        <InfoBar :items="facts" />
        <div class="split">
          <section class="card">
            <h3>规格<span class="mono">// SPEC</span></h3>
            <dl class="kv">
              <dt>类别</dt><dd>{{ gear.category }}</dd>
              <dt>品牌</dt><dd>{{ gear.brand || '—' }}</dd>
              <dt>型号</dt><dd>{{ gear.model || '—' }}</dd>
              <dt>序列号</dt><dd class="mono">{{ gear.serialNo || '—' }}</dd>
              <dt>位置</dt><dd>{{ gear.location || '—' }}</dd>
              <dt>说明</dt><dd>{{ gear.description || '暂无说明' }}</dd>
            </dl>
          </section>
          <section class="card">
            <h3>配件档案<span class="mono">// KIT · {{ gear.accessories.length }}</span></h3>
            <div class="stack">
              <CheckRow
                v-for="row in gear.accessories"
                :key="row.id"
                :ok="true"
                :label="row.name"
                :meta="accessoryTypeLabel[row.accessoryType]"
              >
                <template #aside>×{{ row.expectedQuantity }}</template>
              </CheckRow>
              <p v-if="!gear.accessories.length" class="muted">未登记配件</p>
            </div>
          </section>
        </div>
      </div>
      <div class="stack">
        <section class="card white">
          <LabelStrip plain>// 器材二维码</LabelStrip>
          <div class="qr-box" style="margin-top: 12px"><img v-if="qrUrl" :src="qrUrl" alt="器材二维码" /></div>
          <p class="mono" style="margin-top: 8px">{{ gear.assetCode }}</p>
          <template v-if="auth.role !== 'BORROWER'">
            <p class="mono xs muted">{{ gear.qrPayload }}</p>
            <button class="btn text" type="button" @click="copy">复制二维码内容</button>
          </template>
          <p v-else class="muted">二维码贴在器材上，由器材管理员在领用和归还时扫描。</p>
        </section>
        <section v-if="auth.role === 'BORROWER'" class="card">
          <h3>借用<span class="mono">// APPLY</span></h3>
          <button class="btn signal lg block" type="button" :disabled="gear.status !== 'AVAILABLE'" @click="$router.push(`/apply/${gear.id}`)">
            {{ gear.status === 'AVAILABLE' ? '提交借用申请' : '当前不可申请' }}
          </button>
        </section>
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import http from '../api/http'
import CheckRow from '../components/ui/CheckRow.vue'
import GearArt from '../components/ui/GearArt.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import LabelStrip from '../components/ui/LabelStrip.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { showMessage } from '../ui/snackbar'
import { useAuthStore } from '../stores/auth'
import { accessoryTypeLabel } from '../utils/labels'
import { copyText } from '../utils/format'

const route = useRoute()
const auth = useAuthStore()
const gear = ref(null)
const qrUrl = ref('')

const facts = computed(() => [
  { label: '编号 // CODE', value: gear.value?.assetCode || '—', numeric: false },
  { label: '位置 // LOCATION', value: gear.value?.location || '—', numeric: false },
  { label: '分类 // TYPE', value: gear.value?.category || '—', numeric: false }
])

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
