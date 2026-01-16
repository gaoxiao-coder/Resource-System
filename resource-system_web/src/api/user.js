import request from '@/utils/request'

export const user = {
  getById: (id) => 
    request.get(`/users/${id}`),
  
  getList: (params) => 
    request.get('/users', { params }),

  create: (data) => 
    request.post('/users', data),

  update: (id, data) => 
    request.put(`/users/${id}`, data),

  updateStatus: (id, status) => 
    request.put(`/users/${id}/status`, null, { params: { status } })
}
