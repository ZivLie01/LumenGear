<template>
  <div class="md-table-wrap">
    <table class="md-table">
      <thead>
        <tr>
          <th scope="col">类型</th>
          <th scope="col">配件</th>
          <th scope="col">应有</th>
          <th scope="col">实点</th>
          <th scope="col">核对</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="row in rows" :key="row.id">
          <td>{{ accessoryTypeLabel[row.accessoryType] || row.accessoryType }}</td>
          <td>{{ row.name }}</td>
          <td>{{ row.expectedQuantity }}</td>
          <td>
            <input
              class="qty"
              type="number"
              min="0"
              max="99"
              :aria-label="`${row.name}实点数量`"
              :value="row.actualQuantity"
              @input="row.actualQuantity = Number($event.target.value)"
            />
          </td>
          <td>
            <span class="md-chip" :class="row.actualQuantity === row.expectedQuantity ? 'md-chip--good' : 'md-chip--bad'">
              {{ row.actualQuantity === row.expectedQuantity ? '一致' : '不符' }}
            </span>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
  <p v-if="!rows.length" class="muted">该器材档案未登记配件。</p>
</template>

<script setup>
import { accessoryTypeLabel } from '../utils/labels'

defineProps({
  rows: { type: Array, required: true }
})
</script>
