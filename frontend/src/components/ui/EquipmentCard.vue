<template>
  <article class="eq" :class="{ mnt: muted }">
    <div class="ph-img">
      <svg class="reg" viewBox="0 0 100 100" preserveAspectRatio="none" aria-hidden="true">
        <path d="M0 8V0h8M92 0h8v8M100 92v8h-8M8 100H0v-8" fill="none" stroke="currentColor" stroke-width="1.4" />
      </svg>
      <StatusChip kind="gear" :status="item.status" />
      <GearArt :category="item.category" :name="item.name" />
      <span class="code">{{ item.assetCode }}</span>
    </div>
    <div class="body">
      <router-link class="name" :to="`/gear/${item.id}`">{{ item.name }}</router-link>
      <div class="meta">{{ item.brand }} {{ item.model }}</div>
    </div>
    <div class="foot">
      <span class="due">{{ item.location || '未填位置' }} · 配件 {{ item.accessories?.length || 0 }}</span>
      <button class="btn sm" :class="tone" type="button" @click="$emit('open')">{{ actionLabel }}</button>
    </div>
  </article>
</template>

<script setup>
import { computed } from 'vue'
import GearArt from './GearArt.vue'
import StatusChip from './StatusChip.vue'

const props = defineProps({
  item: { type: Object, required: true },
  actionLabel: { type: String, default: '查看' },
  tone: { type: String, default: 'tonal' }
})

defineEmits(['open'])

const muted = computed(() => props.item.status === 'DAMAGED' || props.item.status === 'RETIRED')
</script>
