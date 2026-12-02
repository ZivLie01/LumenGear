<template>
  <span class="strip" :class="{ plain }"><slot /></span>
</template>

<script setup>
defineProps({
  plain: { type: Boolean, default: false }
})
</script>
