<template>
  <div class="info">
    <div v-for="item in items" :key="item.label" :class="{ sig: item.signal }">
      <small>{{ item.label }}</small>
      <b :class="{ num: item.numeric !== false }">{{ item.value }}</b>
    </div>
  </div>
</template>

<script setup>
defineProps({
  items: { type: Array, default: () => [] }
})
</script>
