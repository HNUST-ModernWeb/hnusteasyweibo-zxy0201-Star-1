<template>
  <div class="create-post-container">
    <div class="header">
      <el-button @click="$router.back()">返回</el-button>
      <h2>发布帖子</h2>
    </div>

    <div class="content">
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="标题" prop="title">
          <el-input
            v-model="form.title"
            placeholder="请输入帖子标题"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <div class="content-editor">
            <div class="editor-toolbar">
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
              v-model="form.content"
              type="textarea"
              :rows="10"
              placeholder="请输入帖子内容"
            />
          </div>
        </el-form-item>

        <el-form-item label="话题">
          <el-checkbox-group v-model="selectedTopicIds">
            <el-checkbox
              v-for="topic in topics"
              :key="topic.id"
              :label="topic.id"
            >
              #{{ topic.name }}
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>

        <el-form-item label="图片">
          <el-upload
            :action="'/api/file/upload'"
            :headers="{ Authorization: `Bearer ${token}` }"
            list-type="picture-card"
            :on-success="handleUploadSuccess"
            :on-remove="handleRemove"
            :limit="9"
            accept="image/*"
          >
            <el-icon><Plus /></el-icon>
          </el-upload>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            发布帖子
          </el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { postAPI } from '@/api/post'
import { topicAPI } from '@/api/topic'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'

const router = useRouter()

const formRef = ref(null)
const loading = ref(false)
const token = ref(localStorage.getItem('token'))
const topics = ref([])
const selectedTopicIds = ref([])
const uploadedImages = ref([])
const showEmojiPicker = ref(false)

const emojis = [
  '😀', '😃', '😄', '😁', '😆', '😅', '🤣', '😂', '🙂', '😊',
  '😇', '🥰', '😍', '🤩', '😘', '😗', '😚', '😙', '🥲', '😋',
  '😛', '😜', '🤪', '😝', '🤑', '🤗', '🤭', '🤫', '🤔', '🤐',
  '🤨', '😐', '😑', '😶', '😏', '😒', '🙄', '😬', '🤥', '😌',
  '😔', '😪', '🤤', '😴', '😷', '🤒', '🤕', '🤢', '🤮', '🥵',
  '🥶', '🥴', '😵', '🤯', '🤠', '🥳', '🥸', '😎', '🤓', '🧐',
  '😕', '😟', '🙁', '☹️', '😮', '😣', '😖', '😫', '😩', '🥺',
  '😢', '😭', '😤', '😡', '😠', '🤬', '😈', '👿', '💀', '☠️',
  '💩', '🤡', '👹', '👺', '👻', '👽', '👾', '🤖', '🎃', '😺',
  '😸', '😹', '😻', '😼', '😽', '🙀', '😿', '😾', '💋', '👄'
]

const insertEmoji = (emoji) => {
  form.value.content += emoji
}

const form = ref({
  title: '',
  content: ''
})

const rules = {
  title: [
    { required: true, message: '请输入帖子标题', trigger: 'blur' },
    { min: 5, message: '标题长度至少为 5 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入帖子内容', trigger: 'blur' },
    { min: 10, message: '内容长度至少为 10 个字符', trigger: 'blur' }
  ]
}

const loadTopics = async () => {
  try {
    const res = await topicAPI.getTopicList()
    topics.value = res.data
  } catch (error) {
    console.error('加载话题失败:', error)
  }
}

const handleUploadSuccess = (response) => {
  uploadedImages.value.push(response.data.url)
}

const handleRemove = (file) => {
  const url = file.response?.data?.url
  const index = uploadedImages.value.indexOf(url)
  if (index > -1) {
    uploadedImages.value.splice(index, 1)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const data = {
          title: form.value.title,
          content: form.value.content,
          images: uploadedImages.value.join(','),
          topicIds: selectedTopicIds.value
        }
        await postAPI.createPost(data)
        ElMessage.success('发布成功')
        router.push('/')
      } catch (error) {
        console.error('发布失败:', error)
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  loadTopics()
})
</script>

<style scoped>
.create-post-container {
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
}

.el-form {
  background: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.content-editor {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.editor-toolbar {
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
</style>
