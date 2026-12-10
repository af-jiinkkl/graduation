<template>
  <div class="verifier-layout">
    <!-- 顶部导航栏 -->
    <div class="nav-header">
      <div class="title">核销系统</div>
      <div class="user-action">
        <el-dropdown @command="handleCommand" trigger="click">
          <span class="el-dropdown-link">
            核销员 <el-icon class="el-icon--right"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <div class="page-title">请选择要核销的演唱会</div>
      
      <!-- 搜索与筛选区 -->
      <div class="filter-section">
        <el-input
          v-model="searchQuery"
          placeholder="搜索演唱会名称"
          class="search-input"
          clearable
          :prefix-icon="Search"
        />
        <el-radio-group v-model="statusFilter" size="small" class="status-filter">
          <el-radio-button :label="null">全部</el-radio-button>
          <el-radio-button :label="2">可核销</el-radio-button>
          <el-radio-button :label="'other'">不可核销</el-radio-button>
        </el-radio-group>
      </div>
      
      <div class="concert-list" v-loading="loading">
        <el-empty v-if="filteredConcerts.length === 0" description="暂无符合条件的演唱会" />
        
        <div 
          v-for="concert in filteredConcerts" 
          :key="concert.id" 
          class="concert-card"
          @click="confirmSelection(concert)"
        >
          <div class="concert-poster">
            <img :src="concert.posterImageUrl || 'https://via.placeholder.com/100x140?text=暂无海报'" alt="poster">
          </div>
          <div class="concert-info">
            <h3 class="name">{{ concert.name }}</h3>
            <div class="info-row">
              <el-icon><Location /></el-icon>
              <span>{{ concert.venueName || '未知场馆' }}</span>
            </div>
            <div class="info-row">
              <el-icon><Timer /></el-icon>
              <span>{{ formatDate(concert.date) }}</span>
            </div>
            <div class="status-tag">
              <el-tag size="small" type="success" v-if="concert.status === 2">可核销</el-tag>
              <el-tag size="small" type="danger" v-else>不可核销</el-tag>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowDown, Location, Timer, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import dayjs from 'dayjs'

const router = useRouter()
const concerts = ref([])
const loading = ref(false)

// 搜索与筛选状态
const searchQuery = ref('')
const statusFilter = ref(null)

// 根据条件过滤后的演唱会列表
const filteredConcerts = computed(() => {
  return concerts.value.filter(concert => {
    // 1. 搜索词匹配（忽略大小写）
    const matchQuery = concert.name.toLowerCase().includes(searchQuery.value.toLowerCase())
    
    // 2. 状态匹配
    let matchStatus = true
    if (statusFilter.value === 2) {
      matchStatus = concert.status === 2
    } else if (statusFilter.value === 'other') {
      matchStatus = concert.status !== 2
    }
    
    return matchQuery && matchStatus
  })
})

onMounted(() => {
  fetchConcerts()
})

const fetchConcerts = async () => {
  loading.value = true
  try {
    // 简化处理：查询状态为售票中(1)或已售罄(2)的演唱会
    const res = await request.get('/concerts', {
      params: { page: 1, size: 50 }
    })
    
    // 在前端过滤，实际项目中最好在后端增加查询条件
    if (res.data && res.data.records) {
      concerts.value = res.data.records.filter(c => c.status === 1 || c.status === 2 || c.status === 3)
    }
  } catch (error) {
    ElMessage.error('获取演唱会列表失败')
  } finally {
    loading.value = false
  }
}

const confirmSelection = (concert) => {
  if (concert.status !== 2) {
    ElMessage.warning('该演唱会当前状态不可核销，仅“已告罄/停止售票”状态可核销')
    return
  }

  ElMessageBox.confirm(
    `即将进入【${concert.name}】的核销工作台，确认选择此演唱会吗？`,
    '确认选择',
    {
      confirmButtonText: '进入核销',
      cancelButtonText: '取消',
      type: 'warning',
      center: true
    }
  ).then(() => {
    // 跳转到对应的扫码页面
    router.push(`/verifier/scan/${concert.id}`)
  }).catch(() => {
    // 用户取消操作
  })
}

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.clear()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

const formatDate = (date) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : ''
}
</script>

<style scoped>
.verifier-layout {
  min-height: 100vh;
  background-color: var(--haze);
  display: flex;
  flex-direction: column;
}

.nav-header {
  height: 50px;
  background-color: var(--spotlight);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 15px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-header .title {
  font-size: 18px;
  font-weight: bold;
}

.el-dropdown-link {
  color: white;
  display: flex;
  align-items: center;
  cursor: pointer;
}

.main-content {
  flex: 1;
  padding: 15px;
  max-width: 600px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}

.page-title {
  font-size: 16px;
  color: var(--text-strong);
  margin-bottom: 15px;
  font-weight: 500;
  padding-left: 5px;
  border-left: 4px solid var(--spotlight);
}

.filter-section {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 15px;
  background: white;
  padding: 12px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.search-input {
  width: 100%;
}

.status-filter {
  display: flex;
  justify-content: flex-start;
}

.concert-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.concert-card {
  background: white;
  border-radius: 8px;
  padding: 12px;
  display: flex;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.concert-card:active {
  transform: scale(0.98);
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

.concert-poster {
  width: 80px;
  height: 110px;
  border-radius: 4px;
  overflow: hidden;
  flex-shrink: 0;
}

.concert-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.concert-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  overflow: hidden;
}

.concert-info .name {
  margin: 0 0 8px 0;
  font-size: 15px;
  color: var(--text-strong);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
  overflow: hidden;
}

.info-row {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-muted);
  margin-bottom: 4px;
}

.status-tag {
  margin-top: 4px;
}
</style>
