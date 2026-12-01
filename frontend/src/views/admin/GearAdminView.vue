<template>
  <MainLayout>
    <div class="page-head">
      <div>
        <h1>器材档案</h1>
        <p>维护器材、配件和二维码。编号和二维码生成后保持不变，方便贴在机身上。</p>
      </div>
      <el-button type="primary" @click="openCreate">新建器材</el-button>
    </div>
    <section class="panel">
      <el-table :data="rows">
        <el-table-column prop="assetCode" label="编号" width="130" />
        <el-table-column prop="name" label="名称" />
        <el-table-column prop="category" label="分类" width="110" />
        <el-table-column prop="location" label="位置" width="140" />
        <el-table-column label="配件" width="80">
          <template #default="{ row }">{{ row.accessories.length }}</template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }"><StatusTag kind="gear" :value="row.status" /></template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link @click="showQr(row)">二维码</el-button>
            <el-button link @click="$router.push(`/gear/${row.id}`)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog v-model="editOpen" :title="editing ? '编辑器材' : '新建器材'" width="640px">
      <el-form label-position="top">
        <el-form-item label="器材编号">
          <el-input v-model="form.assetCode" :disabled="editing" placeholder="例如 LG-CAM-004" />
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <div class="split">
          <el-form-item label="分类"><el-input v-model="form.category" /></el-form-item>
          <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
        </div>
        <div class="split">
          <el-form-item label="型号"><el-input v-model="form.model" /></el-form-item>
          <el-form-item label="序列号"><el-input v-model="form.serialNo" /></el-form-item>
        </div>
        <el-form-item label="存放位置"><el-input v-model="form.location" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" :rows="2" /></el-form-item>
        <div class="row-actions">
          <strong>配件</strong>
          <el-button link type="primary" @click="addAccessory">添加配件</el-button>
        </div>
        <div v-for="(item, index) in form.accessories" :key="index" class="row-actions" style="margin-top: 8px">
          <el-select v-model="item.accessoryType" style="width: 120px">
            <el-option v-for="(label, key) in accessoryTypeLabel" :key="key" :label="label" :value="key" />
          </el-select>
          <el-input v-model="item.name" placeholder="配件名称" />
          <el-input-number v-model="item.expectedQuantity" :min="1" :max="99" />
          <el-button link @click="form.accessories.splice(index, 1)">删除</el-button>
        </div>
        <el-form-item v-if="editing && canChangeStatus" label="库存状态" style="margin-top: 12px">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="在库" value="AVAILABLE" />
            <el-option label="损坏待修" value="DAMAGED" />
            <el-option label="停用" value="RETIRED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editOpen = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="qrOpen" title="器材二维码" width="420px">
      <div v-if="qrGear" class="stack">
        <div class="qr-box"><img v-if="qrUrl" :src="qrUrl" alt="器材二维码" /></div>
        <div>{{ qrGear.assetCode }} · {{ qrGear.name }}</div>
        <div class="mono">{{ qrGear.qrPayload }}</div>
        <el-button @click="copyQr">复制二维码内容</el-button>
      </div>
    </el-dialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '../../api/http'
import MainLayout from '../../layouts/MainLayout.vue'
import StatusTag from '../../components/StatusTag.vue'
import { accessoryTypeLabel } from '../../utils/labels'
import { copyText } from '../../utils/format'

const rows = ref([])
const editOpen = ref(false)
const editing = ref(false)
const currentId = ref(null)
const originalStatus = ref('AVAILABLE')
const qrOpen = ref(false)
const qrGear = ref(null)
const qrUrl = ref('')

const form = reactive(emptyForm())

const canChangeStatus = computed(() => !['RESERVED', 'CHECKED_OUT'].includes(originalStatus.value))

function emptyForm() {
  return {
    assetCode: '',
    name: '',
    category: '机身套装',
    brand: '',
    model: '',
    serialNo: '',
    location: '',
    description: '',
    status: 'AVAILABLE',
    accessories: [
      { accessoryType: 'LENS', name: '', expectedQuantity: 1 },
      { accessoryType: 'BATTERY', name: '', expectedQuantity: 1 },
      { accessoryType: 'MEMORY_CARD', name: '', expectedQuantity: 1 }
    ]
  }
}

function addAccessory() {
  form.accessories.push({ accessoryType: 'OTHER', name: '', expectedQuantity: 1 })
}

async function load() {
  const { data } = await http.get('/gear')
  rows.value = data
}

function openCreate() {
  editing.value = false
  currentId.value = null
  Object.assign(form, emptyForm())
  form.accessories = emptyForm().accessories
  editOpen.value = true
}

function openEdit(row) {
  editing.value = true
  currentId.value = row.id
  originalStatus.value = row.status
  Object.assign(form, {
    assetCode: row.assetCode,
    name: row.name,
    category: row.category,
    brand: row.brand || '',
    model: row.model || '',
    serialNo: row.serialNo || '',
    location: row.location || '',
    description: row.description || '',
    status: ['AVAILABLE', 'DAMAGED', 'RETIRED'].includes(row.status) ? row.status : 'AVAILABLE',
    accessories: row.accessories.map((item) => ({
      accessoryType: item.accessoryType,
      name: item.name,
      expectedQuantity: item.expectedQuantity
    }))
  })
  editOpen.value = true
}

function payload() {
  return {
    name: form.name,
    category: form.category,
    brand: form.brand,
    model: form.model,
    serialNo: form.serialNo,
    location: form.location,
    description: form.description,
    accessories: form.accessories
  }
}

async function save() {
  if (editing.value) {
    await http.put(`/gear/${currentId.value}`, payload())
    if (canChangeStatus.value && form.status !== originalStatus.value) {
      await http.patch(`/gear/${currentId.value}/status`, { status: form.status })
    }
  } else {
    await http.post('/gear', { assetCode: form.assetCode, ...payload() })
  }
  editOpen.value = false
  await load()
}

async function showQr(row) {
  qrGear.value = row
  if (qrUrl.value) URL.revokeObjectURL(qrUrl.value)
  const image = await http.get(`/gear/${row.id}/qr.png`, { responseType: 'blob' })
  qrUrl.value = URL.createObjectURL(image.data)
  qrOpen.value = true
}

async function copyQr() {
  await copyText(qrGear.value.qrPayload)
  ElMessage.success('已复制二维码内容')
}

onMounted(load)
</script>
