<template>
  <div class="check" :class="{ bad: !ok }">
    <span class="bx" :class="{ no: !ok && !bad }">
      <AppIcon v-if="ok" name="tick" sm />
      <AppIcon v-else-if="bad" name="cross" sm />
    </span>
    <span>
      <span v-if="meta" class="mono xs">{{ meta }} · </span>{{ label }}
    </span>
    <span class="r"><slot name="aside" /></span>
  </div>
</template>

<script setup>
import AppIcon from './AppIcon.vue'

defineProps({
  label: { type: String, required: true },
  meta: { type: String, default: '' },
  ok: { type: Boolean, default: false },
  bad: { type: Boolean, default: false }
})
</script>
