<template>
  <MainLayout>
    <PageHeader kicker="// 损坏登记" title="损坏登记" subtitle="归还时发现的损坏会记在这里。借出期间或归还之后也可以补记。">
      <button class="btn filled" type="button" @click="open = true">登记损坏</button>
    </PageHeader>
    <section class="card">
      <table class="tbl tbl-stack">
        <thead>
          <tr>
            <th scope="col">单号</th>
            <th scope="col">编号</th>
            <th scope="col">器材</th>
            <th scope="col">程度</th>
            <th scope="col">说明</th>
            <th scope="col">登记人</th>
            <th scope="col">时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="row in rows" :key="row.id">
            <td data-label="单号"><button class="btn text" type="button" @click="$router.push(`/requests/${row.requestId}`)">{{ row.requestNo }}</button></td>
            <td data-label="编号" class="mono">{{ row.assetCode }}</td>
            <td data-label="器材">{{ row.gearName }}</td>
            <td data-label="程度">{{ severityLabel[row.severity] }}</td>
            <td data-label="说明">{{ row.description }}</td>
            <td data-label="登记人">{{ row.reporterName }}</td>
            <td data-label="时间"><DateText :value="row.createdAt" with-time /></td>
          </tr>
        </tbody>
      </table>
      <p v-if="!rows.length" class="muted">还没有损坏记录</p>
    </section>
    <MdDialog v-model:open="open" title="登记损坏">
      <MdSelect v-model="form.requestId" label="借用记录" :options="candidateOptions" />
      <fieldset class="md-choice">
        <legend>程度</legend>
        <label><input v-model="form.severity" type="radio" name="damage-severity" value="MINOR" />轻微</label>
        <label><input v-model="form.severity" type="radio" name="damage-severity" value="MAJOR" />严重</label>
      </fieldset>
      <MdField v-model="form.description" label="说明" multiline :rows="3" />
      <template #actions>
        <button class="btn text" type="button" @click="open = false">取消</button>
        <button class="btn filled" type="button" @click="save">保存</button>
      </template>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import http from '../api/http'
import DateText from '../components/ui/DateText.vue'
import MdDialog from '../components/ui/MdDialog.vue'
import MdField from '../components/ui/MdField.vue'
import MdSelect from '../components/ui/MdSelect.vue'
import PageHeader from '../components/ui/PageHeader.vue'
import MainLayout from '../layouts/MainLayout.vue'
import { severityLabel } from '../utils/labels'

const rows = ref([])
const candidates = ref([])
const open = ref(false)
const form = reactive({ requestId: '', severity: 'MINOR', description: '' })

const candidateOptions = computed(() =>
  candidates.value.map((item) => ({ value: item.id, label: `${item.requestNo} · ${item.gearName}` }))
)

async function load() {
  const [damageRes, requestRes] = await Promise.all([http.get('/damage-records'), http.get('/borrow-requests')])
  rows.value = damageRes.data
  candidates.value = requestRes.data.filter((item) => ['CHECKED_OUT', 'OVERDUE', 'RETURNED'].includes(item.status))
}

async function save() {
  await http.post('/damage-records', {
    requestId: form.requestId ? Number(form.requestId) : null,
    severity: form.severity,
    description: form.description
  })
  open.value = false
  form.requestId = ''
  form.description = ''
  form.severity = 'MINOR'
  await load()
}

onMounted(load)
</script>
