<template>
  <div class="artist-management">
    <el-card>
      <div class="header">
        <h2>艺人管理</h2>
        <div class="actions">
          <el-button type="success" @click="handleExport">
            导出 Excel
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增艺人
          </el-button>
        </div>
      </div>
      
      <el-table :data="artists" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="艺人名称" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            {{ getTypeLabel(row.type) }}
          </template>
        </el-table-column>
        <el-table-column prop="genre" label="音乐风格" />
        <el-table-column prop="country" label="国籍" />
        <el-table-column prop="bio" label="简介" show-overflow-tooltip />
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
        @current-change="fetchArtists"
      />
    </el-card>
    
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="艺人名称">
          <el-input v-model="form.name" placeholder="请输入艺人名称" />
        </el-form-item>
        <el-form-item label="艺人类型">
          <el-select v-model="form.type" placeholder="请选择艺人类型">
            <el-option label="个人" :value="1" />
            <el-option label="乐队" :value="2" />
            <el-option label="合唱团" :value="3" />
            <el-option label="表演团体" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="音乐风格">
          <el-input v-model="form.genre" placeholder="如：流行、摇滚、说唱等" />
        </el-form-item>
        <el-form-item label="国籍">
          <el-input v-model="form.country" placeholder="请输入国籍或地区" />
        </el-form-item>
        <el-form-item label="艺人简介">
          <el-input v-model="form.bio" type="textarea" :rows="3" placeholder="请输入艺人简介" />
        </el-form-item>
        <el-form-item label="头像">
          <div class="upload-row">
            <el-upload
              class="upload"
              action="/api/v1/artists/upload-avatar"
              name="file"
              accept="image/*"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleAvatarSuccess"
              :on-error="handleUploadError"
            >
              <el-button type="primary">上传头像</el-button>
            </el-upload>
          </div>
          <div class="preview" v-if="form.profileImageUrl">
            <img :src="form.profileImageUrl" alt="头像预览" class="avatar-img" />
          </div>
        </el-form-item>
        <el-form-item label="封面图">
          <div class="upload-row">
            <el-upload
              class="upload"
              action="/api/v1/artists/upload-header"
              name="file"
              accept="image/*"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleHeaderSuccess"
              :on-error="handleUploadError"
            >
              <el-button type="primary">上传封面图</el-button>
            </el-upload>
          </div>
          <div class="preview" v-if="form.headerImageUrl">
            <img :src="form.headerImageUrl" alt="封面预览" class="header-img" />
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
import request from '@/utils/request'
import axios from 'axios'

const loading = ref(false)
const artists = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('新增艺人')
const form = ref({
  id: null,
  name: '',
  type: null,
  genre: '',
  country: '',
  bio: '',
  profileImageUrl: '',
  headerImageUrl: ''
})

const typeLabels = {
  1: '个人',
  2: '乐队',
  3: '合唱团',
  4: '表演团体'
}

const getTypeLabel = (type) => {
  return typeLabels[type] || '未知'
}

const fetchArtists = async () => {
  loading.value = true
  try {
    const response = await request.get('/artists', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    artists.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载艺人列表失败')
  } finally {
    loading.value = false
  }
}

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/v1/artists/export', {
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
    link.setAttribute('download', `艺人列表_${new Date().toLocaleDateString()}.xlsx`)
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
  dialogTitle.value = '新增艺人'
  form.value = {
    id: null,
    name: '',
    type: null,
    genre: '',
    country: '',
    bio: '',
    profileImageUrl: '',
    headerImageUrl: ''
  }
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑艺人'
  form.value = { ...row }
  dialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该艺人吗？此操作不可恢复。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.delete(`/artists/${row.id}`)
    ElMessage.success('删除成功')
    fetchArtists()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await request.put(`/artists/${form.value.id}`, form.value)
    } else {
      await request.post('/artists', form.value)
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchArtists()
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

const handleAvatarSuccess = (res) => {
  if (res && res.code === 200 && res.data && res.data.url) {
    form.value.profileImageUrl = res.data.url
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleHeaderSuccess = (res) => {
  if (res && res.code === 200 && res.data && res.data.url) {
    form.value.headerImageUrl = res.data.url
    ElMessage.success('封面上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleUploadError = (err) => {
  ElMessage.error('上传失败')
}

onMounted(() => {
  fetchArtists()
})
</script>

<style scoped>
.artist-management {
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

.avatar-img {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 50%;
  border: 1px solid #e5e7eb;
}

.header-img {
  width: 100%;
  max-height: 240px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
}
</style>
