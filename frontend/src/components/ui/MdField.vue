<template>
  <label class="md-field">
    <span class="md-field__label">{{ label }}</span>
    <textarea
      v-if="multiline"
      class="md-field__control"
      :rows="rows"
      :value="modelValue"
      :placeholder="placeholder"
      :disabled="disabled"
      :maxlength="maxlength"
      @input="onInput"
    />
    <input
      v-else
      class="md-field__control"
      :type="shownType"
      :value="modelValue"
      :placeholder="placeholder"
      :disabled="disabled"
      :autocomplete="autocomplete"
      :min="min"
      :max="max"
      :step="step"
      @input="onInput"
    />
    <button
      v-if="type === 'password'"
      class="md-btn md-btn--text md-field__reveal"
      type="button"
      @click="revealed = !revealed"
    >
      {{ revealed ? '隐藏密码' : '显示密码' }}
    </button>
  </label>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  label: { type: String, required: true },
  modelValue: { type: [String, Number], default: '' },
  type: { type: String, default: 'text' },
  multiline: { type: Boolean, default: false },
  rows: { type: Number, default: 3 },
  placeholder: { type: String, default: '' },
  disabled: { type: Boolean, default: false },
  autocomplete: { type: String, default: 'off' },
  min: { type: [String, Number], default: undefined },
  max: { type: [String, Number], default: undefined },
  step: { type: [String, Number], default: undefined },
  maxlength: { type: [String, Number], default: undefined },
  numeric: { type: Boolean, default: false }
})

const emit = defineEmits(['update:modelValue'])
const revealed = ref(false)
const shownType = computed(() => (props.type === 'password' && revealed.value ? 'text' : props.type))

function onInput(event) {
  const raw = event.target.value
  emit('update:modelValue', props.numeric ? Number(raw) : raw)
}
</script>
