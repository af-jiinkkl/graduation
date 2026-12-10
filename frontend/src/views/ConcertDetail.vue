<template>
  <MainLayout>
    <div class="concert-detail" v-loading="loading">
      <el-card class="detail-card" v-if="concertDetail.concert">
        <div class="concert-header">
          <img :src="concertDetail.concert.posterImageUrl || fallbackImg" class="poster" @error="onImgError" />
          <div class="header-info">
            <h1>{{ concertDetail.concert.name }}</h1>
            <div class="info-item" v-if="concertDetail.venue">
              <el-icon><Location /></el-icon>
              <span>场馆：{{ concertDetail.venue.name }}</span>
            </div>
            <div class="info-item" v-if="concertDetail.venue && (concertDetail.venue.city || concertDetail.venue.position)">
              <el-icon><Location /></el-icon>
              <span>地址：{{ [concertDetail.venue.city, concertDetail.venue.position].filter(Boolean).join(' ') }}</span>
            </div>
            <div class="info-item">
              <el-icon><Calendar /></el-icon>
              <span>演出开始：{{ formatDate(concertDetail.concert.date) }}</span>
            </div>
            <div class="info-item" v-if="concertDetail.concert.saleStartTime || concertDetail.concert.saleEndTime">
              <el-icon><Calendar /></el-icon>
              <span>
                售票时间：
                <template v-if="concertDetail.concert.saleStartTime">{{ formatDate(concertDetail.concert.saleStartTime) }}</template>
                <template v-else>待定</template>
                至
                <template v-if="concertDetail.concert.saleEndTime">{{ formatDate(concertDetail.concert.saleEndTime) }}</template>
                <template v-else>待定</template>
              </span>
            </div>
            <div class="info-item" v-if="concertDetail.artists && concertDetail.artists.length > 0">
              <el-icon><User /></el-icon>
              <span>{{ concertDetail.artists.map(a => a.name).join(', ') }}</span>
            </div>
            
            <div class="info-item">
              <el-tag :type="getStatusType(concertDetail.concert.status)">
                {{ getStatusText(concertDetail.concert.status) }}
              </el-tag>
            </div>

            <!-- 天气信息展示 -->
            <div class="info-item weather-info" v-if="weather">
              <el-tooltip content="演出当天的实时天气" placement="top">
                <div class="weather-content">
                  <el-icon><PartlyCloudy /></el-icon>
                  <span class="weather-text">{{ weather.text }}</span>
                  <span class="weather-temp">{{ weather.temp }}℃</span>
                  <span class="weather-wind">{{ weather.windDir }} {{ weather.windScale }}级</span>
                </div>
              </el-tooltip>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="concert-description">
          <h3>演出介绍</h3>
          <p>{{ concertDetail.concert.description || '暂无介绍' }}</p>
        </div>

        <el-divider v-if="concertDetail.artists && concertDetail.artists.length > 0" />

        <div class="artist-section" v-if="concertDetail.artists && concertDetail.artists.length > 0">
          <h3>参演艺人</h3>
          <div class="artist-grid">
            <div class="artist-card" v-for="artist in concertDetail.artists" :key="artist.id">
              <img
                class="artist-avatar"
                :src="artist.profileImageUrl || fallbackImg"
                :alt="artist.name"
                @error="onImgError"
              />
              <div class="artist-name">{{ artist.name }}</div>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="venue-layout" v-if="concertDetail.venue && concertDetail.venue.layoutImageUrl">
          <h3>场馆布局图</h3>
          <img :src="concertDetail.venue.layoutImageUrl" alt="场馆布局图" class="layout-img" @error="onImgError" />
        </div>
        <div class="venue-layout" v-else>
          <h3>场馆布局图</h3>
          <img :src="fallbackImg" alt="场馆布局图" class="layout-img" />
        </div>

        <el-divider />

        <div class="ticket-section" v-if="concertDetail.fares && concertDetail.fares.length > 0">
          <h3>票档选择</h3>
          <div class="fare-list">
            <el-card
              v-for="fare in concertDetail.fares"
              :key="fare.id"
              class="fare-card"
              :class="{ selected: selectedFare?.id === fare.id, soldout: fare.availableInventory <= 0 }"
              @click="selectFare(fare)"
            >
              <div class="fare-info">
                <h4>{{ fare.name }}</h4>
                <p class="fare-price">¥{{ fare.price }}</p>
                <p class="fare-stock" v-if="fare.availableInventory > 0">
                  剩余: {{ fare.availableInventory }} 张
                </p>
                <p class="fare-stock soldout-text" v-else>
                  已售罄
                </p>
              </div>
            </el-card>
          </div>

          <div class="purchase-section" v-if="selectedFare && selectedFare.availableInventory > 0">
            <el-form :inline="true">
              <el-form-item label="购买数量">
                <el-input-number
                  v-model="quantity"
                  :min="1"
                  :max="Math.min(selectedFare.availableInventory, 10)"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" size="large" @click="handlePurchase">
                  立即购买 (¥{{ totalPrice }})
                </el-button>
                <el-button size="large" @click="$router.back()">返回</el-button>
              </el-form-item>
            </el-form>
          </div>
          <div class="purchase-section" v-else>
             <el-button size="large" @click="$router.back()">返回</el-button>
          </div>
        </div>
      </el-card>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Calendar, User, PartlyCloudy } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()

