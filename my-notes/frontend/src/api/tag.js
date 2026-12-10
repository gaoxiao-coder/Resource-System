import request from '@/utils/request'

export function listTags() {
  return request.get('/tags')
}

export function createTag(data) {
  return request.post('/tags', data)
}

export function updateTag(id, data) {
  return request.put(`/tags/${id}`, data)
}

export function deleteTag(id) {
  return request.delete(`/tags/${id}`)
}

export function bindTags(data) {
  return request.post('/tags/bind', data)
}

export function listTagsByTarget(targetType, targetId) {
  return request.get('/tags/by-target', { params: { targetType, targetId } })
}

export function replaceTags(data) {
  return request.post('/tags/replace', data)
}

export function listTagTargets(tagId) {
  return request.get(`/tags/${tagId}/targets`)
}

export function unbindTag(targetType, targetId, tagId) {
  return request.delete('/tags/unbind', { params: { targetType, targetId, tagId } })
}
