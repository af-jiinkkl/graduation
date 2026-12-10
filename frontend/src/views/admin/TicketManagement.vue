<template>
  <div class="ticket-management">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>电子票统计管理</span>
          <div class="header-actions">
            <el-input
              v-model="concertName"
              placeholder="搜索演唱会名称"
              style="width: 200px; margin-right: 10px"
              clearable
              @clear="fetchStatistics"
              @keyup.enter="fetchStatistics"
            />
            <el-button type="primary" @click="fetchStatistics">查询</el-button>
            <el-button type="success" @click="handleExport">导出 Excel</el-button>
          </div>
        </div>
      </template>

      <el-table :data="statisticsList" v-loading="loading" border stripe>
        <el-table-column prop="concertName" label="演唱会名称" min-width="200" show-overflow-tooltip />
        <el-table-column prop="totalTickets" label="总票数" align="center" />
        <el-table-column prop="soldTickets" label="已售票数" align="center" />
        <el-table-column prop="checkedTickets" label="已核销数" align="center" />
        <el-table-column prop="totalSales" label="总销售额" align="center">
          <template #default="{ row }">
            ¥{{ row.totalSales.toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column label="售卖进度" width="180" align="center">
          <template #default="{ row }">
            <el-progress 
              :percentage="Math.round((row.soldTickets / row.totalTickets) * 100) || 0" 
              :status="row.soldTickets === row.totalTickets ? 'success' : ''"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Ticket } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const loading = ref(false)
const concertName = ref('')
const statisticsList = ref([])

const fetchStatistics = async () => {
  loading.ref = true
  try {
    const res = await request.get('/admin/tickets/statistics', {
      params: { concertName: concertName.value }
    })
    if (res.code === 200) {
      statisticsList.value = res.data
    }
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  } finally {
    loading.value = false
  }
}

const handleExport = () => {
  // 直接通过 window.open 或创建 a 标签下载
  const url = `${import.meta.env.VITE_API_BASE_URL}/admin/tickets/export`
  window.open(url, '_blank')
}

onMounted(() => {
  fetchStatistics()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-actions {
  display: flex;
  align-items: center;
}
</style>
