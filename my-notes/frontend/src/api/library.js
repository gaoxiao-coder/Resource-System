import request from '@/utils/request'

export function getLibraryTree() {
  return request.get('/library/tree')
}
