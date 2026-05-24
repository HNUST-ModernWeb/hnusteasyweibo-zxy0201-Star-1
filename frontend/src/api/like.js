import request from '@/utils/request'

export const likeAPI = {
  toggleLike(targetType, targetId) {
    return request.post('/like/toggle', null, {
      params: { targetType, targetId }
    })
  },
  
  checkLike(targetType, targetId) {
    return request.get('/like/check', {
      params: { targetType, targetId }
    })
  }
}
