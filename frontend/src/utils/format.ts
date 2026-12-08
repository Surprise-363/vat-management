import dayjs from 'dayjs'

export function money(value: any) {
  const n = Number(value || 0)
  return n.toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

export function wan(value: any) {
  const n = Number(value || 0)
  if (Math.abs(n) >= 100000000) return (n / 100000000).toFixed(2) + ' 亿'
  if (Math.abs(n) >= 10000) {
    const v = n / 10000
    return (Number.isInteger(v) ? v : v.toFixed(1)) + ' 万'
  }
  return n.toLocaleString('zh-CN')
}

export function dt(value?: string | null) {
  return value ? dayjs(value).format('YYYY-MM-DD HH:mm') : '—'
}

export function day(value?: string | null) {
  return value ? dayjs(value).format('YYYY-MM-DD') : '—'
}

export function relative(value?: string | null) {
  if (!value) return '—'
  const target = dayjs(value)
  const diffHours = dayjs().diff(target, 'hour')
  if (diffHours < 1) return '刚刚'
  if (diffHours < 24) return `${diffHours} 小时前`
  const diffDays = dayjs().diff(target, 'day')
  if (diffDays === 1) return '昨天'
  if (diffDays < 30) return `${diffDays} 天前`
  return target.format('YYYY-MM-DD')
}

export function initials(name?: string | null) {
  return (name || '?').trim().slice(0, 1).toUpperCase()
}

export function monthLabel(value?: string | null) {
  if (!value) return '—'
  const parts = String(value).split('-')
  return parts.length > 1 ? `${Number(parts[1])}月` : value
}