const fallbackImg = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMgAAADICAYAAACtWK6eAAAAAklEQVR4nO3BMQEAAADCoPdPbQ0PoAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAC4G0RrAAE2kWv/AAAAAElFTkSuQmCC'

const onImgError = (e) => {
  e.target.src = fallbackImg
  e.target.onerror = null
}

const concertDetail = ref({
  concert: null,
  venue: null,
  artists: [],
  fares: []
})
const weather = ref(null)
const selectedFare = ref(null)
const quantity = ref(1)
const loading = ref(false)

const totalPrice = computed(() => {
  if (!selectedFare.value) return 0
  return (selectedFare.value.price * quantity.value).toFixed(2)
})

onMounted(() => {
  loadConcertDetail()
})

const loadConcertDetail = async () => {
  const concertId = route.params.id
  loading.value = true
  try {
    const response = await request.get(`/concerts/${concertId}`)
    concertDetail.value = response.data
    
    // 如果有场馆坐标，加载天气信息
    if (concertDetail.value.venue && concertDetail.value.venue.latitude && concertDetail.value.venue.longitude) {
      loadWeather(concertDetail.value.venue.latitude, concertDetail.value.venue.longitude)
    }
  } catch (error) {
    ElMessage.error('加载演唱会详情失败')
  } finally {
    loading.value = false
  }
}

const loadWeather = async (lat, lon) => {
  try {
    const response = await request.get('/weather/now', {
      params: { location: `${lon},${lat}` }
    })
    weather.value = response.data
  } catch (error) {
    console.error('加载天气失败', error)
  }
}

const selectFare = (fare) => {
  if (fare.availableInventory > 0) {
    selectedFare.value = fare
    quantity.value = 1
  } else {
    ElMessage.warning('该票档已售罄')
  }
}

const handlePurchase = async () => {
  const token = localStorage.getItem('token')
  if (!token) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    const response = await request.post('/orders', {
      fareId: selectedFare.value.id,
      quantity: quantity.value
    })
    
    // 根据 request.js 拦截器，response.data 已经被解包
    // 如果 response.data 存在，说明请求成功
    // 获取订单 ID：可能是 id 属性，或者是整个对象
    let orderId = null
    if (response && response.data && response.data.id) {
        orderId = response.data.id
    } else if (response && response.id) {
        orderId = response.id
    } else if (response && response.data) {
        // 尝试直接从 data 中获取，或者 data 本身就是 id
        orderId = response.data.id || response.data
    }
    
    console.log('Response:', response)
    console.log('Order created, ID:', orderId)
    
    if (orderId) {
        ElMessage.success('订单创建成功，正在跳转支付...')
        // 使用 nextTick 确保 UI 更新后再跳转，或者加一个小延时
        setTimeout(() => {
            router.push(`/orders/${orderId}`).catch(err => {
                console.error('Router push error:', err)
                ElMessage.error('跳转失败: ' + err.message)
            })
        }, 500)
    } else {
        console.error('Cannot find order ID in response', response)
        ElMessage.error('订单创建成功但无法获取订单号')
    }
  } catch (error) {
    console.error('Create order error:', error)
    ElMessage.error('创建订单失败')
  }
}

