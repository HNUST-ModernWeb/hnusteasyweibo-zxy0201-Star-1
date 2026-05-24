<template>
  <div class="comment-item">
    <div class="comment-header" @click="goToUserProfile(comment.userId)">
      <img 
        :src="comment.avatar || 'https://www.gravatar.com/avatar/default'" 
        class="comment-avatar" 
        :alt="comment.nickname"
      />
      <div class="comment-author-info">
        <span class="comment-author">{{ comment.nickname || comment.username }}</span>
        <span class="comment-id">ID: {{ comment.userId }}</span>
      </div>
      <span class="comment-time">{{ formatDate(comment.createTime) }}</span>
    </div>
    <div class="comment-body">
      <p class="comment-content">{{ comment.content }}</p>
      <div class="comment-actions">
        <el-button
          :type="liked ? 'primary' : 'default'"
          size="small"
          @click="handleLike"
        >
          👍 {{ comment.likeCount || 0 }}
        </el-button>
        <el-button
          v-if="token"
          size="small"
          @click="toggleReply"
        >
          回复
        </el-button>
        <el-button
          v-if="token && comment.userId === userId"
          type="danger"
          size="small"
          @click="$emit('delete', comment.id)"
        >
          删除
        </el-button>
      </div>
      
      <div v-if="isReplying" class="reply-input-section">
        <el-input
          v-model="replyText"
          type="textarea"
          :rows="2"
          :placeholder="`回复 @${comment.nickname || comment.username}...`"
        />
        <div class="reply-actions">
          <el-button size="small" @click="cancelReply">取消</el-button>
          <el-button type="primary" size="small" @click="submitReply">发送</el-button>
        </div>
      </div>
      
      <div v-if="hasReplies" class="nested-comments">
        <div class="expand-replies-btn" @click="toggleExpanded">
          <span class="expand-arrow">{{ isExpanded ? '▼' : '▶' }}</span>
          <span class="expand-text">
            {{ isExpanded ? '收起' : '展开' }} {{ totalReplyCount }} 条回复
          </span>
        </div>
        
        <div v-if="isExpanded" class="replies-container">
          <CommentItem
            v-for="reply in comment.replies"
            :key="reply.id"
            :comment="reply"
            :depth="depth + 1"
            @reply="$emit('reply', $event)"
            @delete="$emit('delete', $event)"
            @like="$emit('like', $event)"
          />
          
          <div v-if="hasMoreReplies" class="view-more-btn" @click="loadMoreReplies">
            查看更多回复
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { likeAPI } from '@/api/like'

const props = defineProps({
  comment: {
    type: Object,
    required: true
  },
  depth: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['reply', 'delete', 'like'])

const router = useRouter()
const token = ref(localStorage.getItem('token'))
const userId = ref(JSON.parse(localStorage.getItem('userInfo') || '{}').id)
const liked = ref(false)
const isReplying = ref(false)
const replyText = ref('')
const isExpanded = ref(false)
const hasMoreReplies = ref(false)

const hasReplies = computed(() => {
  return props.comment.replies && props.comment.replies.length > 0
})

const totalReplyCount = computed(() => {
  let count = props.comment.replies ? props.comment.replies.length : 0
  if (props.comment.replies) {
    for (const reply of props.comment.replies) {
      if (reply.replies) {
        count += reply.replies.length
      }
    }
  }
  return count
})

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes <= 1 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days === 1) {
    return '昨天'
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString()
  }
}

const handleLike = async () => {
  if (!token.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  
  try {
    const res = await likeAPI.toggleLike('comment', props.comment.id)
    liked.value = res.data.liked
    props.comment.likeCount = res.data.likeCount
    emit('like', { id: props.comment.id, liked: liked.value, likeCount: props.comment.likeCount })
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const toggleReply = () => {
  if (isReplying.value) {
    isReplying.value = false
    replyText.value = ''
  } else {
    isReplying.value = true
    replyText.value = ''
  }
}

const cancelReply = () => {
  isReplying.value = false
  replyText.value = ''
}

const submitReply = () => {
  if (!replyText.value.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  emit('reply', {
    parentId: props.comment.id,
    content: replyText.value
  })
  
  cancelReply()
}

const toggleExpanded = () => {
  isExpanded.value = !isExpanded.value
}

const loadMoreReplies = () => {
  hasMoreReplies.value = false
}
</script>

<style scoped>
.comment-item {
  padding: 15px;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 10px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  cursor: pointer;
}

.comment-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.comment-author-info {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.comment-author {
  font-weight: 500;
  color: #333;
}

.comment-id {
  font-size: 12px;
  color: #999;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-body {
  margin-left: 46px;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}

.comment-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.reply-input-section {
  margin-top: 10px;
  padding: 10px;
  background: #f5f5f5;
  border-radius: 6px;
}

.reply-actions {
  margin-top: 10px;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.nested-comments {
  margin-top: 15px;
}

.expand-replies-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
  border-radius: 4px;
  transition: background-color 0.2s;
  width: fit-content;
}

.expand-replies-btn:hover {
  background-color: #f0f9ff;
}

.expand-arrow {
  font-size: 12px;
  line-height: 1;
}

.expand-text {
  font-weight: 500;
}

.replies-container {
  margin-top: 10px;
  padding-left: 15px;
  border-left: 2px solid #e8e8e8;
}

.view-more-btn {
  margin-top: 10px;
  padding: 8px 16px;
  color: #409eff;
  cursor: pointer;
  font-size: 14px;
  text-align: center;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.view-more-btn:hover {
  background-color: #f0f9ff;
}
</style>
