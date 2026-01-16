import request from '@/utils/request'

export const auth = {
  login: (username, password) => 
    request.post('/auth/login', { username, password }),
  
  register: (data) => 
    request.post('/auth/register', data),
  
  logout: () => 
    request.post('/auth/logout'),
  
  refreshToken: (token) => 
    request.post('/auth/refresh', null, {
      headers: { Authorization: `Bearer ${token}` }
    })
}
