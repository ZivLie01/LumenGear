const TZ = 'Asia/Hong_Kong'

const WEEKDAYS = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
const WEEKDAY_INDEX = { Sun: 0, Mon: 1, Tue: 2, Wed: 3, Thu: 4, Fri: 5, Sat: 6 }

export function parseDate(value) {
  if (value == null || value === '') return null
  if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : value
  const raw = String(value).trim()
  if (!raw) return null
  if (/[zZ]$|[+-]\d{2}:?\d{2}$/.test(raw)) {
    const date = new Date(raw)
    return Number.isNaN(date.getTime()) ? null : date
  }
  const normalized = raw.replace(' ', 'T')
  const withTime = normalized.includes('T') ? normalized : `${normalized}T00:00:00`
  const date = new Date(`${withTime}+08:00`)
  return Number.isNaN(date.getTime()) ? null : date
}

export function dateParts(value) {
  const date = parseDate(value)
  if (!date) return null
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: TZ,
    hourCycle: 'h23',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    weekday: 'short'
  }).formatToParts(date)
  const read = (type) => parts.find((item) => item.type === type)?.value || ''
  let hour = read('hour')
  if (hour === '24') hour = '00'
  return {
    year: read('year'),
    month: read('month'),
    day: read('day'),
    hour,
    minute: read('minute'),
    weekday: WEEKDAYS[WEEKDAY_INDEX[read('weekday')]] || ''
  }
}

export function formatDate(value) {
  const parts = dateParts(value)
  if (!parts) return '—'
  return `${parts.year}年${parts.month}月${parts.day}日`
}

export function formatDateTime(value) {
  const parts = dateParts(value)
  if (!parts) return '—'
  return `${parts.year}年${parts.month}月${parts.day}日 ${parts.hour}:${parts.minute}`
}

export function weekday(value) {
  return dateParts(value)?.weekday || ''
}

export function overdueDayCount(value, now = new Date()) {
  const due = dateParts(value)
  const today = dateParts(now)
  if (!due || !today) return 0
  const dueUtc = Date.UTC(Number(due.year), Number(due.month) - 1, Number(due.day))
  const nowUtc = Date.UTC(Number(today.year), Number(today.month) - 1, Number(today.day))
  const diff = Math.round((nowUtc - dueUtc) / 86400000)
  return diff > 0 ? diff : 0
}

export function formatProseDates(text) {
  if (!text) return ''
  return String(text).replace(/\d{4}-\d{2}-\d{2}(?:[ T]\d{2}:\d{2}(?::\d{2})?)?/g, (token) => (
    token.includes(':') ? formatDateTime(token) : formatDate(token)
  ))
}
