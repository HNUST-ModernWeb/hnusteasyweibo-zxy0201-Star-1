<template>
  <div class="profile-container">
    <div class="header">
      <el-button @click="$router.back()">返回</el-button>
      <h2>{{ isOwnProfile ? '个人中心' : userInfo?.nickname || '用户主页' }}</h2>
    </div>

    <div class="content">
      <el-card class="profile-card">
        <div class="profile-info">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userInfo?.avatar">
              {{ userInfo?.nickname?.charAt(0) || userInfo?.username?.charAt(0) }}
            </el-avatar>
            <div v-if="isOwnProfile" class="avatar-upload-tip" @click="triggerAvatarUpload">
              <el-icon><Camera /></el-icon>
              <span>点击更换头像</span>
            </div>
            <input
              v-if="isOwnProfile"
              ref="avatarInput"
              type="file"
              accept="image/jpeg,image/png,image/gif,image/webp"
              class="avatar-input"
              @change="handleAvatarChange"
            />
          </div>
          <div class="info-section">
            <h3>{{ userInfo?.nickname || userInfo?.username }}</h3>
            <p class="bio">{{ userInfo?.bio || '暂无个人简介' }}</p>
            <div class="meta">
              <span v-if="userInfo?.email">
                <el-icon><Message /></el-icon>
                {{ userInfo.email }}
              </span>
              <span v-if="userInfo?.phone">
                <el-icon><Phone /></el-icon>
                {{ userInfo.phone }}
              </span>
            </div>
          </div>
        </div>
      </el-card>

      <el-card v-if="isOwnProfile" class="edit-card">
        <h3>编辑资料</h3>
        <el-form
          ref="formRef"
          :model="form"
          label-width="100px"
        >
          <el-form-item label="昵称">
            <el-input v-model="form.nickname" placeholder="请输入昵称" />
          </el-form-item>
          <el-form-item label="个人简介">
            <el-input
              v-model="form.bio"
              type="textarea"
              :rows="3"
              placeholder="请输入个人简介"
            />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="请输入邮箱" />
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleUpdate" :loading="loading">
              保存修改
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="posts-card">
        <h3>TA的帖子</h3>
        <div class="posts-list">
          <div
            v-for="post in userPosts"
            :key="post.id"
            class="post-item"
            @click="goToDetail(post.id)"
          >
            <h4>{{ post.title }}</h4>
            <p>{{ truncateContent(post.content) }}</p>
            <div class="post-meta">
              <span>{{ formatDate(post.createTime) }}</span>
              <span>{{ post.viewCount }} 浏览</span>
              <span>{{ post.commentCount }} 评论</span>
            </div>
          </div>
          <div v-if="userPosts.length === 0" class="empty">
            暂无帖子
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { userAPI } from '@/api/user'
import { postAPI } from '@/api/post'
import { ElMessage } from 'element-plus'
import { Message, Phone, Camera } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loading = ref(false)
const userInfo = ref({})
const userPosts = ref([])
const avatarInput = ref(null)

const form = ref({
  nickname: '',
  bio: '',
  email: '',
  phone: ''
})

const currentUserId = computed(() => {
  const user = JSON.parse(localStorage.getItem('userInfo') || '{}')
  return user.id
})

const isOwnProfile = computed(() => {
  const userId = route.params.userId
  if (!userId) return true
  return parseInt(userId) === currentUserId.value
})

const loadUserInfo = async () => {
  try {
    const userId = route.params.userId
    let res
    if (userId) {
      res = await userAPI.getUserInfoById(userId)
    } else {
      res = await userAPI.getUserInfo()
    }
    userInfo.value = res.data.user
    if (isOwnProfile.value) {
      form.value = {
        nickname: res.data.user.nickname,
        bio: res.data.user.bio,
        email: res.data.user.email,
        phone: res.data.user.phone
      }
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const loadUserPosts = async () => {
  try {
    const userId = route.params.userId || currentUserId.value
    const res = await postAPI.getUserPosts(userId, { page: 1, size: 20 })
    userPosts.value = res.data.map(item => item.post) || []
  } catch (error) {
    console.error('加载用户帖子失败:', error)
  }
}

const handleUpdate = async () => {
  loading.value = true
  try {
    await userAPI.updateUser({
      id: userInfo.value.id,
      ...form.value
    })
    ElMessage.success('修改成功')
    loadUserInfo()
  } catch (error) {
    console.error('修改失败:', error)
  } finally {
    loading.value = false
  }
}

const triggerAvatarUpload = () => {
  avatarInput.value?.click()
}

const handleAvatarChange = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return

  try {
    const res = await userAPI.uploadAvatar(file)
    userInfo.value.avatar = res.data.avatar
    localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
    console.error('上传失败:', error)
  } finally {
    event.target.value = ''
  }
}

const goToDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 50 ? content.substring(0, 50) + '...' : content
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadUserInfo()
  loadUserPosts()
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: white;
  padding: 15px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 20px;
}

.header h2 {
  margin: 0;
  color: #333;
}

.content {
  max-width: 800px;
  margin: 30px auto;
  padding: 0 20px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.profile-card {
  padding: 10px;
}

.profile-info {
  display: flex;
  gap: 30px;
  align-items: center;
}

.avatar-section {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.avatar-upload-tip {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #667eea;
  opacity: 0.7;
  cursor: pointer;
  transition: opacity 0.3s;
}

.avatar-upload-tip:hover {
  opacity: 1;
}

.avatar-input {
  display: none;
}

.info-section h3 {
  margin: 0 0 10px 0;
  font-size: 24px;
  color: #333;
}

.bio {
  color: #666;
  margin-bottom: 10px;
}

.meta {
  display: flex;
  gap: 20px;
  color: #999;
  font-size: 14px;
}

.meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.edit-card h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.posts-card h3 {
  margin: 0 0 20px 0;
  color: #333;
}

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.post-item {
  padding: 15px;
  background: #f9f9f9;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.post-item:hover {
  background: #f0f0f0;
  transform: translateX(5px);
}

.post-item h4 {
  margin: 0 0 8px 0;
  color: #333;
}

.post-item p {
  margin: 0 0 10px 0;
  color: #666;
  font-size: 14px;
}

.post-meta {
  display: flex;
  gap: 15px;
  color: #999;
  font-size: 12px;
}

.empty {
  text-align: center;
  color: #999;
  padding: 30px;
}
</style>
