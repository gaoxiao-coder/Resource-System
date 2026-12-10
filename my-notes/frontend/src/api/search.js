import request from '@/utils/request'

export function search(q, limit = 20) {
  return request.get('/search', { params: { q, limit } })
}
