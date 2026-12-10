<template>
  <div class="refund-management">
    <el-card>
      <div class="header">
        <h2>退订单处理</h2>
        <div class="actions">
          <el-button type="success" @click="handleExport">
            导出 Excel
          </el-button>
        </div>
      </div>
      
      <!-- 筛选条件 -->
      <el-form :inline="true" style="margin-bottom: 20px;">
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部" clearable @change="fetchRefunds">
            <el-option label="全部" :value="null" />
            <el-option label="待审核" :value="0" />
            <el-option label="已同意" :value="1" />
            <el-option label="已拒绝" :value="2" />
          </el-select>
        </el-form-item>
      </el-form>
      
      <el-table :data="refunds" style="width: 100%" v-loading="loading">
        <el-table-column prop="refund.id" label="退款ID" width="100" />
        <el-table-column prop="refund.orderId" label="订单ID" width="100" />
        <el-table-column label="演唱会">
          <template #default="{ row }">
            {{ row.concert?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="用户">
          <template #default="{ row }">
            {{ row.user?.account || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="退款金额">
          <template #default="{ row }">
            ¥{{ row.refund.amount }}
          </template>
        </el-table-column>
        <el-table-column prop="refund.reason" label="退款原因" show-overflow-tooltip />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.refund.status)">
              {{ getStatusText(row.refund.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="申请时间" width="180">
          <template #default="{ row }">
            {{ row.refund.createTime }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button 
              v-if="row.refund.status === 0" 
              type="success" 
              size="small" 
              @click="handleApprove(row)"
            >
              同意
            </el-button>
            <el-button 
              v-if="row.refund.status === 0" 
              type="danger" 
              size="small" 
              @click="handleReject(row)"
            >
              拒绝
            </el-button>
            <el-button 
              type="primary" 
              size="small" 
              @click="handleView(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
      <el-pagination
        v-model:current-page="queryParams.page"
        v-model:page-size="queryParams.size"
        :total="total"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="fetchRefunds"
        @current-change="fetchRefunds"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="退订单详情" width="600px">
      <el-descriptions :column="1" border v-if="currentDetail">
        <el-descriptions-item label="订单ID">{{ currentDetail.refund.orderId }}</el-descriptions-item>
        <el-descriptions-item label="订单号">{{ currentDetail.order?.orderNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="演唱会">{{ currentDetail.concert?.name || '-' }}</el-descriptions-item>
        <el-descriptions-item label="场馆">{{ currentDetail.concert?.venueName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="演出时间">{{ currentDetail.concert?.date || '-' }}</el-descriptions-item>
        <el-descriptions-item label="用户">{{ currentDetail.user?.account || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购买票档">{{ currentDetail.order?.fareName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="购买数量">{{ currentDetail.order?.quantity || 0 }}张</el-descriptions-item>
        <el-descriptions-item label="退款金额">¥{{ currentDetail.refund.amount }}</el-descriptions-item>
        <el-descriptions-item label="退款原因">{{ currentDetail.refund.reason }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentDetail.refund.status)">
            {{ getStatusText(currentDetail.refund.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentDetail.refund.createTime }}</el-descriptions-item>
        <el-descriptions-item label="处理时间">{{ currentDetail.refund.updateTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ currentDetail.refund.remark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import axios from 'axios'

const loading = ref(false)
const refunds = ref([])
const total = ref(0)
const detailVisible = ref(false)
const currentDetail = ref(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  status: null
})

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/v1/refunds/export', {
      headers: { 'Authorization': token },
      responseType: 'blob'
    })
    
    if (response.data.type === 'application/json') {
      const reader = new FileReader()
      reader.onload = () => {
        try {
          const res = JSON.parse(reader.result)
          ElMessage.error(res.message || '导出失败')
        } catch (e) {
          ElMessage.error('导出失败')
        }
      }
      reader.readAsText(response.data)
      return
    }
    
    const url = window.URL.createObjectURL(new Blob([response.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', `退款申请列表_${new Date().toLocaleDateString()}.xlsx`)
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败')
  }
}

const getStatusType = (status) => {
  const map = {
    0: 'warning',  // 待审核
    1: 'success',  // 已同意
    2: 'danger'    // 已拒绝
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    0: '待审核',
    1: '已同意',
    2: '已拒绝'
  }
  return map[status] || '未知'
}

const fetchRefunds = async () => {
  loading.value = true
  try {
    const params = {
      page: queryParams.page,
      size: queryParams.size
    }
    if (queryParams.status !== null) {
      params.status = queryParams.status
    }
    
    const response = await request.get('/refunds/admin/all', { params })
    refunds.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载退款列表失败')
  } finally {
    loading.value = false
  }
}

const handleApprove = async (row) => {
  try {
    const result = await ElMessageBox.prompt('请输入备注（可选）', '同意退款', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.*/,
      inputPlaceholder: '请输入备注'
    })
    
    await request.post(`/refunds/admin/${row.refund.id}/approve`, {
      remark: result.value || ''
    })
    
    ElMessage.success('已同意退款')
    fetchRefunds()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleReject = async (row) => {
  try {
    const result = await ElMessageBox.prompt('请输入拒绝原因', '拒绝退款', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '拒绝原因不能为空'
    })
    
    await request.post(`/refunds/admin/${row.refund.id}/reject`, {
      remark: result.value
    })
    
    ElMessage.success('已拒绝退款')
    fetchRefunds()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleView = async (row) => {
  try {
    const response = await request.get(`/refunds/admin/${row.refund.id}`)
    currentDetail.value = response.data
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载退款详情失败')
  }
}

onMounted(() => {
  fetchRefunds()
})
</script>

<style scoped>
.refund-management {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
}
</style>
