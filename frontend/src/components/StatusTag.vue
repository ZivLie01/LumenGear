<template>
  <span class="md-chip" :class="tone">{{ text }}</span>
</template>

<script setup>
import { computed } from 'vue'
import { gearStatusLabel, requestStatusLabel } from '../utils/labels'

const props = defineProps({
  kind: { type: String, default: 'request' },
  value: { type: String, default: '' }
})

const text = computed(() => {
  const map = props.kind === 'gear' ? gearStatusLabel : requestStatusLabel
  return map[props.value] || props.value || '—'
})

const tone = computed(() => {
  const good = ['AVAILABLE', 'APPROVED', 'RETURNED']
  const bad = ['DAMAGED', 'OVERDUE', 'REJECTED']
  const warn = ['PENDING', 'RESERVED']
  const info = ['CHECKED_OUT']
  if (good.includes(props.value)) return 'md-chip--good'
  if (bad.includes(props.value)) return 'md-chip--bad'
  if (warn.includes(props.value)) return 'md-chip--warn'
  if (info.includes(props.value)) return 'md-chip--info'
  return ''
})
</script>
