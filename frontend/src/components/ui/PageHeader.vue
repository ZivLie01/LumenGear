<template>
  <header class="ph">
    <div class="grow">
      <LabelStrip>{{ kicker }}</LabelStrip>
      <h1 class="h1"><span class="bk">「</span>{{ title }}<span class="bk">」</span></h1>
      <p v-if="subtitle || $slots.subtitle" class="sub">
        <slot name="subtitle">{{ subtitle }}</slot>
      </p>
    </div>
    <slot />
  </header>
</template>

<script setup>
import LabelStrip from './LabelStrip.vue'

defineProps({
  kicker: { type: String, required: true },
  title: { type: String, required: true },
  subtitle: { type: String, default: '' }
})
</script>
