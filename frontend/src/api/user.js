import request from '@/utils/request'

export const userAPI = {
  login(data) {
    return request.post('/user/login', data)
  },
  
  register(data) {
    return request.post('/user/register', data)
  },
  
  getUserInfo() {
    return request.get('/user/info')
  },
  
  getUserInfoById(id) {
    return request.get(`/user/info/${id}`)
  },
  
  updateUser(data) {
    return request.put('/user/update', data)
  },
  
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/user/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },
  
  getAllUsers() {
    return request.get('/user/list')
  },
  
  banUser(userId) {
    return request.post(`/user/ban/${userId}`)
  },
  
  unbanUser(userId) {
    return request.post(`/user/unban/${userId}`)
  }
}
