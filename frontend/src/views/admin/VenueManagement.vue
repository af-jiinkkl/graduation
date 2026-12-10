<template>
  <div class="venue-management">
    <el-card>
      <div class="header">
        <h2>场馆管理</h2>
        <div class="actions">
          <el-button type="success" @click="handleExport">
            导出 Excel
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增场馆
          </el-button>
        </div>
      </div>
      
      <el-table :data="venues" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="场馆名称" />
        <el-table-column prop="city" label="城市" />
        <el-table-column prop="position" label="位置" />
        <el-table-column prop="latitude" label="纬度" />
        <el-table-column prop="longitude" label="经度" />
        <el-table-column prop="description" label="描述" show-overflow-tooltip />
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchVenues"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="场馆名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="form.city" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.position" />
        </el-form-item>
        <el-form-item label="纬度">
          <el-input-number v-model="form.latitude" :precision="2" :step="0.01" style="width: 100%" />
        </el-form-item>
        <el-form-item label="经度">
          <el-input-number v-model="form.longitude" :precision="2" :step="0.01" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="布局图">
          <div class="upload-row">
            <el-upload
              class="upload"
              action="/api/v1/venues/upload-layout"
              name="file"
              accept="image/*"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
            >
              <el-button type="primary">上传布局图</el-button>
            </el-upload>
          </div>
          <div class="preview" v-if="form.layoutImageUrl">
            <img :src="form.layoutImageUrl" alt="布局图预览" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import axios from 'axios'
import request from '@/utils/request'

const loading = ref(false)
const venues = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('新增场馆')
const form = ref({
  id: null,
  name: '',
  city: '',
  position: '',
  latitude: null,
  longitude: null,
  description: '',
  layoutImageUrl: ''
})

const fetchVenues = async () => {
  loading.value = true
  try {
    const response = await request.get('/venues', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    venues.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载场馆列表失败')
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/v1/venues/export', {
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
    link.setAttribute('download', `场馆列表_${new Date().toLocaleDateString()}.xlsx`)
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

const handleAdd = () => {
  dialogTitle.value = '新增场馆'
  form.value = { id: null, name: '', city: '', position: '', latitude: null, longitude: null, description: '', layoutImageUrl: '' }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑场馆'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该场馆吗？此操作不可恢复。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.delete(`/venues/${row.id}`)
    ElMessage.success('删除成功')
    fetchVenues()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await request.put(`/venues/${form.value.id}`, form.value)
    } else {
      await request.post('/venues', form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchVenues()
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const uploadHeaders = {
  Authorization: localStorage.getItem('token') || ''
}

const beforeUpload = (file) => {
  const isAllowedType = ['image/jpeg', 'image/png'].includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10
  if (!isAllowedType) {
    ElMessage.error('仅支持 JPG/PNG 格式的图片')
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
  }
  return isAllowedType && isLt10M
}

const handleUploadSuccess = (res) => {
  if (res && res.code === 200 && res.data && res.data.url) {
    form.value.layoutImageUrl = res.data.url
    ElMessage.success('上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

onMounted(() => {
  fetchVenues()
})
</script>

<style scoped>
.venue-management {
  padding: 20px;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header h2 {
  margin: 0;
}

.el-pagination {
  margin-top: 20px;
  justify-content: center;
}

.upload-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.preview {
  margin-top: 12px;
}

.preview img {
  max-width: 100%;
  height: auto;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
}
</style>
