import request from '@/utils/request'

export const topicAPI = {
  getTopicList() {
    return request.get('/topic/list')
  },
  
  getTopicDetail(id) {
    return request.get(`/topic/detail/${id}`)
  }
}
