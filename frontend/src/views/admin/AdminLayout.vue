<template>
  <el-container class="admin-container">
    <el-aside width="220px" class="admin-aside">
      <div class="logo">
        <span class="logo-mark"><el-icon><Tickets /></el-icon></span>
        <div class="logo-text">
          <strong>现场票务</strong>
          <small>管理后台</small>
        </div>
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
          <span>退款管理</span>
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
  ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
    .then(() => {
      localStorage.clear()
      ElMessage.success('退出成功')
      router.push('/login')
    })
    .catch(() => {})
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

/* ---------- 侧边栏 ---------- */

.admin-aside {
  position: relative;
  background:
    radial-gradient(80% 40% at 0% 0%, rgba(139, 92, 246, 0.26), transparent 62%),
    linear-gradient(180deg, #0b0816 0%, #17102e 100%);
  overflow: hidden;
}

.admin-aside::after {
  content: "";
  position: absolute;
  top: 0;
  right: 0;
  width: 1px;
  height: 100%;
  background: linear-gradient(
    180deg,
    rgba(255, 107, 87, 0.5),
    rgba(139, 92, 246, 0.35),
    transparent
  );
}

.logo {
  height: 72px;
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 0 22px;
}

.logo-mark {
  width: 34px;
  height: 34px;
  display: grid;
  place-items: center;
  border-radius: 10px;
  color: #fff;
  font-size: 18px;
  background: linear-gradient(135deg, var(--spotlight), #ff9a6a);
  box-shadow: 0 6px 16px rgba(255, 107, 87, 0.34);
}

.logo-text {
  display: flex;
  flex-direction: column;
  line-height: 1.25;
}

.logo-text strong {
  color: #fff;
  font-size: 16px;
  font-weight: 800;
}

.logo-text small {
  color: rgba(245, 242, 255, 0.45);
  font-size: 12px;
}

.admin-menu {
  border: none;
  background: transparent;
  padding: 8px 12px;
}

.admin-menu :deep(.el-menu-item) {
  height: 44px;
  margin-bottom: 4px;
  border-radius: 10px;
  color: rgba(245, 242, 255, 0.66);
  font-weight: 500;
}

.admin-menu :deep(.el-menu-item:hover) {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

.admin-menu :deep(.el-menu-item.is-active) {
  color: #fff;
  background: linear-gradient(135deg, rgba(255, 107, 87, 0.92), rgba(255, 138, 108, 0.82));
  box-shadow: 0 8px 20px rgba(255, 107, 87, 0.28);
}

/* ---------- 顶栏与内容 ---------- */

.admin-header {
  height: 64px;
  padding: 0 28px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid var(--line-soft);
}

.header-left .welcome {
  color: var(--text-strong);
  font-size: 15px;
  font-weight: 600;
}

.header-right {
  display: flex;
  gap: 10px;
}

.admin-main {
  background: transparent;
  padding: 26px 28px 40px;
}

@media (max-width: 900px) {
  .admin-aside {
    width: 76px !important;
  }

  .logo {
    justify-content: center;
    padding: 0;
  }

  .logo-text {
    display: none;
  }

  .admin-menu :deep(.el-menu-item) {
    justify-content: center;
    padding: 0 !important;
  }

  .admin-menu :deep(.el-menu-item span) {
    display: none;
  }

  .admin-main {
    padding: 18px 14px 32px;
  }
}
</style>
