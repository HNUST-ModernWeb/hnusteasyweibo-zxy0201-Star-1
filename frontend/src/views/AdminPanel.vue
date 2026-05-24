<template>
  <div class="admin-panel">
    <div class="header">
      <h1>管理员面板</h1>
      <el-button @click="$router.back()">返回首页</el-button>
    </div>

    <div class="content">
      <div class="panel-section">
        <h2>用户管理</h2>
        <div class="search-bar">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索用户名..."
            @input="handleSearch"
          />
        </div>
        <el-table :data="users" border>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column label="头像" width="80">
            <template #default="scope">
              <img 
                :src="scope.row.avatar || 'https://www.gravatar.com/avatar/default'" 
                class="user-avatar" 
              />
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户名" />
          <el-table-column prop="nickname" label="昵称" />
          <el-table-column prop="role" label="角色">
            <template #default="scope">
              <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'primary'">
                {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态">
            <template #default="scope">
              <el-tag :type="scope.row.status === 1 ? 'success' : 'warning'">
                {{ scope.row.status === 1 ? '正常' : '已封禁' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <template v-if="scope.row.role !== 'admin'">
                <el-button
                  v-if="scope.row.status === 1"
                  type="danger"
                  size="small"
                  @click="handleBan(scope.row)"
                  :loading="loadingId === scope.row.id"
                >
                  封禁
                </el-button>
                <el-button
                  v-else
                  type="success"
                  size="small"
                  @click="handleUnban(scope.row)"
                  :loading="loadingId === scope.row.id"
                >
                  解封
                </el-button>
              </template>
              <span v-else class="no-permission">不可操作</span>
            </template>
          </el-table-column>
        </el-table>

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
import { ref, onMounted } from 'vue'
import { userAPI } from '@/api/user'
import { ElMessage } from 'element-plus'

const users = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loadingId = ref(null)

const loadUsers = async () => {
  try {
    const res = await userAPI.getAllUsers()
    let data = res.data
    if (searchKeyword.value) {
      data = data.filter(u => 
        u.username.toLowerCase().includes(searchKeyword.value.toLowerCase()) ||
        u.nickname.toLowerCase().includes(searchKeyword.value.toLowerCase())
      )
    }
    users.value = data
    total.value = data.length
  } catch (error) {
    console.error('加载用户列表失败:', error)
    ElMessage.error('加载用户列表失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadUsers()
}

const handlePageChange = (page) => {
  currentPage.value = page
}

const handleBan = async (user) => {
  loadingId.value = user.id
  try {
    await userAPI.banUser(user.id)
    ElMessage.success('封禁成功')
    user.status = 0
  } catch (error) {
    console.error('封禁失败:', error)
    ElMessage.error('封禁失败')
  } finally {
    loadingId.value = null
  }
}

const handleUnban = async (user) => {
  loadingId.value = user.id
  try {
    await userAPI.unbanUser(user.id)
    ElMessage.success('解封成功')
    user.status = 1
  } catch (error) {
    console.error('解封失败:', error)
    ElMessage.error('解封失败')
  } finally {
    loadingId.value = null
  }
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.admin-panel {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header h1 {
  font-size: 24px;
  font-weight: 600;
}

.content {
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

.panel-section {
  background: white;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.panel-section h2 {
  margin-bottom: 20px;
  color: #333;
}

.search-bar {
  margin-bottom: 20px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.no-permission {
  color: #999;
  font-size: 12px;
}

.pagination {
  margin-top: 20px;
  text-align: center;
}
</style>
