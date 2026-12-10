<template>
  <MainLayout>
    <div class="order-list">
      <el-card class="filter-card">
        <el-radio-group v-model="statusFilter" @change="handleFilterChange">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button :label="0">待支付</el-radio-button>
          <el-radio-button :label="1">已支付</el-radio-button>
          <el-radio-button :label="2">已取消</el-radio-button>
          <el-radio-button :label="4">已退款</el-radio-button>
          <el-radio-button :label="5">退款失败</el-radio-button>
          <el-radio-button :label="6">已核销</el-radio-button>
        </el-radio-group>
      </el-card>

      <el-card v-for="order in orders" :key="order.id" class="order-card">
        <div class="order-header">
          <span class="order-no">订单号: {{ order.orderNo }}</span>
          <el-tag :type="getStatusType(order.status)">{{ getStatusText(order.status) }}</el-tag>
        </div>
        <el-divider />
        <div class="order-content">
          <div class="order-info">
            <h3>{{ order.subject }}</h3>
            <p>数量: {{ order.quantity }} 张</p>
            <p>下单时间: {{ formatDate(order.createTime) }}</p>
          </div>
          <div class="order-actions">
            <div class="order-price">¥{{ order.amount }}</div>
            <div class="action-buttons">
              <el-button
                v-if="order.status === 0"
                type="primary"
                @click="handlePay(order)"
              >
                去支付
              </el-button>
              <el-button
                v-if="order.status === 0"
                @click="handleCancel(order.id)"
              >
                取消订单
              </el-button>
              <el-button
                v-if="order.status === 1"
                @click="handleRefund(order)"
              >
                申请退款
              </el-button>
              <el-button @click="goToDetail(order.id)">查看详情</el-button>
              <el-button
                v-if="order.status === 1"
                @click="goToTickets(order.id)"
              >
                查看电子票
              </el-button>
            </div>
          </div>
        </div>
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

      <el-empty v-if="orders.length === 0" description="暂无订单" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'

const router = useRouter()

const orders = ref([])
const statusFilter = ref(null)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)

const refundDialogVisible = ref(false)
const refundForm = ref({
  orderId: null,
  reason: ''
})

onMounted(() => {
  loadOrders()
})

const loadOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (statusFilter.value !== null) {
      params.status = statusFilter.value
    }
    const response = await request.get('/orders', { params })
    orders.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleFilterChange = () => {
  currentPage.value = 1
  loadOrders()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadOrders()
}

const handlePay = async (order) => {
  try {
    const response = await request.post('/payments', {
      orderId: order.id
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

const handleCancel = async (orderId) => {
  try {
    await ElMessageBox.confirm('确定要取消该订单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await request.post(`/orders/${orderId}/cancel`)
    ElMessage.success('订单已取消')
    loadOrders()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消订单失败')
    }
  }
}

const handleRefund = (order) => {
  refundForm.value.orderId = order.id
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
    loadOrders()
  } catch (error) {
    ElMessage.error(error.response?.data?.msg || '退款申请失败')
  }
}

const goToDetail = (orderId) => {
  router.push(`/orders/${orderId}`)
}

const goToTickets = (orderId) => {
  router.push(`/tickets?orderId=${orderId}`)
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',  // 待支付
    1: 'success',  // 已支付
    2: 'info',     // 已取消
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
    1: '已支付',
    2: '已取消',
    3: '退款中',
    4: '已退款',
    5: '退款失败',
    6: '已核销'
  }
  return textMap[status] !== undefined ? textMap[status] : '未知状态'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}
</script>

<style scoped>
.order-list {
  max-width: 1000px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 24px;
}

.order-card {
  margin-bottom: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-no {
  font-weight: bold;
  color: var(--text);
}

.order-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.order-info h3 {
  font-size: 18px;
  margin-bottom: 12px;
}

.order-info p {
  color: var(--text-muted);
  margin-bottom: 8px;
}

.order-actions {
  text-align: right;
}

.order-price {
  font-size: 24px;
  font-weight: bold;
  color: var(--spotlight);
  margin-bottom: 12px;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.pagination {
  display: flex;
  justify-content: center;
  margin-top: 24px;
}

@media (max-width: 720px) {
  .filter-card :deep(.el-radio-group) {
    flex-wrap: wrap;
    gap: 6px;
  }

  .order-content {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .order-actions {
    width: 100%;
    text-align: left;
  }

  .action-buttons {
    flex-wrap: wrap;
  }

  .action-buttons .el-button {
    margin-left: 0;
  }
}
</style>
