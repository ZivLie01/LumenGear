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
    <div class="catalog-toolbar">
      <div class="seg" role="group" aria-label="按状态筛选">
        <button v-for="item in filters" :key="item.value" type="button" :aria-pressed="status === item.value" @click="pick(item.value)">
          {{ item.label }}
        </button>
      </div>
      <div class="seg" role="group" aria-label="按品类筛选">
        <button v-for="tab in CATEGORY_TABS" :key="tab.value" type="button" :aria-pressed="category === tab.value" @click="category = tab.value">
          {{ tab.label }}
        </button>
      </div>
      <div class="seg catalog-view" role="group" aria-label="切换展示视图">
        <button type="button" :aria-pressed="viewMode === 'grid'" aria-label="网格视图" @click="viewMode = 'grid'">
          <AppIcon name="grid" sm />
          <span>网格</span>
        </button>
        <button type="button" :aria-pressed="viewMode === 'list'" aria-label="列表视图" @click="viewMode = 'list'">
          <AppIcon name="list" sm />
          <span>列表</span>
        </button>
      </div>
    </div>

    <div v-if="pagedItems.length && viewMode === 'grid'" class="grid4">
      <EquipmentCard
        v-for="item in pagedItems"
        :key="item.id"
        :item="item"
        :tone="item.status === 'AVAILABLE' ? 'filled' : 'tonal'"
        @open="$router.push(`/gear/${item.id}`)"
      />
    </div>

    <section v-else-if="pagedItems.length && viewMode === 'list'" class="card">
      <table class="tbl tbl-stack">
        <thead>
          <tr>
            <th scope="col">编号</th>
            <th scope="col">器材名称</th>
            <th scope="col">品类</th>
            <th scope="col">存放位置</th>
            <th scope="col">配件</th>
            <th scope="col">状态</th>
            <th scope="col">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in pagedItems" :key="item.id">
            <td data-label="编号" class="mono">{{ item.assetCode }}</td>
            <td data-label="器材名称">
              <div class="nm">{{ item.name }}</div>
              <div class="sub2">{{ item.brand }} {{ item.model }}</div>
            </td>
            <td data-label="品类">{{ item.category }}</td>
            <td data-label="存放位置">{{ item.location || '未填位置' }}</td>
            <td data-label="配件" class="num">{{ item.accessories?.length || 0 }}</td>
            <td data-label="状态"><StatusChip kind="gear" :status="item.status" /></td>
            <td data-label="操作" class="tbl-act">
              <button class="btn sm" :class="item.status === 'AVAILABLE' ? 'filled' : 'tonal'" type="button" @click="$router.push(`/gear/${item.id}`)">
                查看
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </section>

    <p v-else class="muted">没有符合条件的器材</p>

    <nav v-if="totalPages > 1" class="pager" aria-label="器材目录分页">
      <span class="mono xs muted pager-meta">第 {{ page }} / {{ totalPages }} 页 · 共 {{ visibleItems.length }} 件</span>
      <div class="pager-btns">
        <button class="btn tonal sm" type="button" :disabled="page <= 1" @click="goPage(page - 1)">上一页</button>
        <button
          v-for="n in totalPages"
          :key="n"
          class="btn sm"
          :class="n === page ? 'filled' : 'tonal'"
          type="button"
          :aria-current="n === page ? 'page' : undefined"
          @click="goPage(n)"
        >
          {{ n }}
        </button>
        <button class="btn tonal sm" type="button" :disabled="page >= totalPages" @click="goPage(page + 1)">下一页</button>
      </div>
    </nav>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import http from '../api/http'
import AppIcon from '../components/ui/AppIcon.vue'
import EquipmentCard from '../components/ui/EquipmentCard.vue'
import InfoBar from '../components/ui/InfoBar.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import StatusChip from '../components/ui/StatusChip.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { useAuthStore } from '../stores/auth'
import { CATEGORY_TABS, gearCategoryKind } from '../utils/gearCategory'

const auth = useAuthStore()
const items = ref([])
const keyword = ref('')
const status = ref('ALL')
const category = ref('ALL')
const viewMode = ref('grid')
const page = ref(1)
const pageSize = 8

const filters = [
  { value: 'ALL', label: '全部' },
  { value: 'AVAILABLE', label: '在库' },
  { value: 'RESERVED', label: '已预约' },
  { value: 'CHECKED_OUT', label: '借出' },
  { value: 'DAMAGED', label: '损坏待修' }
]

const visibleItems = computed(() => {
  if (category.value === 'ALL') return items.value
  return items.value.filter((item) => gearCategoryKind(item) === category.value)
})

const totalPages = computed(() => Math.max(1, Math.ceil(visibleItems.value.length / pageSize)))

const pagedItems = computed(() => {
  const start = (page.value - 1) * pageSize
  return visibleItems.value.slice(start, start + pageSize)
})

function goPage(next) {
  page.value = Math.min(totalPages.value, Math.max(1, next))
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

watch([status, category, keyword, () => items.value.length], () => {
  page.value = 1
})

const summary = computed(() => {
  const available = visibleItems.value.filter((item) => item.status === 'AVAILABLE').length
  return [
    { label: '可借 // AVAILABLE', value: `${available} / ${visibleItems.value.length}` },
    { label: '当前结果 // LIST', value: `${visibleItems.value.length} 件` }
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
