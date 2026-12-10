import request from '@/utils/request'

export function listPages(bookId, chapterId) {
  return request.get('/pages', { params: { bookId, chapterId } })
}

export function listPagesByTag(tagId) {
  return request.get('/pages/by-tag', { params: { tagId } })
}

export function getPage(id) {
  return request.get(`/pages/${id}`)
}

export function listPageVersions(id) {
  return request.get(`/pages/${id}/versions`)
}

export function createPage(data) {
  return request.post('/pages', data)
}

export function updatePage(id, data) {
  return request.put(`/pages/${id}`, data)
}

export function deletePage(id) {
  return request.delete(`/pages/${id}`)
}
