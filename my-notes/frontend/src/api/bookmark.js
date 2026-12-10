import request from '@/utils/request'

export function listBookmarks(params) {
  return request.get('/bookmarks', { params })
}

export function getBookmark(id) {
  return request.get(`/bookmarks/${id}`)
}

export function createBookmark(data) {
  return request.post('/bookmarks', data)
}

export function updateBookmark(id, data) {
  return request.put(`/bookmarks/${id}`, data)
}

export function deleteBookmark(id) {
  return request.delete(`/bookmarks/${id}`)
}

export function recrawlBookmark(id) {
  return request.post(`/bookmarks/${id}/recrawl`)
}

export function listHighlights(bookmarkId) {
  return request.get(`/bookmarks/${bookmarkId}/highlights`)
}

export function addHighlight(bookmarkId, data) {
  return request.post(`/bookmarks/${bookmarkId}/highlights`, data)
}

export function deleteHighlight(bookmarkId, highlightId) {
  return request.delete(`/bookmarks/${bookmarkId}/highlights/${highlightId}`)
}

export function listLinkedPages(bookmarkId) {
  return request.get(`/bookmarks/${bookmarkId}/pages`)
}

export function linkPage(bookmarkId, pageId) {
  return request.post(`/bookmarks/${bookmarkId}/pages`, { pageId })
}

export function unlinkPage(bookmarkId, pageId) {
  return request.delete(`/bookmarks/${bookmarkId}/pages/${pageId}`)
}

export function sinkBookmarkToBook(bookmarkId, data) {
  return request.post(`/bookmarks/${bookmarkId}/sink-to-book`, data)
}
