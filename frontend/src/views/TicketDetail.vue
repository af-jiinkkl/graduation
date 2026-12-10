<template>
  <MainLayout>
    <div class="ticket-detail">
      <el-card v-loading="loading">
        <template #header>
          <div class="card-header">
            <span>电子票详情</span>
            <el-tag :type="getStatusType(ticket)">{{ getStatusText(ticket) }}</el-tag>
          </div>
        </template>
        
        <div class="ticket-content">
          <div class="info-section">
            <h2 class="concert-title">{{ ticket.concertTitle }}</h2>
            <div class="info-item">
              <el-icon><Location /></el-icon>
              <span>{{ ticket.venueName }}</span>
            </div>
            <div class="info-item sub-info">
              <span>{{ ticket.venueAddress }}</span>
            </div>
            <div class="info-item">
              <el-icon><Timer /></el-icon>
              <span>{{ formatDate(ticket.startTime) }}</span>
            </div>
            <div class="info-item">
              <el-icon><Ticket /></el-icon>
              <span>{{ ticket.fareName }}</span>
            </div>
            <div class="info-item">
              <el-icon><Document /></el-icon>
              <span>票号：{{ ticket.ticketNo }}</span>
            </div>
            <div class="info-item">
              <el-icon><List /></el-icon>
              <span>订单号：{{ ticket.orderNo }}</span>
            </div>
          </div>
          
          <div class="qrcode-section">
            <template v-if="ticket.orderStatus === 1 || ticket.orderStatus === 6">
              <qrcode-vue
                :value="ticket.qrcodeContent"
                :size="250"
                level="H"
                class="qrcode-img"
              />
              <p class="qrcode-tip" v-if="ticket.status === 0">请在入场时出示此二维码</p>
              <p class="qrcode-tip" v-else style="color: #67C23A">该电子票已核销使用</p>
              <p class="qrcode-tip sub-tip">为了您的财产安全，请勿泄露给他人</p>
            </template>
            <template v-else>
              <div class="invalid-ticket">
                <el-icon :size="60" color="#F56C6C"><Warning /></el-icon>
                <p>该订单正在退款中或已退款，电子票已失效</p>
              </div>
            </template>
          </div>
        </div>
        
        <div class="actions">
          <el-button @click="$router.back()">返回</el-button>
        </div>
      </el-card>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Timer, Ticket, Document, List, Warning } from '@element-plus/icons-vue'
import QrcodeVue from 'qrcode.vue'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'
import dayjs from 'dayjs'

const route = useRoute()
const ticket = ref({})
const loading = ref(false)

onMounted(() => {
  loadTicketDetail()
})

const loadTicketDetail = async () => {
  const ticketId = route.params.id
  if (!ticketId) {
    ElMessage.warning('缺少电子票ID')
    return
  }
  
  loading.value = true
  try {
    const response = await request.get(`/tickets/${ticketId}`)
    ticket.value = response.data
  } catch (error) {
    ElMessage.error('加载电子票详情失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY年MM月DD日 HH:mm') : ''
}

const getStatusType = (ticket) => {
  // 如果订单状态不是已支付(1)也不是已核销(6)，说明订单已退款/失效
  if (ticket.orderStatus !== undefined && ticket.orderStatus !== 1 && ticket.orderStatus !== 6) {
    return 'danger' // 已失效
  }
  const typeMap = {
    0: 'success', // 未使用
    1: 'info',    // 已核销
    2: 'danger'   // 已失效
  }
  return typeMap[ticket.status] || 'info'
}

const getStatusText = (ticket) => {
  if (ticket.orderStatus !== undefined && ticket.orderStatus !== 1 && ticket.orderStatus !== 6) {
    return '已失效'
  }
  const textMap = {
    0: '未使用',
    1: '已核销',
    2: '已失效'
  }
  return textMap[ticket.status] || '未知'
}
</script>

<style scoped>
.ticket-detail {
  max-width: 800px;
  margin: 20px auto;
  padding: 0 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ticket-content {
  display: flex;
  gap: 40px;
  padding: 20px 0;
}

.info-section {
  flex: 1;
}

.concert-title {
  font-size: 24px;
  color: var(--text-strong);
  margin: 0 0 20px 0;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  color: var(--text);
  font-size: 16px;
}

.info-item .el-icon {
  margin-right: 10px;
  font-size: 18px;
  color: var(--text-muted);
}

.sub-info {
  margin-top: -10px;
  padding-left: 28px;
  font-size: 14px;
  color: var(--text-muted);
}

.qrcode-section {
  width: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-left: 1px solid #EBEEF5;
  padding-left: 40px;
}

.qrcode-img {
  padding: 10px;
  background-color: #fff;
  border-radius: 8px;
  margin-bottom: 16px;
}

.invalid-ticket {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background-color: rgba(226, 84, 63, 0.08);
  border-radius: 8px;
  color: var(--el-color-danger);
}

.invalid-ticket p {
  margin-top: 16px;
  font-size: 16px;
  font-weight: bold;
}

.qrcode-tip {
  margin: 15px 0 5px 0;
  color: var(--text-strong);
  font-weight: 500;
}

.sub-tip {
  margin: 0;
  font-size: 12px;
  color: #F56C6C;
}

.actions {
  margin-top: 20px;
  text-align: center;
  border-top: 1px solid #EBEEF5;
  padding-top: 20px;
}

@media (max-width: 768px) {
  .ticket-content {
    flex-direction: column-reverse;
    gap: 20px;
  }
  
  .qrcode-section {
    width: 100%;
    border-left: none;
    padding-left: 0;
    border-bottom: 1px solid #EBEEF5;
    padding-bottom: 20px;
  }
}
</style>
