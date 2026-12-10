import request from '@/utils/request'

export function listBooks(shelfId) {
  return request.get('/books', { params: { shelfId } })
}

export function getBook(id) {
  return request.get(`/books/${id}`)
}

export function createBook(data) {
  return request.post('/books', data)
}

export function updateBook(id, data) {
  return request.put(`/books/${id}`, data)
}

export function deleteBook(id) {
  return request.delete(`/books/${id}`)
}

export function uploadBookCover(id, file) {
  const form = new FormData()
  form.append('file', file)
  return request.post(`/books/${id}/cover`, form, {
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}
