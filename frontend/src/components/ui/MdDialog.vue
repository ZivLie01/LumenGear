<template>
  <div v-if="open" class="md-scrim" @mousedown.self="close">
    <div
      ref="panel"
      class="md-dialog"
      role="dialog"
      aria-modal="true"
      :aria-labelledby="titleId"
      tabindex="-1"
    >
      <h2 :id="titleId" class="md-dialog__title">{{ title }}</h2>
      <div class="md-dialog__body">
        <slot />
      </div>
      <div class="md-dialog__actions">
        <slot name="actions" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, ref, useId, watch } from 'vue'

const open = defineModel('open', { type: Boolean, default: false })
defineProps({ title: { type: String, default: '' } })

const titleId = useId()
const panel = ref(null)
let previous = null

function close() {
  open.value = false
}

function onKey(event) {
  if (event.key === 'Escape') close()
}

watch(open, async (value) => {
  if (value) {
    previous = document.activeElement
    window.addEventListener('keydown', onKey)
    await nextTick()
    panel.value?.focus()
  } else {
    window.removeEventListener('keydown', onKey)
    if (previous instanceof HTMLElement) previous.focus()
  }
})

onBeforeUnmount(() => window.removeEventListener('keydown', onKey))
</script>
