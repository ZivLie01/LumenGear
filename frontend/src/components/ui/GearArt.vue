<template>
  <div
    v-if="!fallback"
    class="art-diorama-wrap"
    :class="{ 'is-hero': interactive }"
    :style="tiltStyle"
    @pointermove="onPointerMove"
    @pointerleave="onPointerLeave"
  >
    <img class="art art-diorama" :src="iconSrc" alt="" decoding="async" @error="fallback = true" />
  </div>
  <svg v-else class="art" viewBox="0 0 120 90" aria-hidden="true">
    <template v-if="kind === 'lens'">
      <rect x="18" y="34" width="14" height="22" rx="3" fill="#7C7674" />
      <rect x="30" y="26" width="52" height="40" rx="5" fill="#3d3736" />
      <rect x="46" y="26" width="22" height="40" fill="#2a2625" />
      <rect x="80" y="20" width="16" height="52" rx="5" fill="#2a2625" />
      <ellipse cx="96" cy="46" rx="5" ry="18" fill="#2f4b4e" />
    </template>
    <template v-else-if="kind === 'light'">
      <path d="M60 58v22M48 80h24" stroke="#4a4645" stroke-width="3" fill="none" stroke-linecap="round" />
      <path d="M34 18h52L74 42H46z" fill="#6b6462" />
      <path d="M40 20h40L70 38H50z" fill="#ECE6C5" />
      <rect x="46" y="42" width="28" height="18" rx="4" fill="#3d3736" />
    </template>
    <template v-else-if="kind === 'mic'">
      <rect x="34" y="18" width="22" height="40" rx="8" fill="#3d3736" />
      <rect x="38" y="24" width="14" height="14" rx="3" fill="#2f4b4e" />
      <path d="M30 40a16 16 0 0 0 32 0" fill="none" stroke="#4a4645" stroke-width="3" />
      <path d="M46 56v14" stroke="#4a4645" stroke-width="3" />
    </template>
    <template v-else-if="kind === 'tripod'">
      <rect x="48" y="16" width="24" height="14" rx="3" fill="#3d3736" />
      <path d="M60 30L36 78M60 30l24 48M60 30v48" stroke="#4a4645" stroke-width="3.5" fill="none" stroke-linecap="round" />
    </template>
    <template v-else-if="kind === 'gimbal'">
      <rect x="44" y="18" width="32" height="22" rx="5" fill="#332F2F" />
      <circle cx="60" cy="29" r="6" fill="#2f4b4e" />
      <path d="M28 52a32 18 0 0 1 64 0" fill="none" stroke="#4a4645" stroke-width="5" />
      <rect x="54" y="48" width="12" height="28" rx="6" fill="#3d3736" />
    </template>
    <template v-else>
      <path d="M42 32l4-8h28l4 8z" fill="#2d2928" />
      <rect x="16" y="30" width="88" height="44" rx="8" fill="#3d3736" />
      <rect x="16" y="30" width="20" height="44" rx="8" fill="#2a2625" />
      <circle cx="64" cy="52" r="16" fill="#1e1b1a" />
      <circle cx="64" cy="52" r="9" fill="#2f4b4e" />
      <circle cx="64" cy="52" r="4" fill="#1a2a2c" />
    </template>
  </svg>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import cameraIcon from '../../assets/gear-icons/camera.webp'
import gimbalIcon from '../../assets/gear-icons/gimbal.webp'
import lensIcon from '../../assets/gear-icons/lens.webp'
import lightIcon from '../../assets/gear-icons/light.webp'
import micIcon from '../../assets/gear-icons/mic.webp'
import tripodIcon from '../../assets/gear-icons/tripod.webp'
import { gearCategoryKind } from '../../utils/gearCategory'

const ICONS = {
  camera: cameraIcon,
  lens: lensIcon,
  light: lightIcon,
  gimbal: gimbalIcon,
  mic: micIcon,
  tripod: tripodIcon
}

const props = defineProps({
  category: { type: String, default: '' },
  name: { type: String, default: '' },
  interactive: { type: Boolean, default: false }
})

const kind = computed(() => gearCategoryKind(props))
const iconSrc = computed(() => ICONS[kind.value] || cameraIcon)
const fallback = ref(false)
const rx = ref(0)
const ry = ref(0)

const tiltStyle = computed(() => {
  if (!props.interactive || (!rx.value && !ry.value)) return undefined
  return {
    '--rx': `${rx.value.toFixed(2)}deg`,
    '--ry': `${ry.value.toFixed(2)}deg`
  }
})

function onPointerMove(e) {
  if (!props.interactive) return
  const rect = e.currentTarget.getBoundingClientRect()
  if (!rect.width || !rect.height) return
  const nx = (e.clientX - rect.left) / rect.width - 0.5
  const ny = (e.clientY - rect.top) / rect.height - 0.5
  rx.value = -ny * 10
  ry.value = nx * 12
}

function onPointerLeave() {
  rx.value = 0
  ry.value = 0
}

watch(kind, () => {
  fallback.value = false
})
</script>
