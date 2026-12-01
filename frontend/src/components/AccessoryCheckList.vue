<template>
  <el-table :data="rows" size="small">
    <el-table-column label="类型" width="100">
      <template #default="{ row }">{{ accessoryTypeLabel[row.accessoryType] || row.accessoryType }}</template>
    </el-table-column>
    <el-table-column prop="name" label="配件" />
    <el-table-column prop="expectedQuantity" label="应有" width="80" />
    <el-table-column label="实点" width="140">
      <template #default="{ row }">
        <el-input-number v-model="row.actualQuantity" :min="0" :max="99" />
      </template>
    </el-table-column>
    <el-table-column label="核对" width="90">
      <template #default="{ row }">
        <el-tag :type="row.actualQuantity === row.expectedQuantity ? 'success' : 'danger'" effect="plain">
          {{ row.actualQuantity === row.expectedQuantity ? '一致' : '不符' }}
        </el-tag>
      </template>
    </el-table-column>
  </el-table>
  <p v-if="!rows.length" class="muted">该器材档案未登记配件。</p>
</template>

<script setup>
import { accessoryTypeLabel } from '../utils/labels'

defineProps({
  rows: { type: Array, required: true }
})
</script>
