<template>
  <MainLayout>
    <header class="md-toolbar">
      <div>
        <h1>{{ auth.role === 'BORROWER' ? '可借器材' : '器材查询' }}</h1>
        <p>每件器材有独立二维码。领用和归还时按档案核对镜头、电池和存储卡。</p>
      </div>
      <label class="md-field" style="min-width: 16rem">
        <span class="md-field__label">搜索</span>
        <input class="md-field__control" v-model="keyword" placeholder="名称、编号、品牌" @change="load" />
      </label>
    </header>
    <div class="md-group" role="group" aria-label="按状态筛选" style="margin-bottom: 24px">
      <button v-for="item in filters" :key="item.value" type="button" :aria-pressed="status === item.value" @click="pick(item.value)">
        {{ item.label }}
      </button>
    </div>
    <div v-if="items.length" class="md-cards">
      <article v-for="item in items" :key="item.id" class="md-card">
        <div class="md-code">{{ item.assetCode }}</div>
        <h3>{{ item.name }}</h3>
        <p class="muted">{{ item.brand }} {{ item.model }} · {{ item.location || '未填位置' }}</p>
        <p class="muted">配件 {{ item.accessories.length }} 项</p>
        <div class="foot">
          <StatusTag kind="gear" :value="item.status" />
          <button class="md-btn md-btn--text" type="button" @click="$router.push(`/gear/${item.id}`)">查看</button>
        </div>
      </article>
    </div>
    <p v-else class="muted">没有符合条件的器材</p>
  </MainLayout>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import StatusTag from '../components/StatusTag.vue'
import { useAuthStore } from '../stores/auth'

const auth = useAuthStore()
const items = ref([])
const keyword = ref('')
const status = ref('ALL')
const filters = [
  { value: 'ALL', label: '全部' },
  { value: 'AVAILABLE', label: '在库' },
  { value: 'RESERVED', label: '已预约' },
  { value: 'CHECKED_OUT', label: '借出' },
  { value: 'DAMAGED', label: '损坏待修' }
]

function pick(value) {
  status.value = value
  load()
}

async function load() {
  const { data } = await http.get('/gear', {
    params: {
      keyword: keyword.value || undefined,
      status: status.value === 'ALL' ? undefined : status.value
    }
  })
  items.value = data
}

onMounted(load)
</script>
