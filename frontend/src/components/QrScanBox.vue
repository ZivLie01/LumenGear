<template>
  <div class="stack">
    <el-input
      v-model="payload"
      type="textarea"
      :rows="3"
      placeholder="扫描结果会填到这里，也可以直接粘贴，例如 LUMENGEAR:GEAR:lg-seed-a7m4"
    />
    <div class="row-actions">
      <el-button v-if="!scanning" @click="start">打开摄像头扫描</el-button>
      <el-button v-else @click="stop">停止扫描</el-button>
      <el-button type="primary" :disabled="!payload.trim()" @click="$emit('recognize', payload.trim())">识别二维码</el-button>
    </div>
    <p v-if="error" class="muted">{{ error }}</p>
    <div id="qr-reader" />
  </div>
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { Html5Qrcode } from 'html5-qrcode'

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
