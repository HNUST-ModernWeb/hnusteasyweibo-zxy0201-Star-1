import request from '@/utils/request'

export const commentAPI = {
  createComment(postId, data) {
    return request.post(`/comment/create/${postId}`, data)
  },
  
  deleteComment(id) {
    return request.delete(`/comment/delete/${id}`)
  },
  
  getPostComments(postId) {
    return request.get(`/comment/post/${postId}`)
  },
  
  getMyComments() {
    return request.get('/comment/my')
  },

  getCommentReplies(commentId) {
    return request.get(`/comment/replies/${commentId}`)
  },

  getCommentTree(postId) {
    return request.get(`/comment/tree/${postId}`)
  }
}
