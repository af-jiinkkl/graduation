<template>
  <div class="concert-management">
    <el-card>
      <div class="header">
        <h2>演唱会管理</h2>
        <div class="actions">
          <el-button @click="handleExport">
            导出 Excel
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增演唱会
          </el-button>
        </div>
      </div>
      
      <el-table :data="concerts" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="演唱会名称" show-overflow-tooltip />
        <el-table-column prop="venueName" label="场馆" width="200" show-overflow-tooltip>
           <template #default="{ row }">
             {{ row.venueName || getVenueName(row.venueId) }}
           </template>
        </el-table-column>
        <el-table-column prop="date" label="演出时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.date) }}
          </template>
        </el-table-column>
        <el-table-column label="售票时间" width="200">
           <template #default="{ row }">
             <div style="font-size: 12px; color: var(--text);">
               <div>起: {{ formatDate(row.saleStartTime) || '未设置' }}</div>
               <div>止: {{ formatDate(row.saleEndTime) || '未设置' }}</div>
             </div>
           </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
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
        @current-change="fetchConcerts"
      />
    </el-card>
    
    <!-- 新增/编辑演唱会对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="演唱会名称">
          <el-input v-model="form.name" placeholder="请输入演唱会名称" />
        </el-form-item>
        <el-form-item label="场馆">
          <el-select v-model="form.venueId" placeholder="请选择场馆" style="width: 100%">
            <el-option
              v-for="venue in venues"
              :key="venue.id"
              :label="venue.name"
              :value="venue.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="场馆座位图" v-if="selectedVenueLayoutImage">
          <div class="layout-preview">
            <img :src="selectedVenueLayoutImage" alt="场馆座位图预览" class="layout-img" />
          </div>
        </el-form-item>
        <el-form-item label="演出时间">
          <el-date-picker
            v-model="form.date"
            type="datetime"
            placeholder="选择演出时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="售票开始时间">
          <el-date-picker
            v-model="form.saleStartTime"
            type="datetime"
            placeholder="选择售票开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="售票结束时间">
          <el-date-picker
            v-model="form.saleEndTime"
            type="datetime"
            placeholder="选择售票结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="演唱会状态" v-if="form.id">
          <el-select v-model="form.status" placeholder="请选择状态">
            <el-option label="待售票" :value="0" />
            <el-option label="售票中" :value="1" />
            <el-option label="票已售罄" :value="2" />
            <el-option label="演出结束" :value="3" />
            <el-option label="已取消" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="海报图">
          <div class="upload-row">
            <el-upload
              class="upload"
              action="/api/v1/concerts/upload-poster"
              name="file"
              accept="image/*"
              :headers="uploadHeaders"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handlePosterSuccess"
              :on-error="handleUploadError"
            >
              <el-button type="primary">上传海报</el-button>
            </el-upload>
          </div>
          <div class="preview" v-if="form.posterImageUrl">
            <img :src="form.posterImageUrl" alt="海报预览" class="poster-img" />
          </div>
        </el-form-item>
        <el-form-item label="演唱会描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入演唱会描述" />
        </el-form-item>
        <el-form-item label="艺人">
          <el-select v-model="form.artistIds" multiple placeholder="请选择艺人" style="width: 100%">
            <el-option
              v-for="artist in artists"
              :key="artist.id"
              :label="artist.name"
              :value="artist.id"
            />
          </el-select>
        </el-form-item>
        
        <el-divider content-position="left">票档设置</el-divider>
        
        <el-form-item label="票档列表">
          <div class="fare-setting">
            <!-- 标题行：仅显示一次 -->
            <div class="fare-header" v-if="form.fareList.length > 0">
              <span style="width: 140px; color: var(--text); font-size: 14px;">票档名称</span>
              <span style="width: 160px; color: var(--text); font-size: 14px;">价格(元)</span>
              <span style="width: 140px; color: var(--text); font-size: 14px;">总库存(张)</span>
              <span style="flex: 1; color: var(--text); font-size: 14px;">说明(可选)</span>
              <span style="width: 32px"></span>
            </div>

            <div v-for="(fare, index) in form.fareList" :key="index" class="fare-item">
              <el-input v-model="fare.name" placeholder="如: VIP区" style="width: 140px" />
              
              <el-input-number 
                v-model="fare.price" 
                :min="0" 
                :precision="2" 
                :step="10"
                placeholder="0.00" 
                style="width: 160px" 
              >
                <template #prefix>￥</template>
              </el-input-number>
              
              <el-input-number 
                v-model="fare.totalInventory" 
                :min="1" 
                :step="10"
                placeholder="100" 
                style="width: 140px" 
              >
                <template #prefix>张</template>
              </el-input-number>
              
              <el-input v-model="fare.describe" placeholder="备注说明" style="flex: 1" />
              
              <el-button type="danger" :icon="Delete" circle @click="removeFare(index)" />
            </div>
            <el-button type="primary" plain @click="addFare" style="margin-top: 10px; width: 100%">
              <el-icon><Plus /></el-icon> 添加票档
            </el-button>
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
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import request from '@/utils/request'
import axios from 'axios'

