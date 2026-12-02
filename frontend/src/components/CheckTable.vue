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
          <td>{{ accessoryTypeLabel[row.accessoryType] }}</td>
          <td>{{ row.accessoryName }}</td>
          <td class="num">{{ row.expectedQuantity }}</td>
          <td class="num">{{ row.actualQuantity }}</td>
          <td>{{ row.matched ? '一致' : '不符' }}</td>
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
