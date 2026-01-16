import request from '@/utils/request'

export const audit = {
  getLogs: (params) => 
    request.get('/audit/logs', { params })
}
