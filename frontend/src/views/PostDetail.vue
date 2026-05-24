<template>
  <div class="post-detail-container">
    <div class="header">
      <el-button @click="$router.back()">返回</el-button>
    </div>

    <div class="content" v-if="post">
      <div class="post-card">
        <div class="post-author" @click="goToUserProfile(post.userId)">
          <img 
            :src="post.avatar || 'https://www.gravatar.com/avatar/default'" 
            class="author-avatar" 
            :alt="post.nickname"
          />
          <div class="author-info">
            <span class="author-name">{{ post.nickname || post.username }}</span>
            <span class="author-id">ID: {{ post.userId }}</span>
          </div>
        </div>
        <h1 class="post-title">{{ post.title }}</h1>
        <div class="post-meta">
          <span>发布于 {{ formatDate(post.createTime) }}</span>
          <span>浏览 {{ post.viewCount }}</span>
          <span>评论 {{ post.commentCount }}</span>
          <span>点赞 {{ post.likeCount }}</span>
        </div>
        <div class="post-content" v-html="post.content"></div>
        
        <div class="post-images" v-if="post.images">
          <el-image
            v-for="(img, index) in getImages(post.images)"
            :key="index"
            :src="img"
            :preview-src-list="getImages(post.images)"
            fit="cover"
            class="post-image"
          />
        </div>

        <div class="post-actions">
          <el-button
            :type="liked ? 'primary' : 'default'"
            @click="handleLike"
          >
            <el-icon><Star /></el-icon>
            {{ liked ? '已点赞' : '点赞' }} ({{ post.likeCount }})
          </el-button>
          <el-button @click="commentInput.focus()">
            <el-icon><ChatDotRound /></el-icon>
            评论 ({{ post.commentCount }})
          </el-button>
        </div>
      </div>

      <div class="comments-section">
        <h3>评论</h3>
        
        <div class="comment-form" v-if="token">
          <div class="comment-toolbar">
            <el-button
              type="text"
              @click="showEmojiPicker = !showEmojiPicker"
              class="emoji-button"
            >
              😊
            </el-button>
          </div>
          
          <div v-if="showEmojiPicker" class="emoji-picker">
            <div
              v-for="emoji in emojis"
              :key="emoji"
              class="emoji-item"
              @click="insertEmoji(emoji)"
            >
              {{ emoji }}
            </div>
          </div>
          
          <el-input
            ref="commentInput"
            v-model="commentContent"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论..."
          />
          <el-button type="primary" @click="handleComment" :loading="commentLoading">
            发布评论
          </el-button>
        </div>
        <div class="login-tip" v-else>
          <el-link type="primary" @click="$router.push('/login')">登录</el-link>
          后才能评论
        </div>

        <div class="comments-list">
          <CommentItem
            v-for="comment in comments"
            :key="comment.id"
            :comment="comment"
            @reply="handleReply"
            @delete="handleDeleteComment"
            @like="handleNestedLike"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { postAPI } from '@/api/post'
