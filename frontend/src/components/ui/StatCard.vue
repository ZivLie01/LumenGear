<template>
  <article class="stat" :class="variant">
    <span v-if="corner" class="corner" aria-hidden="true" />
    <span class="k">{{ k }}</span>
    <div class="v num">{{ value }}<small v-if="unit">{{ unit }}</small></div>
    <div v-if="hint" class="d">{{ hint }}</div>
  </article>
</template>

<script setup>
defineProps({
  k: { type: String, required: true },
  value: { type: [String, Number], required: true },
  unit: { type: String, default: '' },
  hint: { type: String, default: '' },
  variant: { type: String, default: '' },
  corner: { type: Boolean, default: false }
})
</script>
