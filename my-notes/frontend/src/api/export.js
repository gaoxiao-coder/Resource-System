import request from '@/utils/request'

export function exportLibraryZip() {
  return request.get('/export/library.zip', {
    responseType: 'blob',
  })
}
