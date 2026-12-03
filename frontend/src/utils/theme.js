import { ref } from 'vue'

const STORAGE_KEY = 'lg-theme'
const media = typeof window !== 'undefined' ? window.matchMedia('(prefers-color-scheme: dark)') : null

export const isDarkTheme = ref(false)

function readStored() {
  try {
    const val = localStorage.getItem(STORAGE_KEY)
    return val === 'dark' || val === 'light' ? val : null
  } catch {
    return null
  }
}

export function applyTheme() {
  const stored = readStored()
  const systemDark = Boolean(media?.matches)
  const dark = stored ? stored === 'dark' : systemDark

  isDarkTheme.value = dark
  if (dark) document.documentElement.setAttribute('data-theme', 'dark')
  else document.documentElement.removeAttribute('data-theme')

  const meta = document.querySelector('meta[name="color-scheme"]')
  if (meta) meta.content = stored ?? 'light dark'
}

export function toggleTheme() {
  const target = isDarkTheme.value ? 'light' : 'dark'
  const systemTarget = media?.matches ? 'dark' : 'light'
  try {
    if (target === systemTarget) localStorage.removeItem(STORAGE_KEY)
    else localStorage.setItem(STORAGE_KEY, target)
  } catch {
    /* ignore storage block */
  }
  applyTheme()
}

export function bindSystemTheme() {
  applyTheme()
  media?.addEventListener('change', applyTheme)
  window.addEventListener('storage', (event) => {
    if (event.key === STORAGE_KEY) applyTheme()
  })
}
