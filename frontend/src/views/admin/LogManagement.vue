<template>
  <div class="log-management">
    <el-card>
      <h2>日志管理</h2>
      
      <div class="filter-bar">
        <el-select v-model="filterType" placeholder="操作类型" clearable style="width: 150px">
          <el-option label="全部" value="" />
          <el-option label="登录" value="LOGIN" />
          <el-option label="下单" value="ORDER" />
          <el-option label="退款" value="REFUND" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="margin-left: 10px"
        />
        <el-button type="primary" @click="fetchLogs" style="margin-left: 10px">查询</el-button>
        <el-button type="success" @click="handleExport" style="margin-left: 10px">导出 Excel</el-button>
      </div>
      
      <el-table :data="logs" style="width: 100%; margin-top: 20px" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="operationType" label="操作类型" width="100" />
        <el-table-column prop="method" label="方法" show-overflow-tooltip />
        <el-table-column prop="params" label="参数" show-overflow-tooltip />
        <el-table-column prop="result" label="结果" width="100">
          <template #default="{ row }">
            <el-tag :type="row.result === 'SUCCESS' ? 'success' : 'danger'">
              {{ row.result }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ipAddress" label="IP地址" width="150" />
        <el-table-column prop="operationTime" label="操作时间" width="180" />
        <el-table-column prop="duration" label="耗时(ms)" width="100" />
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchLogs"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

import axios from 'axios'

const loading = ref(false)
const logs = ref([])
const filterType = ref('')
const dateRange = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const fetchLogs = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    }
    
    if (filterType.value) {
      params.operationType = filterType.value
    }
    
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0].toISOString()
      params.endTime = dateRange.value[1].toISOString()
    }
    
    const response = await request.get('/logs/operations', { params })
    logs.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载日志失败')
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    // 导出所有数据，不带任何筛选参数
    const params = {}
    
    const response = await axios.get('/api/v1/logs/export', {
      params,
      headers: {
        'Authorization': token
      },
      responseType: 'blob'
    })
    
    // 检查是否返回了 JSON 格式的错误信息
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
    link.setAttribute('download', `操作日志_${new Date().toLocaleDateString()}.xlsx`)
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

onMounted(() => {
  fetchLogs()
})
</script>

<style scoped>
.log-management {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
}

.filter-bar {
  display: flex;
  align-items: center;
}
</style>