import { commentAPI } from '@/api/comment'
import { likeAPI } from '@/api/like'
import { ElMessage } from 'element-plus'
import CommentItem from '@/components/CommentItem.vue'
import { Star, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()

const post = ref(null)
const comments = ref([])
const liked = ref(false)
const commentContent = ref('')
const commentLoading = ref(false)
const commentInput = ref(null)
const token = ref(localStorage.getItem('token'))
const userId = ref(JSON.parse(localStorage.getItem('userInfo') || '{}').id)
const showEmojiPicker = ref(false)
const replyingTo = ref(null)
const replyContent = ref('')

const emojis = [
  '😀', '😃', '😄', '😁', '😆', '😅', '🤣', '😂', '🙂', '😊',
  '😇', '🥰', '😍', '🤩', '😘', '😗', '😚', '😙', '🥲', '😋',
  '😛', '😜', '🤪', '😝', '🤑', '🤗', '🤭', '🤫', '🤔', '🤐',
  '🤨', '😐', '😑', '😶', '😏', '😒', '🙄', '😬', '🤥', '😌',
  '😔', '😪', '🤤', '😴', '😷', '🤒', '🤕', '🤢', '🤮', '🥵',
  '🥶', '🥴', '😵', '🤯', '🤠', '🥳', '🥸', '😎', '🤓', '🧐',
  '😕', '😟', '🙁', '☹️', '😮‍💨', '😌', '😕', '😟', '🙁', '☹️',
  '😣', '😖', '😫', '😩', '🥺', '😢', '😭', '😤', '😡', '😠',
  '🤬', '😈', '👿', '💀', '☠️', '💩', '🤡', '👹', '👺', '👻',
  '👽', '👾', '🤖', '🎃', '😺', '😸', '😹', '😻', '😼', '😽',
  '🙀', '😿', '😾', '💋', '👄', '👅', '👂', '👃', '👁️', '👀',
  '👨', '👩', '👴', '👵', '🧑', '👧', '👦', '👱', '👨‍🦰', '👩‍🦰',
  '👨‍🦱', '👩‍🦱', '👨‍🦳', '👩‍🦳', '👨‍🦲', '👩‍🦲', '🧔', '🧔‍♀️', '👸', '🤴',
  '👲', '👳', '👳‍♀️', '🧕', '👰', '🤵', '👼', '🤰', '🤱', '👩‍🍼',
  '👨‍🍼', '👪', '👨‍👩‍👧', '👨‍👩‍👧‍👦', '👨‍👩‍👦‍👦', '👨‍👩‍👧‍👧', '👩‍👩‍👧', '👩‍👩‍👧‍👦', '👩‍👩‍👦‍👦', '👩‍👩‍👧‍👧',
  '👨‍👨‍👧', '👨‍👨‍👧‍👦', '👨‍👨‍👦‍👦', '👨‍👨‍👧‍👧', '👨‍👩‍👦', '👨‍👩‍👧', '👨‍👨‍👦', '👨‍👨‍👧', '👩‍👩‍👦', '👩‍👩‍👧',
  '💪', '🦾', '🦿', '🦵', '🦶', '👂', '🦻', '👃', '🧠', '🫀',
  '🫁', '🦷', '🦴', '👀', '👁️', '👅', '👄', '💋', '🗣️', '👤',
  '👥', '🫂', '👪', '👨‍👩‍👧', '👨‍👩‍👧‍👦', '👨‍👩‍👦‍👦', '👨‍👩‍👧‍👧', '👩‍👩‍👧', '👩‍👩‍👧‍👦', '👩‍👩‍👦‍👦',
  '👩‍👩‍👧‍👧', '👨‍👨‍👧', '👨‍👨‍👧‍👦', '👨‍👨‍👦‍👦', '👨‍👨‍👧‍👧', '👨‍👩‍👦', '👨‍👩‍👧', '👨‍👨‍👦', '👨‍👨‍👧', '👩‍👩‍👦',
  '👩‍👩‍👧', '🧑‍🤝‍🧑', '👫', '👬', '👭', '💏', '💑', '👪', '👨‍👩‍👧', '👨‍👩‍👧‍👦',
  '👨‍👩‍👦‍👦', '👨‍👩‍👧‍👧', '👩‍👩‍👧', '👩‍👩‍👧‍👦', '👩‍👩‍👦‍👦', '👩‍👩‍👧‍👧', '👨‍👨‍👧', '👨‍👨‍👧‍👦', '👨‍👨‍👦‍👦', '👨‍👨‍👧‍👧'
]

const insertEmoji = (emoji) => {
  commentContent.value += emoji
}

const loadPost = async () => {
  try {
    const res = await postAPI.getPostDetail(route.params.id)
    post.value = res.data.post
  } catch (error) {
    ElMessage.error('加载帖子失败')
    router.push('/')
  }
}

const loadComments = async () => {
  try {
    const res = await commentAPI.getCommentTree(route.params.id)
    comments.value = res.data
  } catch (error) {
    console.error('加载评论失败:', error)
  }
}

const checkLike = async () => {
  if (!token.value) return
  try {
    const res = await likeAPI.checkLike('post', route.params.id)
    liked.value = res.data.liked
  } catch (error) {
    console.error('检查点赞状态失败:', error)
  }
}

const cancelReply = () => {
  replyingTo.value = null
  replyContent.value = ''
}

const handleReply = async ({ parentId, content }) => {
  if (!content.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  try {
    await commentAPI.createComment(route.params.id, {
      content: content,
      parentId: parentId
    })
    ElMessage.success('回复成功')
    loadComments()
  } catch (error) {
    console.error('回复失败:', error)
  }
}

const handleNestedLike = ({ id, liked, likeCount }) => {
  console.log('Like updated:', { id, liked, likeCount })
}

const handleLike = async () => {
  if (!token.value) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }
  try {
    const res = await likeAPI.toggleLike('post', route.params.id)
    liked.value = res.data.liked
    post.value.likeCount = res.data.likeCount
  } catch (error) {
    console.error('点赞失败:', error)
  }
}

const handleComment = async () => {
  if (!commentContent.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    await commentAPI.createComment(route.params.id, {
      content: commentContent.value
    })
    ElMessage.success('评论成功')
    commentContent.value = ''
    loadComments()
    loadPost()
  } catch (error) {
    console.error('评论失败:', error)
  } finally {
    commentLoading.value = false
  }
}

const handleDeleteComment = async (commentId) => {
  try {
    await commentAPI.deleteComment(commentId)
    ElMessage.success('删除成功')
    // Optimistically update comment count locally
    if (post.value && post.value.commentCount > 0) {
      post.value.commentCount -= 1
    }
    loadComments()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

const getImages = (images) => {
  if (!images) return []
  return images.split(',')
}

onMounted(() => {
  loadPost()
  loadComments()
  checkLike()
})
</script>

<style scoped>
.post-detail-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: white;
  padding: 15px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.content {
  max-width: 800px;
  margin: 30px auto;
  padding: 0 20px;
}

.post-card {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 20px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
  cursor: pointer;
}

.post-author:hover .author-name {
  color: #667eea;
}

.author-avatar {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  object-fit: cover;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}

.author-id {
  font-size: 12px;
  color: #999;
}

.post-title {
  font-size: 28px;
  color: #333;
  margin-bottom: 15px;
  font-weight: 600;
}

.post-meta {
  color: #999;
  font-size: 14px;
  margin-bottom: 20px;
  display: flex;
  gap: 15px;
}

.post-content {
  color: #333;
  line-height: 1.8;
  font-size: 16px;
  margin-bottom: 20px;
  white-space: pre-wrap;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
  margin-bottom: 20px;
}

.post-image {
  width: 100%;
  height: 200px;
  border-radius: 8px;
}

.post-actions {
  display: flex;
  gap: 15px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.comments-section {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.comments-section h3 {
  margin-bottom: 20px;
  color: #333;
}

.comment-form {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 30px;
}

.comment-toolbar {
  display: flex;
  gap: 5px;
}

.emoji-button {
  font-size: 20px;
  color: #666;
}

.emoji-button:hover {
  color: #667eea;
}

.emoji-picker {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  padding: 10px;
  background: white;
  border: 1px solid #eee;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  max-height: 200px;
  overflow-y: auto;
  width: 100%;
}

.emoji-item {
  font-size: 20px;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.2s;
}

.emoji-item:hover {
  background: #f0f0f0;
  transform: scale(1.2);
}

.comment-form .el-button {
  align-self: flex-end;
}

.login-tip {
  text-align: center;
  padding: 20px;
  color: #999;
  margin-bottom: 30px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 6px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  font-size: 14px;
  cursor: pointer;
}

.comment-header:hover .comment-author {
  color: #667eea;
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
  color: #333;
  font-weight: 500;
}

.comment-id {
  font-size: 12px;
  color: #999;
}

.comment-time {
  color: #999;
  font-size: 12px;
}

.comment-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}

.comment-body {
  margin-top: 10px;
}

.comment-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.comment-actions .el-button {
  font-size: 14px;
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

.expand-replies-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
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

.replies-section {
  margin-top: 15px;
  padding-left: 20px;
  border-left: 2px solid #eee;
}

.reply-item {
  padding: 10px;
  background: #fafafa;
  border-radius: 6px;
  margin-bottom: 10px;
}

.reply-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  cursor: pointer;
}

.reply-avatar {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  object-fit: cover;
}

.reply-author-info {
  display: flex;
  flex-direction: column;
}

.reply-author {
  font-size: 13px;
  font-weight: 500;
  color: #333;
}

.reply-time {
  font-size: 11px;
  color: #999;
}

.reply-content {
  color: #666;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 8px;
}

</style>
