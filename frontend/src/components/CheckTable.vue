<template>
  <div class="md-table-wrap">
    <table class="tbl">
      <thead>
        <tr>
          <th scope="col">类型</th>
          <th scope="col">配件</th>
          <th scope="col">应有</th>
          <th scope="col">实点</th>
          <th scope="col">结果</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="row.accessoryId || row.accessoryName" :class="{ warn: row.matched === false }">
          <td data-label="类型">{{ accessoryTypeLabel[row.accessoryType] }}</td>
          <td data-label="配件">{{ row.accessoryName }}</td>
          <td class="num" data-label="应有">{{ row.expectedQuantity }}</td>
          <td class="num" data-label="实点">{{ row.actualQuantity }}</td>
          <td data-label="结果">{{ row.matched ? '一致' : '不符' }}</td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { accessoryTypeLabel } from '../utils/labels'

defineProps({
  rows: { type: Array, default: () => [] }
})
</script>
