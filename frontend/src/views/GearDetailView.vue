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
            <div class="qr-actions">
              <button class="btn tonal sm" type="button" :disabled="!qrUrl" @click="downloadQr">下载二维码</button>
              <button class="btn filled sm" type="button" :disabled="!qrUrl" @click="printLabel">打印器材标签</button>
              <button class="btn text sm" type="button" @click="copy">复制内容</button>
            </div>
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

function downloadQr() {
  if (!qrUrl.value || !gear.value) return
  const link = document.createElement('a')
  link.href = qrUrl.value
  link.download = `${gear.value.assetCode || 'lumengear'}-qr.png`
  document.body.appendChild(link)
  link.click()
  link.remove()
  showMessage('已开始下载二维码图片')
}

function escapeHtml(text) {
  return String(text ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

function printLabel() {
  if (!qrUrl.value || !gear.value) return
  const item = gear.value
  const win = window.open('', '_blank', 'width=520,height=640')
  if (!win) {
    showMessage('浏览器拦截了打印窗口，请允许弹窗后重试')
    return
  }
  const html = `<!doctype html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <title>${escapeHtml(item.assetCode)} · LumenGear 器材标签</title>
  <style>
    * { box-sizing: border-box; }
    body {
      margin: 0;
      padding: 24px;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
      background: #f5f3ef;
      color: #161312;
      display: flex;
      justify-content: center;
    }
    .label {
      width: 320px;
      background: #fff;
      border: 2px solid #161312;
      border-radius: 14px;
      padding: 18px;
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
    .head {
      display: flex;
      justify-content: space-between;
      align-items: center;
      border-bottom: 1.5px solid #161312;
      padding-bottom: 8px;
    }
    .brand { font-weight: 800; font-size: 15px; letter-spacing: 0.04em; }
    .tag {
      background: #FED121;
      color: #161312;
      font-size: 11px;
      font-weight: 700;
      padding: 2px 8px;
      border-radius: 999px;
    }
    .qr-wrap {
      display: flex;
      justify-content: center;
      padding: 8px;
      background: #fff;
    }
    .qr-wrap img { width: 188px; height: 188px; display: block; }
    .name { font-size: 17px; font-weight: 700; margin: 0; text-align: center; }
    .code {
      font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
      font-size: 14px;
      font-weight: 700;
      text-align: center;
      background: #f1eee9;
      padding: 5px 10px;
      border-radius: 8px;
    }
    .meta {
      font-size: 12px;
      color: #554f4b;
      display: flex;
      justify-content: space-between;
      gap: 8px;
    }
    .payload {
      font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
      font-size: 10px;
      color: #777;
      text-align: center;
      word-break: break-all;
    }
    .foot {
      font-size: 11px;
      color: #554f4b;
      text-align: center;
      border-top: 1px dashed #ccc;
      padding-top: 8px;
    }
    @media print {
      body { background: #fff; padding: 0; }
      .label { border-color: #000; }
    }
  </style>
</head>
<body>
  <div class="label">
    <div class="head">
      <span class="brand">LumenGear 拾光</span>
      <span class="tag">// 器材标签</span>
    </div>
    <div class="qr-wrap">
      <img id="qr-img" src="${qrUrl.value}" alt="器材二维码" />
    </div>
    <p class="name">${escapeHtml(item.name)}</p>
    <div class="code">${escapeHtml(item.assetCode)}</div>
    <div class="meta">
      <span>品类：${escapeHtml(item.category)}</span>
      <span>位置：${escapeHtml(item.location || '未填')}</span>
    </div>
    <div class="payload">${escapeHtml(item.qrPayload)}</div>
    <div class="foot">领用与归还时请使用 LumenGear 扫码核验配件</div>
  </div>
  <script>
    const img = document.getElementById('qr-img');
    const go = () => { window.focus(); window.print(); };
    if (img.complete) go(); else img.onload = go;
  <\/script>
</body>
</html>`
  win.document.open()
  win.document.write(html)
  win.document.close()
}

onMounted(load)
onBeforeUnmount(() => {
  if (qrUrl.value) URL.revokeObjectURL(qrUrl.value)
})
</script>
