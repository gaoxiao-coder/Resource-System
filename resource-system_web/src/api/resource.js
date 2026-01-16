import request from '@/utils/request'

export const resource = {
  getList: (params) => 
    request.get('/resources', { params }),
  
  getById: (id) => 
    request.get(`/resources/${id}`),
  
  create: (data) => 
    request.post('/resources', data),
  
  update: (id, data) => 
    request.put(`/resources/${id}`, data),
  
  delete: (id) => 
    request.delete(`/resources/${id}`),
  
  updateStatus: (id, status) => 
    request.put(`/resources/${id}/status`, null, { params: { status } }),
  
  getByType: (type) => 
    request.get(`/resources/type/${type}`)
}
