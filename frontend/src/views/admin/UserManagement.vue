<template>
  <div class="user-management">
    <el-card>
      <div class="header">
        <h2>用户管理</h2>
        <div class="actions">
          <el-button type="success" @click="handleExport">
            导出 Excel
          </el-button>
        </div>
      </div>
      
      <el-table :data="users" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="用户ID" width="100" />
        <el-table-column prop="account" label="账号" />
        <el-table-column prop="mobile" label="手机号" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column prop="role" label="角色">
          <template #default="{ row }">
            <el-tag :type="row.role === 1 ? 'danger' : 'primary'">
              {{ row.role === 1 ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              size="small" 
              @click="handleView(row)"
            >
              查看详情
            </el-button>
            <el-button 
              type="warning" 
              size="small" 
              @click="handleChangeRole(row)"
            >
              修改角色
            </el-button>
            <el-button 
              :type="row.status === 1 ? 'danger' : 'success'" 
              size="small" 
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
    
    <!-- 用户详情对话框 -->
    <el-dialog v-model="detailVisible" title="用户详情" width="600px">
      <el-descriptions :column="1" border v-if="currentUser">
        <el-descriptions-item label="用户ID">{{ currentUser.id }}</el-descriptions-item>
        <el-descriptions-item label="账号">{{ currentUser.account }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentUser.mobile || '-' }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ currentUser.email || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="currentUser.role === 1 ? 'danger' : 'primary'">
            {{ currentUser.role === 1 ? '管理员' : '普通用户' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="currentUser.status === 1 ? 'success' : 'danger'">
            {{ currentUser.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ currentUser.createTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ currentUser.updateTime || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import axios from 'axios'

const loading = ref(false)
const users = ref([])
const detailVisible = ref(false)
const currentUser = ref(null)

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/v1/users/export', {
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
    link.setAttribute('download', `用户列表_${new Date().toLocaleDateString()}.xlsx`)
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

const fetchUsers = async () => {
  loading.value = true
  try {
    const response = await request.get('/users')
    users.value = response.data || []
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

const handleView = async (row) => {
  try {
    const response = await request.get(`/users/${row.id}`)
    currentUser.value = response.data
    detailVisible.value = true
  } catch (error) {
    ElMessage.error('加载用户详情失败')
  }
}

const handleChangeRole = async (row) => {
  try {
    const result = await ElMessageBox.confirm(
      `当前角色：${row.role === 1 ? '管理员' : '普通用户'}，是否要切换为${row.role === 1 ? '普通用户' : '管理员'}？`,
      '修改角色',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    const newRole = row.role === 1 ? 2 : 1
    await request.put(`/users/${row.id}/role`, { role: newRole })
    ElMessage.success('角色修改成功')
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('角色修改失败')
    }
  }
}

const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用'
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', {
      type: 'warning'
    })
    await request.put(`/users/${row.id}/status`, { status: newStatus })
    ElMessage.success(`${action}成功`)
    fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${action}失败`)
    }
  }
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
}

h2 {
  margin-bottom: 20px;
}
</style>
