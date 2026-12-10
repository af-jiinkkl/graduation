<template>
  <MainLayout>
    <div class="concert-list page-container">
      <header class="list-head">
        <h1>全部演出</h1>
        <p v-if="total > 0">共 {{ total }} 场演出，挑一场去现场。</p>
        <p v-else>按名称、城市或时间找到想看的演出。</p>
      </header>

      <section class="filter-bar">
        <el-form :inline="true" :model="searchForm" class="filter-form">
          <el-form-item label="演出名称">
            <el-input v-model="searchForm.name" placeholder="搜索演唱会" clearable />
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="searchForm.city" placeholder="输入城市" clearable />
          </el-form-item>
          <el-form-item label="时间">
            <el-date-picker
              v-model="searchForm.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
            />
          </el-form-item>
          <el-form-item class="filter-actions">
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </section>

      <div v-loading="loading" class="grid-wrap">
        <div v-if="concerts.length > 0" class="concert-grid">
          <article
            v-for="concert in concerts"
            :key="concert.id"
            class="concert-card"
            @click="goToDetail(concert.id)"
          >
            <div class="poster">
              <img
                :src="concert.posterImageUrl || fallbackImg"
                :alt="concert.name"
                @error="onImgError"
              />
              <el-tag
                class="poster-tag"
                :type="getStatusType(concert.status)"
                effect="dark"
              >{{ getStatusText(concert.status) }}</el-tag>
            </div>
            <div class="concert-info">
              <h3 :title="concert.name">{{ concert.name }}</h3>
              <p class="meta-line">
                <el-icon><Calendar /></el-icon>
                <span class="mono">{{ formatDate(concert.date) }}</span>
              </p>
              <p v-if="concert.venueName" class="meta-line" :title="concert.venueName">
                <el-icon><Location /></el-icon>
                <span>{{ concert.venueName }} · {{ concert.venueAddress }}</span>
              </p>
              <p
                v-if="concert.artistNames && concert.artistNames.length"
                class="meta-line"
                :title="concert.artistNames.join(', ')"
              >
                <el-icon><User /></el-icon>
                <span>{{ concert.artistNames.join(', ') }}</span>
              </p>
            </div>
          </article>
        </div>
        <el-empty v-else description="还没有符合条件的演出，换个条件试试" />
      </div>

      <el-pagination
        v-if="total > 0"
        class="pagination"
        :current-page="currentPage"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        background
        @current-change="handlePageChange"
      />
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Calendar, User } from '@element-plus/icons-vue'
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

    const pageData = response.data
    concerts.value = pageData.records || []
    total.value = pageData.total || 0
  } catch (error) {
    console.error('加载演唱会列表失败:', error)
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
    0: 'info',
    1: 'success',
    2: 'warning',
    3: 'info',
    4: 'danger'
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
.list-head {
  margin-bottom: 26px;
}

.list-head h1 {
  margin: 0 0 8px;
  color: var(--text-strong);
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.01em;
}

.list-head p {
  margin: 0;
  color: var(--text-muted);
  font-size: 14px;
}

.filter-bar {
  margin-bottom: 28px;
  padding: 20px 24px 4px;
  background: var(--paper);
  border-radius: 18px;
  box-shadow: var(--shadow-card);
}

.filter-form :deep(.el-form-item) {
  margin-right: 20px;
}

.filter-form :deep(.el-form-item__label) {
  color: var(--text);
  font-weight: 600;
}

.filter-actions {
  margin-left: auto;
}

.grid-wrap {
  min-height: 200px;
}

.concert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 24px;
}

.concert-card {
  background: var(--paper);
  border-radius: 18px;
  overflow: hidden;
  cursor: pointer;
  box-shadow: var(--shadow-card);
  transition: transform 0.28s ease, box-shadow 0.28s ease;
}

.concert-card:hover {
  transform: translateY(-6px);
  box-shadow: var(--shadow-card-hover);
}

.poster {
  position: relative;
  overflow: hidden;
}

.poster img {
  display: block;
  width: 100%;
  aspect-ratio: 3 / 4;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.concert-card:hover .poster img {
  transform: scale(1.04);
}

.poster-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  backdrop-filter: blur(6px);
}

.concert-info {
  padding: 16px 18px 18px;
}

.concert-info h3 {
  margin: 0 0 10px;
  color: var(--text-strong);
  font-size: 17px;
  font-weight: 700;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.meta-line {
  display: flex;
  align-items: center;
  gap: 7px;
  margin: 5px 0;
  color: var(--text-muted);
  font-size: 13px;
}

.meta-line .el-icon {
  color: #b3a9c9;
}

.meta-line span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.pagination {
  margin-top: 34px;
}

@media (max-width: 760px) {
  .filter-bar {
    padding: 16px 16px 0;
  }

  .filter-form {
    display: flex;
    flex-direction: column;
  }

  .filter-actions {
    margin-left: 0;
  }

  .concert-grid {
    grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
    gap: 16px;
  }

  .concert-info {
    padding: 13px 14px 15px;
  }

  .concert-info h3 {
    font-size: 15px;
  }
}
</style>
