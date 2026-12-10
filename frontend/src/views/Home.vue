<template>
  <MainLayout>
    <div class="home">
      <!-- 舞台主视觉 -->
      <section class="hero">
        <div class="hero-copy">
          <h1>
            把今晚，
            <span class="hero-accent">留给现场。</span>
          </h1>
          <p class="hero-sub">
            从一场演出开始。选票、下单、扫码入场，所有环节都在这里完成。
          </p>
          <div class="hero-actions">
            <el-button type="primary" size="large" @click="$router.push('/concerts')">
              浏览全部演出
            </el-button>
            <button v-if="isLoggedIn" class="hero-link" @click="$router.push('/tickets')">
              查看我的电子票
            </button>
            <button v-else class="hero-link" @click="$router.push('/register')">
              创建账号
            </button>
          </div>
        </div>

        <a
          v-if="featured"
          class="hero-poster"
          @click="$router.push(`/concerts/${featured.id}`)"
        >
          <img :src="featured.posterImageUrl || fallbackImg" alt="" @error="onImgError" />
          <span class="poster-notch top"></span>
          <span class="poster-notch bottom"></span>
          <div class="poster-caption">
            <span class="poster-date mono">{{ formatDate(featured.date) }}</span>
            <strong>{{ featured.name }}</strong>
            <span v-if="featured.venueName" class="poster-venue">
              {{ featured.venueName }}
            </span>
          </div>
        </a>
      </section>

      <!-- 服务说明 -->
      <section class="service-strip">
        <div class="service-item">
          <el-icon class="service-icon"><Tickets /></el-icon>
          <div>
            <h3>在线选票</h3>
            <p>场次、票档与库存实时同步，下单即锁定座位。</p>
          </div>
        </div>
        <div class="service-item">
          <el-icon class="service-icon"><Checked /></el-icon>
          <div>
            <h3>电子票入场</h3>
            <p>支付后自动出票，二维码加密，扫码核销。</p>
          </div>
        </div>
        <div class="service-item">
          <el-icon class="service-icon"><Bell /></el-icon>
          <div>
            <h3>演出提醒</h3>
            <p>开场前 24 小时与 2 小时提醒，不错过入场时间。</p>
          </div>
        </div>
      </section>

      <!-- 热门演出 -->
      <section class="section-heading">
        <h2>热门演出</h2>
        <el-button text class="more-link" @click="$router.push('/concerts')">
          查看全部
        </el-button>
      </section>

      <div v-loading="loading" class="concert-grid-wrap">
        <div v-if="popularConcerts.length > 0" class="concert-grid">
          <article
            v-for="concert in popularConcerts"
            :key="concert.id"
            class="concert-card"
            @click="$router.push(`/concerts/${concert.id}`)"
          >
            <div class="poster">
              <img
                :src="concert.posterImageUrl || fallbackImg"
                :alt="concert.name"
                @error="onImgError"
              />
              <el-tag
                v-if="concert.status !== undefined"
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
                <span>{{ concert.venueName }}</span>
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
        <el-empty v-else description="暂无热门演出" />
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Tickets, Checked, Bell, Calendar, Location, User } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import request from '@/utils/request'

const loading = ref(false)
const popularConcerts = ref([])
const featured = computed(() => popularConcerts.value[0] || null)
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const fallbackImg = 'data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAMgAAADICAYAAACtWK6eAAAAAklEQVR4nO3BMQEAAADCoPdPbQ0PoAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAC4G0RrAAE2kWv/AAAAAElFTkSuQmCC'

const onImgError = (e) => {
  e.target.src = fallbackImg
  e.target.onerror = null
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' })
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'warning', 3: 'info', 4: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 0: '待售票', 1: '售票中', 2: '已售罄', 3: '已结束', 4: '已取消' }
  return map[status] || ''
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

/* ---------- 主视觉 ---------- */