// 新增 handlePay 方法用于直接支付（如果需要）
const handlePay = async (orderId) => {
  try {
    const response = await request.post('/payments', {
      orderId: orderId
    })
    // 支付宝返回的是HTML表单，需要渲染并提交
    const div = document.createElement('div')
    div.innerHTML = response.data
    document.body.appendChild(div)
    document.forms[0].submit()
  } catch (error) {
    ElMessage.error('创建支付失败')
  }
}

const getStatusType = (status) => {
  const typeMap = {
    0: 'info',     // 待售票
    1: 'success',  // 售票中
    2: 'danger',   // 票已售罄
    3: 'info',     // 演出结束
    4: 'warning'   // 已取消
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status) => {
  const textMap = {
    0: '待售票',
    1: '售票中',
    2: '票已售罄',
    3: '演出结束',
    4: '已取消'
  }
  return textMap[status] !== undefined ? textMap[status] : '未知状态'
}

// const getWeatherIcon = (text) => {
//   if (!text) return Sunny
//   if (text.includes('晴')) return Sunny
//   if (text.includes('云') || text.includes('阴')) return Cloudy
//   if (text.includes('雨')) return Pouring
//   if (text.includes('雷')) return Lightning
//   return PartlyCloudy
// }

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
</script>

<style scoped>
.concert-detail {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
}

.concert-header {
  display: flex;
  gap: 32px;
}

.poster {
  width: 300px;
  height: 400px;
  object-fit: cover;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.header-info {
  flex: 1;
}

.header-info h1 {
  font-size: 32px;
  margin-bottom: 24px;
  color: #303133;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  color: #606266;
  margin-bottom: 16px;
}

.weather-info {
  margin-top: 10px;
  display: inline-block;
}

.weather-content {
  display: flex;
  align-items: center;
  gap: 12px;
  background-color: #f0f9eb;
  color: #67c23a;
  padding: 8px 16px;
  border-radius: 20px;
  font-weight: 500;
  box-shadow: 0 2px 4px rgba(103, 194, 58, 0.1);
  cursor: default;
}

.weather-content .el-icon {
  font-size: 18px;
}

.concert-description h3,
.ticket-section h3 {
  font-size: 20px;
  margin-bottom: 16px;
  color: #303133;
}

.concert-description p {
  line-height: 1.8;
  color: #606266;
}

.fare-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  margin-bottom: 24px;
}

.fare-card {
  cursor: pointer;
  transition: all 0.3s;
}

.fare-card:hover:not(.soldout) {
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.fare-card.selected {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.fare-card.soldout {
  opacity: 0.6;
  cursor: not-allowed;
}

.fare-info h4 {
  font-size: 18px;
  margin-bottom: 8px;
  color: #303133;
}

.fare-price {
  font-size: 24px;
  font-weight: bold;
  color: #f56c6c;
  margin-bottom: 8px;
}

.fare-stock {
  color: #909399;
  font-size: 14px;
}

.soldout-text {
  color: #f56c6c;
  font-weight: bold;
}

.purchase-section {
  background: #f5f7fa;
  padding: 24px;
  border-radius: 8px;
}

.venue-layout h3 {
  font-size: 20px;
  margin-bottom: 16px;
  color: #303133;
}

.weather-card {
  background: linear-gradient(135deg, #e0f2fe 0%, #bae6fd 100%);
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  border: 1px solid #7dd3fc;
}

.weather-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}

.weather-temp {
  font-size: 28px;
  font-weight: bold;
  color: #0c4a6e;
}

.weather-text {
  font-size: 18px;
  color: #0369a1;
  font-weight: 500;
}

.weather-icon {
  color: #fbbf24;
}

.weather-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.weather-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
}

.weather-item .label {
  color: #64748b;
}

.weather-item .value {
  color: #334155;
  font-weight: 500;
}

.weather-tips {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid rgba(255, 255, 255, 0.5);
}

.update-time {
  font-size: 12px;
  color: #64748b;
}


.layout-img {
  width: 100%;
  max-height: 600px;
  object-fit: contain;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.artist-section h3 {
  font-size: 20px;
  margin-bottom: 16px;
  color: #303133;
}

.artist-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 16px;
}

.artist-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.artist-avatar {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 50%;
  border: 1px solid #ebeef5;
}

.artist-name {
  font-size: 14px;
  color: #303133;
}
</style>
