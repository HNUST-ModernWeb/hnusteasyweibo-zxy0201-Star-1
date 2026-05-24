import request from '@/utils/request'

export const postAPI = {
  createPost(data) {
    return request.post('/post/create', data)
  },
  
  updatePost(id, data) {
    return request.put(`/post/update/${id}`, data)
  },
  
  deletePost(id) {
    return request.delete(`/post/delete/${id}`)
  },
  
  getPostDetail(id) {
    return request.get(`/post/detail/${id}`)
  },
  
  getPostList(params) {
    return request.get('/post/list', { params })
  },
  
  getUserPosts(userId, params) {
    return request.get(`/post/user/${userId}`, { params })
  },
  
  getMyPosts(params) {
    return request.get('/post/my', { params })
  }
}
