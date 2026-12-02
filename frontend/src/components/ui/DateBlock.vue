<template>
  <span class="dblock" :class="[variant, size]">
    <span class="ym">{{ yearMonth }}</span>
    <span class="d">{{ day }}<small>日</small></span>
    <span class="wk">{{ line }}</span>
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { formatDate, weekday } from '../../utils/date'

const props = defineProps({
  date: { type: [String, Number, Date], default: '' },
  role: { type: String, default: '' },
  variant: { type: String, default: '' },
  size: { type: String, default: '' }
})

const formatted = computed(() => formatDate(props.date))
const parts = computed(() => formatted.value.match(/^(\d{4}年\d{2}月)(\d{2})日$/))
const yearMonth = computed(() => parts.value?.[1] || formatted.value)
const day = computed(() => parts.value?.[2] || '—')
const line = computed(() => [weekday(props.date), props.role].filter(Boolean).join(' · '))
</script>
