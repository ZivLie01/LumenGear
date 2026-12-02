<template>
  <StatusChip :kind="kind" :status="value" />
</template>

<script setup>
import StatusChip from './ui/StatusChip.vue'

defineProps({
  kind: { type: String, default: 'request' },
  value: { type: String, default: '' }
})
</script>
