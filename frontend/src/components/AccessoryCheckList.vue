<template>
  <div class="stack">
    <CheckRow
      v-for="row in rows"
      :key="row.id"
      :ok="row.actualQuantity === row.expectedQuantity"
      :bad="row.actualQuantity !== row.expectedQuantity"
      :label="row.name"
      :meta="accessoryTypeLabel[row.accessoryType] || row.accessoryType"
    >
      <template #aside>
        <span>应有 {{ row.expectedQuantity }}</span>
        <input
          class="qty"
          type="number"
          min="0"
          max="99"
          :aria-label="`${row.name}实点数量`"
          :value="row.actualQuantity"
          @input="row.actualQuantity = Number($event.target.value)"
        />
      </template>
    </CheckRow>
    <p v-if="!rows.length" class="muted">该器材档案未登记配件。</p>
  </div>
</template>

<script setup>
import CheckRow from './ui/CheckRow.vue'
import { accessoryTypeLabel } from '../utils/labels'

defineProps({
  rows: { type: Array, required: true }
})
</script>
