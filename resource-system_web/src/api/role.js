import request from '@/utils/request'

export const role = {
  getList: (params) => 
    request.get('/roles', { params }),

  getById: (id) => 
    request.get(`/roles/${id}`),
  
  create: (data) => 
    request.post('/roles', data),

  update: (id, data) => 
    request.put(`/roles/${id}`, data),

  delete: (id) => 
    request.delete(`/roles/${id}`)
}
