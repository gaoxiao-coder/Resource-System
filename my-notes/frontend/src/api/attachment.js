import request from '@/utils/request'

export function listAttachments(bizType, bizId) {
  return request.get('/attachments', { params: { bizType, bizId } })
}

export function uploadAttachment(bizType, bizId, file) {
  const form = new FormData()
  form.append('file', file)
  return request.post('/attachments/upload', form, {
    params: { bizType, bizId },
    headers: { 'Content-Type': 'multipart/form-data' },
  })
}

export function deleteAttachment(id) {
  return request.delete(`/attachments/${id}`)
}
