import request from '@/utils/request'

export const search = (params) => 
  request.get('/search', { params })
