<template>
  <el-container class="admin-container">
    <el-aside width="200px" class="admin-aside">
      <div class="logo">
        <h2>管理后台</h2>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="admin-menu"
        @select="handleMenuSelect"
      >
        <el-menu-item index="/admin/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/admin/venues">
          <el-icon><OfficeBuilding /></el-icon>
          <span>场馆管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/artists">
          <el-icon><User /></el-icon>
          <span>艺人管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/concerts">
          <el-icon><Tickets /></el-icon>
          <span>演唱会管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/orders">
          <el-icon><Document /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/refunds">
            <el-icon><RefreshLeft /></el-icon>
            <span>退订单</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/logs">
          <el-icon><List /></el-icon>
          <span>日志管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/tickets">
          <el-icon><Ticket /></el-icon>
          <span>电子票管理</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <span class="welcome">欢迎，{{ account }}</span>
        </div>
        <div class="header-right">
          <el-button type="primary" link @click="goToHome">返回首页</el-button>
          <el-button type="danger" link @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>
      
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  DataLine,
  OfficeBuilding,
  User,
  Tickets,
  Document,
  RefreshLeft,
  UserFilled,
  List,
  Ticket
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const account = ref(localStorage.getItem('account') || '管理员')
const activeMenu = computed(() => route.path)

const handleMenuSelect = (index) => {
  router.push(index)
}

const goToHome = () => {
  router.push('/')
}

const handleLogout = () => {
  ElMessageBox.confirm(
    '确定要退出登录吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      localStorage.clear()
      ElMessage.success('退出成功')
      router.push('/login')
    })
    .catch(() => {
      // 取消退出
    })
}

onMounted(() => {
  const role = localStorage.getItem('role')
  const token = localStorage.getItem('token')
  
  if (!token) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }
  
  if (role !== '1') {
    ElMessage.error('无权限访问管理后台')
    router.push('/')
  }
})
</script>

<style scoped>
.admin-container {
  height: 100vh;
}

.admin-aside {
  background: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #2b3a4b;
}

.logo h2 {
  color: #fff;
  margin: 0;
  font-size: 20px;
}

.admin-menu {
  border: none;
  background: #304156;
}

.admin-menu .el-menu-item {
  color: #bfcbd9;
}

.admin-menu .el-menu-item:hover {
  background: #263445;
  color: #fff;
}

.admin-menu .el-menu-item.is-active {
  background: #409eff;
  color: #fff;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left .welcome {
  font-size: 16px;
  color: #333;
}

.header-right {
  display: flex;
  gap: 10px;
}

.admin-main {
  background: #f0f2f5;
  padding: 20px;
}
</style>