.hero {
  position: relative;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  align-items: center;
  gap: 48px;
  padding: 64px 56px;
  margin-bottom: 40px;
  border-radius: 26px;
  overflow: hidden;
  background:
    radial-gradient(52% 78% at 12% 6%, rgba(139, 92, 246, 0.42), transparent 62%),
    radial-gradient(46% 66% at 88% 16%, rgba(255, 107, 87, 0.32), transparent 64%),
    linear-gradient(158deg, #0b0816 0%, #17102e 58%, #0d0919 100%);
  box-shadow: 0 26px 60px rgba(11, 8, 22, 0.28);
}

/* 舞台光束 */
.hero::before,
.hero::after {
  content: "";
  position: absolute;
  top: -40%;
  width: 42%;
  height: 180%;
  pointer-events: none;
  opacity: 0.5;
}

.hero::before {
  left: 18%;
  background: linear-gradient(180deg, rgba(139, 92, 246, 0.35), transparent 72%);
  transform: rotate(16deg);
  filter: blur(26px);
}

.hero::after {
  right: 6%;
  background: linear-gradient(180deg, rgba(255, 107, 87, 0.28), transparent 70%);
  transform: rotate(-14deg);
  filter: blur(30px);
}

.hero-copy {
  position: relative;
  z-index: 1;
  max-width: 520px;
}

.hero h1 {
  margin: 0 0 20px;
  color: #fff;
  font-size: 58px;
  line-height: 1.14;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.hero-accent {
  display: block;
  color: var(--spotlight);
  text-shadow: 0 0 36px rgba(255, 107, 87, 0.42);
}

.hero-sub {
  max-width: 430px;
  margin-bottom: 30px;
  color: rgba(245, 242, 255, 0.7);
  font-size: 17px;
  line-height: 1.75;
}

.hero-actions {
  display: flex;
  align-items: center;
  gap: 22px;
  flex-wrap: wrap;
}

.hero-link {
  border: none;
  background: none;
  padding: 4px 0;
  color: rgba(245, 242, 255, 0.78);
  font-family: inherit;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  border-bottom: 1px solid rgba(245, 242, 255, 0.28);
  transition: color 0.2s ease, border-color 0.2s ease;
}

.hero-link:hover {
  color: #fff;
  border-color: var(--spotlight);
}

/* 海报票根 */
.hero-poster {
  position: relative;
  z-index: 1;
  display: block;
  justify-self: center;
  width: min(330px, 100%);
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transform: rotate(2.5deg);
  box-shadow: 0 26px 55px rgba(0, 0, 0, 0.45);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  background: #1b1333;
}

.hero-poster:hover {
  transform: rotate(0deg) translateY(-4px);
  box-shadow: 0 32px 66px rgba(0, 0, 0, 0.5);
}

.hero-poster img {
  display: block;
  width: 100%;
  aspect-ratio: 3 / 4;
  object-fit: cover;
}

.hero-poster::after {
  content: "";
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, transparent 46%, rgba(11, 8, 22, 0.9) 100%);
  pointer-events: none;
}

.poster-notch {
  position: absolute;
  left: -9px;
  width: 18px;
  height: 18px;
  border-radius: 50%;
  background: #17102e;
  z-index: 2;
}

.poster-notch.top {
  top: 68%;
}

.poster-notch.bottom {
  bottom: 10%;
}

.poster-caption {
  position: absolute;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 2;
  display: flex;
  flex-direction: column;
  gap: 5px;
  padding: 22px 20px 20px;
  color: #fff;
}

.poster-date {
  color: var(--gold);
  font-size: 12px;
  letter-spacing: 0.14em;
}

.poster-caption strong {
  font-size: 20px;
  font-weight: 800;
  line-height: 1.3;
}

.poster-venue {
  color: rgba(255, 255, 255, 0.62);
  font-size: 13px;
}

/* ---------- 服务说明 ---------- */

.service-strip {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 0;
  margin-bottom: 52px;
  padding: 26px 8px;
  background: var(--paper);
  border-radius: 20px;
  box-shadow: var(--shadow-card);
}

.service-item {
  display: flex;
  gap: 14px;
  padding: 6px 28px;
}

.service-item + .service-item {
  border-left: 1px solid var(--line-soft);
}

.service-icon {
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  display: grid;
  place-items: center;
  border-radius: 13px;
  font-size: 21px;
  color: var(--spotlight);
  background: rgba(255, 107, 87, 0.1);
}

.service-item h3 {
  margin: 2px 0 6px;
  color: var(--text-strong);
  font-size: 16px;
  font-weight: 700;
}

.service-item p {
  margin: 0;
  color: var(--text-muted);
  font-size: 13px;
  line-height: 1.65;
}

/* ---------- 热门演出 ---------- */

.section-heading {
  margin-top: 8px;
}

.more-link {
  color: var(--spotlight);
  font-weight: 600;
}

.concert-grid-wrap {
  min-height: 120px;
}

.concert-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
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

/* ---------- 响应式 ---------- */

@media (max-width: 820px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 46px 32px;
    gap: 34px;
  }

  .hero h1 {
    font-size: 44px;
  }

  .hero-poster {
    justify-self: center;
    width: min(280px, 78%);
  }
}

@media (max-width: 760px) {
  .service-strip {
    grid-template-columns: 1fr;
    padding: 10px 0;
  }

  .service-item {
    padding: 20px 24px;
  }

  .service-item + .service-item {
    border-left: none;
    border-top: 1px solid var(--line-soft);
  }
}

@media (max-width: 640px) {
  .hero {
    padding: 38px 24px;
    border-radius: 20px;
  }

  .hero h1 {
    font-size: 36px;
  }

  .hero-sub {
    font-size: 15px;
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
