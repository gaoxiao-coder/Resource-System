import request from '@/utils/request'

export function listGalleryBooks(params) {
  return request.get('/gallery/books', { params })
}
