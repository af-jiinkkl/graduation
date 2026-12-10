<template>
  <MainLayout>
    <div class="messages">
      <el-card class="stats-card">
        <el-statistic title="未读消息" :value="unreadCount" />
      </el-card>

      <el-card class="message-list">
        <el-timeline>
          <el-timeline-item
            v-for="message in messages"
            :key="message.messageId"
            :timestamp="formatDate(message.createTime)"
            placement="top"
          >
            <el-card
              class="message-item"
              :class="{ unread: message.readStatus === 0 }"
              @click="handleRead(message)"
            >
              <div class="message-header">
                <h4>{{ message.title }}</h4>
                <el-tag v-if="message.readStatus === 0" type="danger" size="small">未读</el-tag>
                <el-tag :type="getTypeColor(message.messageType)" size="small">
                  {{ getTypeText(message.messageType) }}
                </el-tag>
              </div>
              <p class="message-content">{{ message.content }}</p>
            </el-card>
          </el-timeline-item>
        </el-timeline>
      </el-card>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />

      <el-empty v-if="messages.length === 0" description="暂无消息" />
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const messages = ref([])
const unreadCount = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  loadMessages()
})

const loadMessages = async () => {
  loading.value = true
  try {
    const response = await request.get('/messages', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    messages.value = response.data.records || []
    total.value = response.data.total || 0
    unreadCount.value = messages.value.filter(m => m.readStatus === 0).length
  } catch (error) {
    ElMessage.error('加载消息列表失败')
  } finally {
    loading.value = false
  }
}

const handleRead = async (message) => {
  try {
    if (message.readStatus === 0) {
      try {
        await request.post(`/messages/${message.id}/read`)
        message.readStatus = 1
        unreadCount.value--
      } catch (error) {
        ElMessage.error('标记已读失败')
      }
    }
    
    // 如果有关联订单ID，跳转到订单详情
    if (message.relatedId) {
      router.push(`/orders/${message.relatedId}`)
    }
  } catch (error) {
    console.error('处理消息点击失败', error)
  }
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadMessages()
}

const getTypeColor = (type) => {
  const colorMap = {
    'ORDER': 'success',
    'WEATHER': 'warning',
    'SYSTEM': 'info',
    'REMINDER': 'primary'
  }
  return colorMap[type] || 'info'
}

const getTypeText = (type) => {
  const textMap = {
    'ORDER': '订单消息',
    'WEATHER': '天气预警',
    'SYSTEM': '系统消息',
    'REMINDER': '演出提醒'
  }
  return textMap[type] || type
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.messages {
  max-width: 900px;
  margin: 0 auto;
}

.stats-card {
  margin-bottom: 24px;
}

.message-list {
  margin-bottom: 24px;
}

.message-item {
  cursor: pointer;
  transition: all 0.3s;
}

.message-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.15);
}

.message-item.unread {
  background-color: #ecf5ff;
}

.message-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.message-header h4 {
  flex: 1;
  font-size: 16px;
}

.message-content {
  color: #606266;
  line-height: 1.6;
}

.pagination {
  display: flex;
  justify-content: center;
}
</style>
