export function applySystemTheme() {
  const dark = window.matchMedia('(prefers-color-scheme: dark)').matches
  if (dark) document.documentElement.setAttribute('data-theme', 'dark')
  else document.documentElement.removeAttribute('data-theme')
}

export function bindSystemTheme() {
  applySystemTheme()
  const media = window.matchMedia('(prefers-color-scheme: dark)')
  media.addEventListener('change', applySystemTheme)
}
