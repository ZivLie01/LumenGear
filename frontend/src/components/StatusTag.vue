<template>
  <el-tag :type="tagType" effect="plain">{{ text }}</el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { gearStatusLabel, gearTagType, requestStatusLabel, requestTagType } from '../utils/labels'

const props = defineProps({
  kind: { type: String, default: 'request' },
  value: { type: String, default: '' }
})

const text = computed(() => {
  const map = props.kind === 'gear' ? gearStatusLabel : requestStatusLabel
  return map[props.value] || props.value || '—'
})

const tagType = computed(() => (props.kind === 'gear' ? gearTagType(props.value) : requestTagType(props.value)))
</script>
