<template>
  <MainLayout>
    <div class="concert-list">
      <el-card class="search-card">
        <el-form :inline="true" :model="searchForm">
          <el-form-item label="演唱会名称">
            <el-input v-model="searchForm.name" placeholder="搜索演唱会" clearable />
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="searchForm.city" placeholder="城市" clearable />
          </el-form-item>
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <div class="concert-grid" v-loading="loading">
        <el-card
          v-for="concert in concerts"
          :key="concert.id"
          class="concert-card"
          shadow="hover"
          @click="goToDetail(concert.id)"
        >
          <img :src="concert.posterImageUrl || fallbackImg" class="concert-poster" @error="onImgError" />
          <div class="concert-info">
            <h3>{{ concert.name }}</h3>
            <p class="time">
              <el-icon><Calendar /></el-icon>
              {{ formatDate(concert.date) }}
            </p>
            <p class="venue" v-if="concert.venueName">
              <el-icon><Location /></el-icon>
              {{ concert.venueName }} - {{ concert.venueAddress }}
            </p>
            <p class="artist" v-if="concert.artistNames && concert.artistNames.length">
              <el-icon><User /></el-icon>
              {{ concert.artistNames.join(', ') }}
            </p>
            <div class="concert-footer">
              <el-tag :type="getStatusType(concert.status)">{{ getStatusText(concert.status) }}</el-tag>
            </div>
          </div>
        </el-card>
      </div>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="handlePageChange"
      />

      <el-empty v-if="concerts.length === 0" description="暂无演唱会" />
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Calendar, User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'

const router = useRouter()

const fallbackImg = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMgAAADICAYAAACtWK6eAAAAAklEQVR4nO3BMQEAAADCoPdPbQ0PoAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAC4G0RrAAE2kWv/AAAAAElFTkSuQmCC'

const onImgError = (e) => {
  e.target.src = fallbackImg
  e.target.onerror = null
}

const searchForm = ref({
  name: '',
  city: '',
  dateRange: null
})

const concerts = ref([])
const currentPage = ref(1)
const pageSize = ref(12)
const total = ref(0)
const loading = ref(false)

onMounted(() => {
  loadConcerts()
})

const loadConcerts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    
    if (searchForm.value.name) {
      params.name = searchForm.value.name
    }
    
    if (searchForm.value.city) {
      params.city = searchForm.value.city
    }
    
    if (searchForm.value.dateRange && searchForm.value.dateRange.length === 2) {
      params.startDate = searchForm.value.dateRange[0].toISOString().slice(0, 19).replace('T', ' ')
      params.endDate = searchForm.value.dateRange[1].toISOString().slice(0, 19).replace('T', ' ')
    }
    
    const response = await request.get('/concerts', { params })
    
    // 响应拦截器已经处理了 code !== 200 的情况，这里直接使用 response.data
    const pageData = response.data
    concerts.value = pageData.records || []
    total.value = pageData.total || 0
  } catch (error) {
    console.error('加载演唱会列表失败:', error)
    // 错误已经在响应拦截器中显示了，这里不需要再显示
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadConcerts()
}

const handleReset = () => {
  searchForm.value = {
    name: '',
    city: '',
    dateRange: null
  }
  handleSearch()
}

const handlePageChange = (page) => {
  currentPage.value = page
  loadConcerts()
}

const goToDetail = (id) => {
  router.push(`/concerts/${id}`)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getStatusType = (status) => {
  const statusMap = {
    0: 'info',    // 待售票
    1: 'success', // 售票中
    2: 'warning', // 票已售罄
    3: 'info',    // 演出结束
    4: 'danger'   // 已取消
  }
  return statusMap[status] || 'info'
}

const getStatusText = (status) => {
  const statusMap = {
    0: '待售票',
    1: '售票中',
    2: '票已售罄',
    3: '演出结束',
    4: '已取消'
  }
  return statusMap[status] || '未知'
}
</script>

<style scoped>
.concert-list {
  max-width: 1200px;
  margin: 0 auto;
}

.search-card {
  margin-bottom: 24px;
}

.concert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 24px;
}

.concert-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.concert-card:hover {
  transform: translateY(-4px);
}

.concert-poster {
  width: 100%;
  height: 200px;
  object-fit: cover;
  border-radius: 4px;
}

.concert-info {
  padding: 16px 0;
}

.concert-info h3 {
  font-size: 18px;
  margin-bottom: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.concert-info p {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 14px;
  margin-bottom: 8px;
}

.concert-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.price {
  font-size: 20px;
  font-weight: bold;
  color: #f56c6c;
}

.pagination {
  display: flex;
  justify-content: center;
}
</style>
