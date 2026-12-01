import { reactive } from 'vue'

export const snackbar = reactive({
  message: '',
  visible: false
})

let timer = 0

export function showMessage(message) {
  snackbar.message = message
  snackbar.visible = true
  window.clearTimeout(timer)
  timer = window.setTimeout(() => {
    snackbar.visible = false
  }, 4000)
}
