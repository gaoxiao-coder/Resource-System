import request from '@/utils/request'

export function listShelves() {
  return request.get('/shelves')
}

export function getShelf(id) {
  return request.get(`/shelves/${id}`)
}

export function createShelf(data) {
  return request.post('/shelves', data)
}

export function updateShelf(id, data) {
  return request.put(`/shelves/${id}`, data)
}

export function deleteShelf(id) {
  return request.delete(`/shelves/${id}`)
}
