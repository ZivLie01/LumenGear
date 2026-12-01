<template>
  <el-table :data="rows" size="small">
    <el-table-column label="类型" width="100">
      <template #default="{ row }">{{ accessoryTypeLabel[row.accessoryType] }}</template>
    </el-table-column>
    <el-table-column prop="accessoryName" label="配件" />
    <el-table-column prop="expectedQuantity" label="应有" width="70" />
    <el-table-column prop="actualQuantity" label="实点" width="70" />
    <el-table-column label="结果" width="80">
      <template #default="{ row }">{{ row.matched ? '一致' : '不符' }}</template>
    </el-table-column>
  </el-table>
</template>

<script setup>
import { accessoryTypeLabel } from '../utils/labels'

defineProps({
  rows: { type: Array, default: () => [] }
})
</script>
