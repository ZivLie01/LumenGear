<template>
  <MainLayout>
    <template #search>
      <label class="search">
        <AppIcon name="search" sm />
        <input v-model="keyword" placeholder="搜索器材名称或编号" @change="load" />
      </label>
    </template>
    <PageHeader kicker="// 器材目录" :title="auth.role === 'BORROWER' ? '可借器材' : '器材查询'" subtitle="每件器材有独立二维码。领用和归还时按档案核对镜头、电池和存储卡。">
      <InfoBar :items="summary" />
    </PageHeader>
    <div class="seg" role="group" aria-label="按状态筛选" style="margin-bottom: 14px">
      <button v-for="item in filters" :key="item.value" type="button" :aria-pressed="status === item.value" @click="pick(item.value)">
        {{ item.label }}
      </button>
    </div>
    <div v-if="items.length" class="grid4">
      <EquipmentCard
        v-for="item in items"
        :key="item.id"
        :item="item"
        :tone="item.status === 'AVAILABLE' ? 'filled' : 'tonal'"
        @open="$router.push(`/gear/${item.id}`)"
      />
    </div>
    <p v-else class="muted">没有符合条件的器材</p>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import http from '../api/http'
import AppIcon from '../components/ui/AppIcon.vue'
import EquipmentCard from '../components/ui/EquipmentCard.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import MainLayout from '../layouts/MainLayout.vue'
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

const summary = computed(() => {
  const available = items.value.filter((item) => item.status === 'AVAILABLE').length
  return [
    { label: '可借 // AVAILABLE', value: `${available} / ${items.value.length}` },
    { label: '当前结果 // LIST', value: `${items.value.length} 件` }
  ]
})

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
