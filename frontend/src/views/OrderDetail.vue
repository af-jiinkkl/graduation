<template>
  <MainLayout>
    <div class="order-detail">
      <el-card v-loading="loading">
        <template #header>
          <div class="card-header">
            <span>订单详情</span>
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </div>
        </template>

        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号" :span="2">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单标题" :span="2">{{ order.subject }}</el-descriptions-item>
          <el-descriptions-item label="订单描述" :span="2">{{ order.body }}</el-descriptions-item>
          
          <el-descriptions-item label="订单状态">
            <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="购买数量">{{ order.quantity }} 张</el-descriptions-item>
          
          <el-descriptions-item label="订单金额">
            <span class="amount">¥{{ order.amount }}</span>
          </el-descriptions-item>
          
          <el-descriptions-item label="下单时间">
            {{ formatDate(order.createTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDate(order.updateTime) }}
          </el-descriptions-item>
          
          <el-descriptions-item label="二维码标识" :span="2" v-if="order.qrCodeToken">
            {{ order.qrCodeToken }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="action-section">
          <el-button
            v-if="order.status === 0"
            type="primary"
            size="large"
            @click="handlePay"
          >
            立即支付
          </el-button>
          <el-button
            v-if="order.status === 0"
            size="large"
            @click="handleCancel"
          >
            取消订单
          </el-button>
          <el-button
            v-if="order.status === 1"
            size="large"
            @click="handleRefund"
          >
            申请退款
          </el-button>
          <el-button
            v-if="order.status === 1 && order.qrCodeToken"
            type="success"
            size="large"
            @click="goToTickets"
          >
            查看电子票
          </el-button>
          <el-button size="large" @click="$router.back()">返回</el-button>
        </div>
      </el-card>

      <el-dialog
        v-model="refundDialogVisible"
        title="申请退款"
        width="30%"
        :before-close="handleRefundDialogClose"
      >
        <el-form :model="refundForm" label-width="80px">
          <el-form-item label="退款原因">
            <el-input
              v-model="refundForm.reason"
              type="textarea"
              placeholder="请输入退款原因"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <span class="dialog-footer">
            <el-button @click="refundDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="confirmRefund">
              确认退款
            </el-button>
          </span>
        </template>
      </el-dialog>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()

const order = ref({})
const loading = ref(false)

const refundDialogVisible = ref(false)
const refundForm = ref({
  orderId: null,
  reason: ''
})

onMounted(() => {
  loadOrderDetail()
})

const loadOrderDetail = async () => {
  const orderId = route.params.id
  loading.value = true
  try {
    const response = await request.get(`/orders/${orderId}`)
    order.value = response.data
  } catch (error) {
    ElMessage.error('加载订单详情失败')
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  try {
    const response = await request.post('/payments', {
      orderId: order.value.id
    })
    // 支付宝支付表单
    const div = document.createElement('div')
    div.innerHTML = response.data
    document.body.appendChild(div)
    document.forms[0].submit()
  } catch (error) {
    ElMessage.error('创建支付失败')
  }
}

const handleCancel = async () => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.post(`/orders/${order.value.id}/cancel`)
    ElMessage.success('订单已取消')
    router.push('/orders')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消订单失败')
    }
  }
}

const handleRefund = () => {
  refundForm.value.orderId = order.value.id
  refundForm.value.reason = ''
  refundDialogVisible.value = true
}

const handleRefundDialogClose = () => {
  refundDialogVisible.value = false
}

const confirmRefund = async () => {
  if (!refundForm.value.reason) {
    ElMessage.warning('请输入退款原因')
    return
  }
  try {
    await request.post('/payments/refund', {
      orderId: refundForm.value.orderId,
      reason: refundForm.value.reason
    })
    ElMessage.success('退款申请已提交')
    refundDialogVisible.value = false
    loadOrderDetail()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '退款申请失败')
  }
}

const goToTickets = () => {
  router.push(`/tickets?orderId=${order.value.id}`)
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',  // 待支付
    1: 'success',  // 支付成功
    2: 'info',     // 支付关闭
    3: 'warning',  // 退款中
    4: 'danger',   // 已退款
    5: 'danger',   // 退款失败
    6: 'info'      // 已核销
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待支付',
    1: '支付成功',
    2: '支付关闭',
    3: '退款中',
    4: '已退款',
    5: '退款失败',
    6: '已核销'
  }
  return textMap[status] !== undefined ? textMap[status] : '未知状态'
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.order-detail {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.amount {
  font-size: 20px;
  font-weight: bold;
  color: var(--spotlight);
}

.action-section {
  margin-top: 32px;
  padding-top: 24px;
  border-top: 1px solid var(--line);
  text-align: center;
  display: flex;
  gap: 16px;
  justify-content: center;
}
</style>