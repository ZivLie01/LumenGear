<template>
  <div class="stack">
    <ScanFrame>
      <div id="qr-reader" />
    </ScanFrame>
    <label class="field">
      手动输入编号
      <input
        class="lg-control"
        :value="payload"
        placeholder="扫描结果会填到这里，也可以直接粘贴，例如 LUMENGEAR:GEAR:lg-seed-a7m4"
        @input="payload = $event.target.value"
      />
    </label>
    <div class="row">
      <button v-if="!scanning" class="btn tonal" type="button" @click="start">打开摄像头扫描</button>
      <button v-else class="btn tonal" type="button" @click="stop">停止扫描</button>
      <button class="btn filled" type="button" :disabled="!payload.trim()" @click="$emit('recognize', payload.trim())">识别二维码</button>
    </div>
    <p v-if="error" class="muted">{{ error }}</p>
  </div>
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { Html5Qrcode } from 'html5-qrcode'
import ScanFrame from './ui/ScanFrame.vue'

const payload = defineModel({ type: String, default: '' })
defineEmits(['recognize'])

const scanning = ref(false)
const error = ref('')
let scanner = null

async function start() {
  error.value = ''
  scanning.value = true
  scanner = new Html5Qrcode('qr-reader')
  try {
    await scanner.start(
      { facingMode: 'environment' },
      { fps: 8, qrbox: 220 },
      async (text) => {
        payload.value = text
        await stop()
      }
    )
  } catch {
    error.value = '无法打开摄像头，请改为粘贴二维码内容。'
    scanning.value = false
  }
}

async function stop() {
  if (scanner) {
    try {
      if (scanner.isScanning) await scanner.stop()
      scanner.clear()
    } catch {
      /* already stopped */
    }
  }
  scanning.value = false
}

onBeforeUnmount(stop)
</script>
