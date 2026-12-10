import request from '@/utils/request'

export function listChapters(bookId) {
  return request.get('/chapters', { params: { bookId } })
}

export function createChapter(data) {
  return request.post('/chapters', data)
}

export function updateChapter(id, data) {
  return request.put(`/chapters/${id}`, data)
}

export function deleteChapter(id) {
  return request.delete(`/chapters/${id}`)
}
