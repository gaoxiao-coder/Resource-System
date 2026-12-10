import { getToken } from '@/utils/auth'

/**
 * 将存储 key / 绝对 URL 转为可在 img、iframe 中加载的地址（带 token）。
 */
export function toViewUrl(keyOrUrl) {
  if (!keyOrUrl) return ''
  const value = String(keyOrUrl).trim()
  if (!value) return ''
  if (value.startsWith('http://') || value.startsWith('https://') || value.startsWith('data:')) {
    return value
  }
  const token = getToken() || ''
  if (value.startsWith('/api/')) {
    const join = value.includes('?') ? '&' : '?'
    return token ? `${value}${join}token=${encodeURIComponent(token)}` : value
  }
  return `/api/v1/storage/view?key=${encodeURIComponent(value)}&token=${encodeURIComponent(token)}`
}

export function bookmarkSnapshotUrl(bookmarkId) {
  const token = getToken() || ''
  return `/api/v1/bookmarks/${bookmarkId}/snapshot?token=${encodeURIComponent(token)}`
}
