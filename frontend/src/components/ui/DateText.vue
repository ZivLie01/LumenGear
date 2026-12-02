<template>
  <span v-if="!match" class="muted">{{ formatted }}</span>
  <span v-else class="date">
    {{ match[1] }}<em>年</em>{{ match[2] }}<em>月</em>{{ match[3] }}<em>日</em><span v-if="match[4]" class="date-time"> {{ match[4] }}</span>
  </span>
</template>

<script setup>
import { computed } from 'vue'
import { formatDate, formatDateTime } from '../../utils/date'

const props = defineProps({
  value: { type: [String, Number, Date], default: '' },
  withTime: { type: Boolean, default: false }
})

const formatted = computed(() => (props.withTime ? formatDateTime(props.value) : formatDate(props.value)))
const match = computed(() => formatted.value.match(/^(\d{4})年(\d{2})月(\d{2})日(?: (\d{2}:\d{2}))?$/))
</script>
