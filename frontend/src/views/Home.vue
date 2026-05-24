<template>
  <div class="home-container">
    <div class="header">
      <div class="header-content">
        <h1>社交帖子发布系统</h1>
        <div class="user-actions">
          <template v-if="!token">
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
          <template v-else>
            <el-button type="primary" @click="$router.push('/create')">发布帖子</el-button>
            <el-dropdown @command="handleCommand">
              <span class="user-dropdown">
                {{ userInfo?.nickname || userInfo?.username }}
                <span v-if="userInfo?.role === 'admin'" class="admin-badge">管理员</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="my-posts">我的帖子</el-dropdown-item>
                  <el-dropdown-item command="admin" v-if="userInfo?.role === 'admin'">管理面板</el-dropdown-item>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-sidebar">
        <div class="topics-card">
          <h3>热门话题</h3>
          <div class="topic-list">
            <div
              v-for="topic in topics"
              :key="topic.id"
              class="topic-item"
              :class="{ active: currentTopicId === topic.id }"
              @click="selectTopic(topic.id)"
            >
              <span class="topic-name">#{{ topic.name }}</span>
              <span class="topic-count">{{ topic.postCount }} 帖子</span>
            </div>
          </div>
        </div>
      </div>

      <div class="center-content">
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索帖子..."
            :prefix-icon="Search"
          />
        </div>

        <div class="post-list">
          <div
            v-for="post in posts"
            :key="post.id"
            class="post-card"
            @click="goToDetail(post.id)"
          >
            <div class="post-header">
              <div class="post-author" @click.stop="goToUserProfile(post.userId)">
                <img 
                  :src="post.avatar || 'https://www.gravatar.com/avatar/default'" 
                  class="author-avatar" 
                  :alt="post.nickname"
                />
                <div class="author-info">
                  <span class="author-name">{{ post.nickname || post.username }}</span>
                  <span class="post-time">{{ formatDate(post.createTime) }}</span>
                </div>
              </div>
              <h3 class="post-title">{{ post.title }}</h3>
            </div>
            <p class="post-content">{{ truncateContent(post.content) }}</p>
            <div class="post-images" v-if="post.images">
              <img
                v-for="(img, index) in getImages(post.images)"
                :key="index"
                :src="img"
                class="post-image"
              />
            </div>
            <div class="post-footer">
              <span class="post-stat">
                <el-icon><View /></el-icon>
                {{ post.viewCount }}
              </span>
              <span class="post-stat">
                <el-icon><ChatDotRound /></el-icon>
                {{ post.commentCount }}
              </span>
              <span class="post-stat">
                <el-icon><Star /></el-icon>
                {{ post.likeCount }}
              </span>
            </div>
          </div>
        </div>

        <el-pagination
          v-if="total > 0"
          :current-page="currentPage"
          :page-size="pageSize"
          :total="total"
          @current-change="handlePageChange"
          layout="prev, pager, next"
          class="pagination"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { postAPI } from '@/api/post'
import { topicAPI } from '@/api/topic'
import { ElMessage } from 'element-plus'
import { View, ChatDotRound, Star, Search } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const token = ref(localStorage.getItem('token'))
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))

const posts = ref([])
const topics = ref([])
const currentTopicId = ref(null)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadPosts = async () => {
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (currentTopicId.value) {
      params.topicId = currentTopicId.value
    }
    if (searchKeyword.value) {
      params.keyword = searchKeyword.value
    }
    const res = await postAPI.getPostList(params)
    posts.value = res.data.records
    total.value = res.data.total
  } catch (error) {
    console.error('加载帖子失败:', error)
  }
}

const loadTopics = async () => {
  try {
    const res = await topicAPI.getTopicList()
    topics.value = res.data
  } catch (error) {
    console.error('加载话题失败:', error)
  }
}

const selectTopic = (topicId) => {
  currentTopicId.value = currentTopicId.value === topicId ? null : topicId
  searchKeyword.value = ''
  currentPage.value = 1
  loadPosts()
}

const handleSearch = () => {
  currentPage.value = 1
  loadPosts()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadPosts()
}

const goToDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const goToUserProfile = (userId) => {
  router.push(`/user/${userId}`)
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}

const getImages = (images) => {
  if (!images) return []
  return images.split(',').slice(0, 3)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    token.value = ''
    userInfo.value = null
    router.push('/')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'my-posts') {
    router.push('/my-posts')
  } else if (command === 'admin') {
    router.push('/admin')
  }
}

watch(searchKeyword, () => {
  currentPage.value = 1
  loadPosts()
})

onMounted(() => {
  loadPosts()
  loadTopics()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px 0;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  font-size: 24px;
  font-weight: 600;
}

.user-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

.user-dropdown {
  color: white;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-dropdown:hover {
  background: rgba(255, 255, 255, 0.2);
}

.admin-badge {
  background: #ff6b6b;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 10px;
  font-weight: bold;
}

.main-content {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
  display: grid;
  grid-template-columns: 250px 1fr;
  gap: 30px;
}

.left-sidebar {
  position: sticky;
  top: 30px;
  height: fit-content;
}

.topics-card {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.topics-card h3 {
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

.topic-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.topic-item {
  padding: 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.topic-item:hover {
  background: #f5f5f5;
}

.topic-item.active {
  background: #667eea;
  color: white;
}

.topic-name {
  font-weight: 500;
}

.topic-count {
  font-size: 12px;
  opacity: 0.7;
}

.center-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.search-bar {
  background: white;
  padding: 15px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.post-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.post-card {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s;
}

.post-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.12);
}

.post-header {
  margin-bottom: 10px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
  cursor: pointer;
}

.post-author:hover .author-name {
  color: #667eea;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.author-info {
  display: flex;
  flex-direction: column;
}

.author-name {
  font-weight: 500;
  color: #333;
}

.post-time {
  font-size: 12px;
  color: #999;
}

.post-title {
  font-size: 18px;
  color: #333;
  font-weight: 600;
}

.post-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 15px;
}

.post-images {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
  margin-bottom: 15px;
}

.post-image {
  width: 100%;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
}

.post-footer {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 14px;
}

.post-stat {
  display: flex;
  align-items: center;
  gap: 4px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
