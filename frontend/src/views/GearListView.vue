<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>{{ auth.role === 'BORROWER' ? '可借器材' : '器材查询' }}</h1>
        <p>每件器材有独立二维码。领用和归还时按档案核对镜头、电池和存储卡。</p>
      </div>
      <el-input v-model="keyword" placeholder="搜索名称、编号、品牌" clearable style="width: 240px" @change="load" />
    </div>
    <div class="row-actions" style="margin-bottom: 14px">
      <el-radio-group v-model="status" @change="load">
        <el-radio-button value="ALL">全部</el-radio-button>
        <el-radio-button value="AVAILABLE">在库</el-radio-button>
        <el-radio-button value="RESERVED">已预约</el-radio-button>
        <el-radio-button value="CHECKED_OUT">借出</el-radio-button>
        <el-radio-button value="DAMAGED">损坏待修</el-radio-button>
      </el-radio-group>
    </div>
    <div v-if="items.length" class="grid-cards">
      <article v-for="item in items" :key="item.id" class="gear-card">
        <div class="code">{{ item.assetCode }}</div>
        <h3>{{ item.name }}</h3>
        <div class="meta">{{ item.brand }} {{ item.model }} · {{ item.location || '未填位置' }}</div>
        <div class="meta">配件 {{ item.accessories.length }} 项</div>
        <div class="foot">
          <StatusTag kind="gear" :value="item.status" />
          <el-button link type="primary" @click="$router.push(`/gear/${item.id}`)">查看</el-button>
        </div>
      </article>
    </div>
    <el-empty v-else description="没有符合条件的器材" />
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
