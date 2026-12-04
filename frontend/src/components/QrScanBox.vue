<template>
  <div class="stack">
    <ScanFrame>
      <div id="qr-reader" />
    </ScanFrame>
    <input
      ref="fileInput"
      type="file"
      accept="image/*"
      capture="environment"
      style="display: none"
      @change="onFilePicked"
    />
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
      <button v-if="!scanning" class="btn tonal" type="button" :disabled="decodingFile" @click="start">
        打开摄像头扫描
      </button>
      <button v-else class="btn tonal" type="button" @click="stop">停止扫描</button>
      <button class="btn tonal" type="button" :disabled="decodingFile" @click="pickImage">
        {{ decodingFile ? '正在识别图片' : '拍照 / 选图识别' }}
      </button>
      <button class="btn filled" type="button" :disabled="!payload.trim()" @click="emit('recognize', payload.trim())">
        识别二维码
      </button>
    </div>
    <p v-if="!isSecureContext" class="xs muted">
      当前为非 HTTPS 环境，浏览器限制开启实时摄像头；可直接点击「拍照 / 选图识别」拍摄纸质标签，或粘贴编号。
    </p>
    <p v-if="error" class="muted">{{ error }}</p>
  </div>
</template>

<script setup>
import { onBeforeUnmount, ref } from 'vue'
import { Html5Qrcode } from 'html5-qrcode'
import ScanFrame from './ui/ScanFrame.vue'

const payload = defineModel({ type: String, default: '' })
const emit = defineEmits(['recognize'])

const isSecureContext = typeof window === 'undefined' ? true : window.isSecureContext
const fileInput = ref(null)
const scanning = ref(false)
const decodingFile = ref(false)
const error = ref('')
let scanner = null

async function start() {
  error.value = ''
  if (!isSecureContext) {
    error.value = '非 HTTPS 环境下无法开启实时摄像头，请使用「拍照 / 选图识别」或手动粘贴。'
    return
  }
  await stop()
  scanning.value = true
  scanner = new Html5Qrcode('qr-reader')
  try {
    await scanner.start(
      { facingMode: 'environment' },
      { fps: 8, qrbox: 220 },
      async (text) => {
        payload.value = text
        await stop()
        if (text && text.trim()) {
          emit('recognize', text.trim())
        }
      }
    )
  } catch {
    error.value = '无法打开摄像头，请改用「拍照 / 选图识别」或粘贴二维码内容。'
    scanning.value = false
  }
}

function pickImage() {
  error.value = ''
  fileInput.value?.click()
}

async function onFilePicked(event) {
  const file = event.target.files?.[0]
  event.target.value = ''
  if (!file) return
  error.value = ''
  decodingFile.value = true
  await stop()
  const fileScanner = new Html5Qrcode('qr-reader')
  try {
    const decoded = await fileScanner.scanFile(file, false)
    payload.value = decoded
    if (decoded && decoded.trim()) {
      emit('recognize', decoded.trim())
    }
  } catch {
    error.value = '未能在图片中识别到有效二维码，请对准二维码重新拍摄或直接粘贴编号。'
  } finally {
    try {
      fileScanner.clear()
    } catch {
      /* ignore */
    }
    decodingFile.value = false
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
    scanner = null
  }
  scanning.value = false
}

onBeforeUnmount(stop)
</script>
