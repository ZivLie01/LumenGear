<template>
  <span class="st" :class="variant">{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { gearStatusLabel, reminderStatusLabel, requestStatusLabel } from '../../utils/labels'

const props = defineProps({
  status: { type: String, default: '' },
  kind: { type: String, default: 'request' },
  label: { type: String, default: '' }
})

const variantOf = {
  AVAILABLE: 'avail',
  RESERVED: 'pend',
  CHECKED_OUT: 'out',
  DAMAGED: 'mnt',
  RETIRED: 'done',
  PENDING: 'pend',
  APPROVED: 'hold',
  REJECTED: 'rej',
  CANCELLED: 'done',
  OVERDUE: 'over',
  RETURNED: 'done',
  OPEN: 'over',
  ACKNOWLEDGED: 'done'
}

const text = computed(() => {
  if (props.label) return props.label
  const map = props.kind === 'gear'
    ? gearStatusLabel
    : props.kind === 'reminder'
      ? reminderStatusLabel
      : requestStatusLabel
  return map[props.status] || props.status || '—'
})

const variant = computed(() => variantOf[props.status] || 'done')
</script>
