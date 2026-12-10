<template>
  <div class="dashboard">
    <h2>数据概览</h2>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon venue">
            <el-icon><OfficeBuilding /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.venues }}</div>
            <div class="stat-label">场馆总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon artist">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.artists }}</div>
            <div class="stat-label">艺人总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon concert">
            <el-icon><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.concerts }}</div>
            <div class="stat-label">演唱会总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon order">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.orders }}</div>
            <div class="stat-label">订单总数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon user">
            <el-icon><UserFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.users }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon refund">
            <el-icon><RefreshLeft /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.refunds }}</div>
            <div class="stat-label">待处理退款</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon revenue">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">¥{{ stats.revenue }}</div>
            <div class="stat-label">总收入</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-icon today">
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.todayOrders }}</div>
            <div class="stat-label">今日订单</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card class="quick-actions">
      <h3>快捷操作</h3>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-button type="primary" @click="$router.push('/admin/concerts')" style="width: 100%">
            <el-icon><Plus /></el-icon>
            新增演唱会
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="success" @click="$router.push('/admin/venues')" style="width: 100%">
            <el-icon><Plus /></el-icon>
            新增场馆
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="warning" @click="$router.push('/admin/refunds')" style="width: 100%">
            <el-icon><View /></el-icon>
            查看退款
          </el-button>
        </el-col>
        <el-col :span="6">
          <el-button type="info" @click="$router.push('/admin/logs')" style="width: 100%">
            <el-icon><View /></el-icon>
            查看日志
          </el-button>
        </el-col>
      </el-row>
    </el-card>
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
.dashboard h2 {
  margin-bottom: 20px;
  color: #333;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 30px;
  color: #fff;
  margin-right: 15px;
}

.stat-icon.venue {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.stat-icon.artist {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.stat-icon.concert {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.stat-icon.order {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-icon.user {
  background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
}

.stat-icon.refund {
  background: linear-gradient(135deg, #30cfd0 0%, #330867 100%);
}

.stat-icon.revenue {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.stat-icon.today {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.quick-actions {
  margin-top: 20px;
}

.quick-actions h3 {
  margin-bottom: 15px;
  color: #333;
}
</style>
