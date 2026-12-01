<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>损坏登记</h1>
        <p>归还时发现的损坏会记在这里。借出期间或归还之后也可以补记。</p>
      </div>
      <el-button type="primary" @click="open = true">登记损坏</el-button>
    </div>
    <section class="panel">
      <el-table :data="rows">
        <el-table-column prop="requestNo" label="单号" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="$router.push(`/requests/${row.requestId}`)">{{ row.requestNo }}</el-button>
          </template>
        </el-table-column>
        <el-table-column prop="assetCode" label="编号" width="130" />
        <el-table-column prop="gearName" label="器材" width="180" />
        <el-table-column label="程度" width="90">
          <template #default="{ row }">{{ severityLabel[row.severity] }}</template>
        </el-table-column>
        <el-table-column prop="description" label="说明" />
        <el-table-column prop="reporterName" label="登记人" width="100" />
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!rows.length" description="还没有损坏记录" />
    </section>
    <el-dialog v-model="open" title="登记损坏" width="480px">
      <el-form label-position="top">
        <el-form-item label="借用记录">
          <el-select v-model="form.requestId" filterable style="width: 100%" placeholder="选择借出中、逾期或已归还的记录">
            <el-option v-for="item in candidates" :key="item.id" :label="`${item.requestNo} · ${item.gearName}`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="程度">
          <el-radio-group v-model="form.severity">
            <el-radio value="MINOR">轻微</el-radio>
            <el-radio value="MAJOR">严重</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="open = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import http from '../api/http'
import MainLayout from '../layouts/MainLayout.vue'
import { severityLabel } from '../utils/labels'
import { formatDateTime } from '../utils/format'

const rows = ref([])
const candidates = ref([])
const open = ref(false)
const form = reactive({ requestId: null, severity: 'MINOR', description: '' })

async function load() {
  const [damageRes, requestRes] = await Promise.all([http.get('/damage-records'), http.get('/borrow-requests')])
  rows.value = damageRes.data
  candidates.value = requestRes.data.filter((item) => ['CHECKED_OUT', 'OVERDUE', 'RETURNED'].includes(item.status))
}

async function submit() {
  await http.post('/damage-records', form)
  open.value = false
  form.requestId = null
  form.description = ''
  form.severity = 'MINOR'
  await load()
}

onMounted(load)
</script>
