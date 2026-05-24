<template>
  <div class="my-posts-container">
    <div class="header">
      <el-button @click="$router.back()">返回</el-button>
      <h2>我的帖子</h2>
      <el-button type="primary" @click="$router.push('/create')">发布新帖子</el-button>
    </div>

    <div class="content">
      <div class="post-list" v-if="posts.length > 0">
        <div
          v-for="post in posts"
          :key="post.id"
          class="post-card"
        >
          <div class="post-main" @click="goToDetail(post.id)">
            <h3 class="post-title">{{ post.title }}</h3>
            <p class="post-content">{{ truncateContent(post.content) }}</p>
            <div class="post-meta">
              <span>{{ formatDate(post.createTime) }}</span>
              <span>浏览 {{ post.viewCount }}</span>
              <span>评论 {{ post.commentCount }}</span>
              <span>点赞 {{ post.likeCount }}</span>
            </div>
          </div>
          <div class="post-actions">
            <el-button size="small" @click="handleEdit(post)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(post.id)">删除</el-button>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无帖子" />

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
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { postAPI } from '@/api/post'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter()

const posts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const loadPosts = async () => {
  try {
    const res = await postAPI.getMyPosts({
      page: currentPage.value,
      size: pageSize.value
    })
    posts.value = res.data.map(item => item.post)
    total.value = res.data.length
  } catch (error) {
    console.error('加载帖子失败:', error)
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadPosts()
}

const goToDetail = (postId) => {
  router.push(`/post/${postId}`)
}

const handleEdit = (post) => {
  ElMessage.info('编辑功能开发中')
}

const handleDelete = async (postId) => {
  try {
    await ElMessageBox.confirm('确定要删除这篇帖子吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await postAPI.deletePost(postId)
    ElMessage.success('删除成功')
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

const truncateContent = (content) => {
  if (!content) return ''
  return content.length > 100 ? content.substring(0, 100) + '...' : content
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.my-posts-container {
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
  flex: 1;
  color: #333;
}

.content {
  max-width: 900px;
  margin: 30px auto;
  padding: 0 20px;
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
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.post-main {
  flex: 1;
  cursor: pointer;
}

.post-title {
  font-size: 18px;
  color: #333;
  margin: 0 0 10px 0;
  font-weight: 600;
}

.post-content {
  color: #666;
  line-height: 1.6;
  margin-bottom: 10px;
}

.post-meta {
  display: flex;
  gap: 15px;
  color: #999;
  font-size: 14px;
}

.post-actions {
  display: flex;
  gap: 10px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}
</style>
