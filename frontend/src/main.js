import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'
import { bindSystemTheme } from './utils/theme'
import '@fontsource/noto-sans-sc/chinese-simplified-400.css'
import '@fontsource/noto-sans-sc/chinese-simplified-500.css'
import '@fontsource/noto-sans-sc/chinese-simplified-700.css'
import './styles/fonts.css'
import './styles/fonts-cjk.css'
import './styles/tokens.css'
import './styles.css'

bindSystemTheme()

const app = createApp(App)
app.use(createPinia())
useAuthStore().hydrate()
app.use(router)
app.mount('#app')
