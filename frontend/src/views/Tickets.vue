<template>
  <MainLayout>
    <div class="tickets">
      <el-card 
        v-for="ticket in tickets" 
        :key="ticket.ticketId" 
        class="ticket-card"
        @click="$router.push(`/tickets/${ticket.ticketId}`)"
        style="cursor: pointer"
      >
        <div class="ticket-content">
          <div class="ticket-info">
            <h3>{{ ticket.concertName }}</h3>
            <p>票号: {{ ticket.ticketNo }}</p>
            <p>票档: {{ ticket.fareName }}</p>
            <p>演出时间: {{ formatDate(ticket.startTime) }}</p>
            <el-tag :type="getStatusType(ticket)">{{ getStatusText(ticket) }}</el-tag>
          </div>
          <div class="ticket-qrcode">
            <template v-if="ticket.orderStatus === 1 || ticket.orderStatus === 6">
              <img :src="ticket.qrCode" alt="二维码" class="qrcode-image" />
              <p class="qrcode-tip" v-if="ticket.status === 0">请在入场时出示此二维码</p>
              <p class="qrcode-tip" v-else style="color: #67C23A">该电子票已核销使用</p>
            </template>
            <template v-else>
               <div class="invalid-ticket">
                 <p style="color: #F56C6C; margin: 0; font-weight: bold;">电子票已失效</p>
                 <p class="qrcode-tip">该订单已退款</p>
               </div>
            </template>
          </div>
        </div>
      </el-card>

      <el-empty v-if="tickets.length === 0" description="暂无电子票" />
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const route = useRoute()
const tickets = ref([])
const loading = ref(false)

onMounted(() => {
  loadTickets()
})

const loadTickets = async () => {
  loading.value = true
  try {
    const params = {}
    if (route.query.orderId) {
      params.orderId = route.query.orderId
    }
    const response = await request.get('/tickets', { params })
    tickets.value = response.data.map(ticket => ({
      ...ticket,
      ticketId: ticket.ticketId,
      concertName: ticket.concertTitle,
      ticketNo: ticket.ticketNo,
      fareName: ticket.fareName,
      startTime: ticket.startTime,
      status: ticket.status,
      orderStatus: ticket.orderStatus,
      qrCode: `/api/v1/tickets/${ticket.ticketId}/qrcode`
    }))
  } catch (error) {
    ElMessage.error('加载电子票失败')
  } finally {
    loading.value = false
  }
}

const getStatusType = (ticket) => {
  // 6 是已核销，1 是已支付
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

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.tickets {
  max-width: 900px;
  margin: 0 auto;
}

.ticket-card {
  margin-bottom: 24px;
}

.ticket-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ticket-info h3 {
  font-size: 20px;
  margin-bottom: 16px;
}

.ticket-info p {
  color: var(--text);
  margin-bottom: 8px;
}

.ticket-qrcode {
  text-align: center;
}

.qrcode-image {
  width: 150px;
  height: 150px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  padding: 8px;
}

.invalid-ticket {
  width: 150px;
  height: 150px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: rgba(226, 84, 63, 0.08);
  border: 1px solid rgba(226, 84, 63, 0.2);
  border-radius: 8px;
}

.qrcode-tip {
  margin-top: 12px;
  color: var(--text-muted);
  font-size: 14px;
}
</style>