const loading = ref(false)
const concerts = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('新增演唱会')
const form = ref({
  id: null,
  name: '',
  venueId: null,
  date: '',
  saleStartTime: '',
  saleEndTime: '',
  status: 0,
  posterImageUrl: '',
  description: '',
  artistIds: [],
  fareList: []
})

const venues = ref([])
const artists = ref([])

const selectedVenueLayoutImage = computed(() => {
  if (!form.value.venueId) return ''
  const venue = venues.value.find(v => v.id === form.value.venueId)
  return venue ? venue.layoutImageUrl : ''
})

const statusMap = {
  0: '待售票',
  1: '售票中',
  2: '票已售罄',
  3: '演出结束',
  4: '已取消'
}

const getStatusText = (status) => {
  return statusMap[status] || '未知'
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const getStatusType = (status) => {
  const map = {
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'info',
    4: 'danger'
  }
  return map[status] || 'info'
}

const getVenueName = (venueId) => {
  const venue = venues.value.find(v => v.id === venueId)
  return venue ? `${venue.name} (${venue.city})` : `未知场馆(${venueId})`
}

const handleExport = async () => {
  try {
    const token = localStorage.getItem('token')
    const response = await axios.get('/api/v1/concerts/export', {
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
    link.setAttribute('download', `演唱会列表_${new Date().toLocaleDateString()}.xlsx`)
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

const fetchConcerts = async () => {
  loading.value = true
  try {
    const response = await request.get('/concerts', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    concerts.value = response.data.records || []
    total.value = response.data.total || 0
  } catch (error) {
    ElMessage.error('加载演唱会列表失败')
  } finally {
    loading.value = false
  }
}

const fetchVenues = async () => {
  try {
    const response = await request.get('/venues', {
      params: {
        page: 1,
        size: 100
      }
    })
    venues.value = response.data.records || []
  } catch (error) {
    console.error('加载场馆列表失败', error)
  }
}

const fetchArtists = async () => {
  try {
    const response = await request.get('/artists', {
      params: {
        page: 1,
        size: 100
      }
    })
    artists.value = response.data.records || []
  } catch (error) {
    console.error('加载艺人列表失败', error)
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增演唱会'
  form.value = {
    id: null,
    name: '',
    venueId: null,
    date: '',
    saleStartTime: '',
    saleEndTime: '',
    status: 0,
    posterImageUrl: '',
    description: '',
    artistIds: [],
    fareList: []
  }
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑演唱会'
  try {
    const response = await request.get(`/concerts/${row.id}`)
    const { concert, artists, fares } = response.data
    form.value = {
      ...concert,
      artistIds: artists.map(a => a.id),
      fareList: fares.map(f => ({
        name: f.name,
        price: f.price,
        totalInventory: f.totalInventory,
        describe: f.describe
      }))
    }
    dialogVisible.value = true
  } catch (error) {
    ElMessage.error('加载详情失败')
  }
}

const addFare = () => {
  form.value.fareList.push({
    name: '',
    price: 0,
    totalInventory: 100,
    describe: ''
  })
}

const removeFare = (index) => {
  form.value.fareList.splice(index, 1)
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该演唱会吗？此操作不可恢复。',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    
    await request.delete(`/concerts/${row.id}`)
    ElMessage.success('删除成功')
    fetchConcerts()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
    await request.put(`/concerts/${form.value.id}`, form.value)
  } else {
    await request.post('/concerts', form.value)
  }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    fetchConcerts()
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

const handlePosterSuccess = (res) => {
  if (res && res.code === 200 && res.data && res.data.url) {
    form.value.posterImageUrl = res.data.url
    ElMessage.success('海报上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('上传失败')
}

onMounted(() => {
  fetchVenues()
  fetchArtists()
  fetchConcerts()
})
</script>

<style scoped>
.concert-management {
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

.poster-img {
  width: 160px;
  height: 220px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
}

.layout-preview {
  margin-top: 12px;
  width: 100%;
}

.layout-img {
  width: 100%;
  max-width: 400px;
  max-height: 300px;
  object-fit: contain;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
}

.fare-setting {
  width: 100%;
}

.fare-header {
  display: flex;
  gap: 10px;
  margin-bottom: 8px;
  padding-left: 2px;
}

.fare-item {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  align-items: center;
}
</style>
