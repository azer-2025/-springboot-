export function formatDate(value, withTime = false) {
  if (!value) {
    return '--'
  }
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) {
    return value
  }
  const pad = (num) => String(num).padStart(2, '0')
  const base = `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
  if (!withTime) {
    return base
  }
  return `${base} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export function formatMoney(value) {
  const amount = Number(value || 0)
  return `¥${amount.toFixed(2)}`
}

export function resolveFileUrl(path) {
  if (!path) {
    return ''
  }
  if (/^https?:\/\//.test(path)) {
    return path
  }
  const prefix = import.meta.env.VITE_FILE_BASE_URL || ''
  if (!prefix) {
    return `${import.meta.env.VITE_APP_BASE_API}${path}`
  }
  return `${prefix}${path}`
}
