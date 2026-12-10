<template>
  <div class="dashboard">
    <header class="page-head">
      <div>
        <h2>数据概览</h2>
        <p>平台运营数据与待处理事项一览。</p>
      </div>
    </header>

    <section class="stat-grid" v-loading="loading">
      <article class="stat-card">
        <span class="stat-icon tint-violet"><el-icon><OfficeBuilding /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">场馆总数</span>
          <strong class="stat-value">{{ stats.venues }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-coral"><el-icon><User /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">艺人总数</span>
          <strong class="stat-value">{{ stats.artists }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-gold"><el-icon><Tickets /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">演唱会总数</span>
          <strong class="stat-value">{{ stats.concerts }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-green"><el-icon><Document /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">订单总数</span>
          <strong class="stat-value">{{ stats.orders }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-violet"><el-icon><UserFilled /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">用户总数</span>
          <strong class="stat-value">{{ stats.users }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-coral"><el-icon><RefreshLeft /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">待处理退款</span>
          <strong class="stat-value">{{ stats.refunds }}</strong>
        </div>
      </article>

      <article class="stat-card highlight">
        <span class="stat-icon tint-gold"><el-icon><Money /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">总收入</span>
          <strong class="stat-value revenue">¥{{ stats.revenue }}</strong>
        </div>
      </article>

      <article class="stat-card">
        <span class="stat-icon tint-green"><el-icon><Calendar /></el-icon></span>
        <div class="stat-info">
          <span class="stat-label">今日订单</span>
          <strong class="stat-value">{{ stats.todayOrders }}</strong>
        </div>
      </article>
    </section>

    <section class="quick-actions">
      <div class="section-head">
        <h3>快捷操作</h3>
        <span>常用入口</span>
      </div>
      <div class="action-grid">
        <el-button type="primary" @click="$router.push('/admin/concerts')">
          <el-icon><Plus /></el-icon>
          新增演唱会
        </el-button>
        <el-button @click="$router.push('/admin/venues')">
          <el-icon><Plus /></el-icon>
          新增场馆
        </el-button>
        <el-button @click="$router.push('/admin/refunds')">
          <el-icon><View /></el-icon>
          查看退款
        </el-button>
        <el-button @click="$router.push('/admin/logs')">
          <el-icon><View /></el-icon>
          查看日志
        </el-button>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import {
  OfficeBuilding,
  User,
  Tickets,
  Document,
  UserFilled,
  RefreshLeft,
  Money,
  Calendar,
  Plus,
  View
} from '@element-plus/icons-vue'
import request from '../../utils/request'

const stats = ref({
  venues: 0,
  artists: 0,
  concerts: 0,
  orders: 0,
  users: 0,
  refunds: 0,
  revenue: 0,
  todayOrders: 0
})

const loading = ref(false)

onMounted(() => {
  loadDashboardStats()
})

const loadDashboardStats = async () => {
  loading.value = true
  try {
    const response = await request.get('/statistics/overview')
    const data = response.data

    stats.value = {
      venues: data.venues || 0,
      artists: data.artists || 0,
      concerts: data.concerts || 0,
      orders: data.orders || 0,
      users: data.users || 0,
      refunds: data.refunds || 0,
      revenue: data.revenue || 0,
      todayOrders: data.todayOrders || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page-head {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 22px;
}

.page-head h2 {
  margin: 0 0 6px;
  color: var(--text-strong);
  font-size: 28px;
  font-weight: 800;
  letter-spacing: -0.01em;
}

.page-head p {
  margin: 0;
  color: var(--text-muted);
  font-size: 14px;
}

/* ---------- 指标卡 ---------- */

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 26px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 22px 20px;
  background: var(--paper);
  border-radius: 16px;
  box-shadow: var(--shadow-card);
  transition: transform 0.24s ease, box-shadow 0.24s ease;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-card-hover);
}

.stat-card.highlight {
  background:
    radial-gradient(120% 160% at 100% 0%, rgba(245, 196, 81, 0.16), transparent 58%),
    var(--paper);
}

.stat-icon {
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  display: grid;
  place-items: center;
  border-radius: 13px;
  font-size: 21px;
}

.tint-violet {
  color: #7c5cff;
  background: rgba(124, 92, 255, 0.12);
}

.tint-coral {
  color: var(--spotlight);
  background: rgba(255, 107, 87, 0.12);
}

.tint-gold {
  color: #c99420;
  background: rgba(245, 196, 81, 0.18);
}

.tint-green {
  color: #2f9e75;
  background: rgba(52, 185, 138, 0.13);
}

.stat-info {
  display: flex;
  flex-direction: column-reverse;
  gap: 4px;
  min-width: 0;
}

.stat-label {
  color: var(--text-muted);
  font-size: 13px;
}

.stat-value {
  color: var(--text-strong);
  font-size: 28px;
  font-weight: 800;
  line-height: 1.15;
  font-variant-numeric: tabular-nums;
}

.stat-value.revenue {
  font-size: 24px;
}

/* ---------- 快捷操作 ---------- */

.quick-actions {
  padding: 24px;
  background: var(--paper);
  border-radius: 18px;
  box-shadow: var(--shadow-card);
}

.section-head {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 18px;
}

.section-head h3 {
  margin: 0;
  color: var(--text-strong);
  font-size: 18px;
  font-weight: 700;
}

.section-head span {
  color: var(--text-muted);
  font-size: 13px;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.action-grid .el-button {
  width: 100%;
  margin: 0;
  height: 42px;
}

@media (max-width: 1100px) {
  .stat-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .action-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 560px) {
  .stat-grid {
    grid-template-columns: 1fr;
  }

  .action-grid {
    grid-template-columns: 1fr;
  }
}
</style>
