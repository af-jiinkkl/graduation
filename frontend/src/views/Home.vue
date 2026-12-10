<template>
  <MainLayout>
    <div class="home">
      <el-card class="hero-section">
        <h1>欢迎来到演唱会票务管理系统</h1>
        <p class="subtitle">发现精彩演出，享受音乐盛宴</p>
        <el-button type="primary" size="large" @click="$router.push('/concerts')">
          浏览演唱会
        </el-button>
      </el-card>

      <div class="features">
        <el-row :gutter="24">
          <el-col :span="8">
            <el-card class="feature-card">
              <el-icon class="feature-icon" :size="48"><Tickets /></el-icon>
              <h3>在线购票</h3>
              <p>便捷的在线购票体验，支持多种支付方式</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="feature-card">
              <el-icon class="feature-icon" :size="48"><Checked /></el-icon>
              <h3>电子票</h3>
              <p>环保便捷的电子票，扫码即可入场</p>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="feature-card">
              <el-icon class="feature-icon" :size="48"><Bell /></el-icon>
              <h3>消息提醒</h3>
              <p>演出提醒和天气预警，不错过任何精彩</p>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <el-card class="hot-concerts" v-loading="loading">
        <template #header>
          <div class="section-header">
            <h2>热门演唱会</h2>
            <el-button text @click="$router.push('/concerts')">查看更多 →</el-button>
          </div>
        </template>
        <div v-if="popularConcerts.length > 0" class="concert-grid">
          <el-card
            v-for="concert in popularConcerts"
            :key="concert.id"
            class="concert-card"
            :body-style="{ padding: '0px' }"
            @click="$router.push(`/concerts/${concert.id}`)"
          >
            <img :src="concert.posterImageUrl || fallbackImg" class="image" @error="onImgError"/>
            <div class="concert-info">
              <h3 class="concert-title" :title="concert.name">{{ concert.name }}</h3>
              <div class="concert-meta">
                <p><el-icon><Calendar /></el-icon> {{ formatDate(concert.date) }}</p>
                <p v-if="concert.venueName" :title="concert.venueName"><el-icon><Location /></el-icon> {{ concert.venueName }} - {{ concert.venueAddress }}</p>
                <p v-if="concert.artistNames && concert.artistNames.length" :title="concert.artistNames.join(', ')">
                  <el-icon><User /></el-icon> {{ concert.artistNames.join(', ') }}
                </p>
              </div>
            </div>
          </el-card>
        </div>
        <el-empty v-else description="暂无热门演唱会" />
      </el-card>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Tickets, Checked, Bell, Calendar, Location, User } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import request from '@/utils/request'

const loading = ref(false)
const popularConcerts = ref([])
const fallbackImg = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMgAAADICAYAAACtWK6eAAAAAklEQVR4nO3BMQEAAADCoPdPbQ0PoAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAC4G0RrAAE2kWv/AAAAAElFTkSuQmCC'

const onImgError = (e) => {
  e.target.src = fallbackImg
  e.target.onerror = null
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

const fetchPopularConcerts = async () => {
  loading.value = true
  try {
    const response = await request.get('/concerts/popular')
    popularConcerts.value = response.data || []
  } catch (error) {
    console.error('获取热门演唱会失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchPopularConcerts()
})
</script>

<style scoped>
.home {
  max-width: 1200px;
  margin: 0 auto;
}

.hero-section {
  text-align: center;
  padding: 60px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  margin-bottom: 48px;
}

.hero-section h1 {
  font-size: 42px;
  margin-bottom: 16px;
}

.subtitle {
  font-size: 20px;
  margin-bottom: 32px;
  opacity: 0.9;
}

.features {
  margin-bottom: 48px;
}

.feature-card {
  text-align: center;
  padding: 32px 16px;
  transition: transform 0.3s;
}

.feature-card:hover {
  transform: translateY(-8px);
}

.feature-icon {
  color: #409eff;
  margin-bottom: 16px;
}

.feature-card h3 {
  font-size: 20px;
  margin-bottom: 12px;
}

.feature-card p {
  color: #606266;
  line-height: 1.6;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.section-header h2 {
  font-size: 24px;
}

.concert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 20px;
}

.concert-card {
  cursor: pointer;
  transition: all 0.3s;
}

.concert-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.image {
  width: 100%;
  height: 300px;
  object-fit: cover;
  display: block;
}

.concert-info {
  padding: 14px;
}

.concert-title {
  margin: 0 0 8px;
  font-size: 16px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.concert-meta {
  color: #909399;
  font-size: 13px;
}

.concert-meta p {
  margin: 4px 0;
  display: flex;
  align-items: center;
  gap: 4px;
}
</style>
