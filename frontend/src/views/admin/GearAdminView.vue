<template>
  <MainLayout>
    <PageHeader kicker="// 器材档案" title="器材档案" subtitle="维护器材、配件和二维码。编号和二维码生成后保持不变，方便贴在机身上。">
      <button class="btn filled" type="button" @click="openCreate">新建器材</button>
    </PageHeader>
    <section class="card">
      <div class="md-table-wrap">
        <table class="tbl tbl-stack">
          <thead>
            <tr>
              <th scope="col">编号</th>
              <th scope="col">名称</th>
              <th scope="col">分类</th>
              <th scope="col">位置</th>
              <th scope="col">配件</th>
              <th scope="col">状态</th>
              <th scope="col">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="row in rows" :key="row.id">
              <td data-label="编号" class="mono">{{ row.assetCode }}</td>
              <td data-label="名称" class="nm">{{ row.name }}</td>
              <td data-label="分类">{{ row.category }}</td>
              <td data-label="位置">{{ row.location }}</td>
              <td data-label="配件" class="num">{{ row.accessories.length }}</td>
              <td data-label="状态"><StatusTag kind="gear" :value="row.status" /></td>
              <td data-label="操作" class="tbl-act">
                <div class="md-actions">
                  <button class="btn tonal sm" type="button" @click="openEdit(row)">编辑</button>
                  <button class="btn tonal sm" type="button" @click="showQr(row)">二维码</button>
                  <button class="btn tonal sm" type="button" @click="$router.push(`/gear/${row.id}`)">详情</button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>

    <MdDialog v-model:open="editOpen" :title="editing ? '编辑器材' : '新建器材'">
      <MdField v-model="form.assetCode" label="器材编号" :disabled="editing" placeholder="例如 LG-CAM-004" />
      <MdField v-model="form.name" label="名称" />
      <div class="md-split">
        <MdField v-model="form.category" label="分类" />
        <MdField v-model="form.brand" label="品牌" />
      </div>
      <div class="md-split">
        <MdField v-model="form.model" label="型号" />
        <MdField v-model="form.serialNo" label="序列号" />
      </div>
      <MdField v-model="form.location" label="存放位置" />
      <MdField v-model="form.description" label="说明" multiline :rows="2" />
      <div class="md-actions">
        <strong>配件</strong>
        <button class="btn tonal sm" type="button" @click="addAccessory">添加配件</button>
      </div>
      <div v-for="(item, index) in form.accessories" :key="index" class="accessory-row">
        <label class="md-field">
          <span class="md-field__label">类型</span>
          <select class="md-field__control" v-model="item.accessoryType">
            <option v-for="(label, key) in accessoryTypeLabel" :key="key" :value="key">{{ label }}</option>
          </select>
        </label>
        <MdField v-model="item.name" label="配件名称" placeholder="配件名称" />
        <label class="md-field">
          <span class="md-field__label">数量</span>
          <input
            class="md-field__control qty"
            type="number"
            min="1"
            max="99"
            :aria-label="`配件${index + 1}数量`"
            :value="item.expectedQuantity"
            @input="item.expectedQuantity = Number($event.target.value)"
          />
        </label>
        <button class="btn tonal sm" type="button" @click="form.accessories.splice(index, 1)">删除</button>
      </div>
      <MdSelect
        v-if="editing && canChangeStatus"
        v-model="form.status"
        label="库存状态"
        :options="statusOptions"
      />
      <template #actions>
        <button class="btn tonal sm" type="button" @click="editOpen = false">取消</button>
        <button class="btn filled" type="button" @click="save">保存</button>
      </template>
    </MdDialog>

    <MdDialog v-model:open="qrOpen" title="器材二维码">
      <div v-if="qrGear" class="md-stack">
        <div class="qr-box"><img v-if="qrUrl" :src="qrUrl" alt="器材二维码" /></div>
        <div>{{ qrGear.assetCode }} · {{ qrGear.name }}</div>
        <div class="mono">{{ qrGear.qrPayload }}</div>
        <button class="btn text" type="button" @click="copyQr">复制二维码内容</button>
      </div>
    </MdDialog>
  </MainLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import http from '../../api/http'
import MainLayout from '../../layouts/MainLayout.vue'
import PageHeader from '../../components/ui/PageHeader.vue'
import StatusTag from '../../components/StatusTag.vue'
import MdDialog from '../../components/ui/MdDialog.vue'
import MdField from '../../components/ui/MdField.vue'
import MdSelect from '../../components/ui/MdSelect.vue'
import { showMessage } from '../../ui/snackbar'
import { accessoryTypeLabel } from '../../utils/labels'
import { copyText } from '../../utils/format'

const statusOptions = [
  { value: 'AVAILABLE', label: '在库' },
  { value: 'DAMAGED', label: '损坏待修' },
  { value: 'RETIRED', label: '停用' }
]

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
  const blank = emptyForm()
  Object.assign(form, blank)
  form.accessories = blank.accessories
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
  showMessage('已复制二维码内容')
}

onMounted(load)
</script>
