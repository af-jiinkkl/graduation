<template>
  <div class="main-layout">
    <el-container>
      <el-header class="header sticky-header">
        <div class="header-content">
          <div class="logo" @click="$router.push('/')">
            <el-icon><Tickets /></el-icon>
            <span>演唱会票务系统</span>
          </div>
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            class="nav-menu"
            @select="handleMenuSelect"
          >
            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/concerts">演唱会</el-menu-item>
            <el-menu-item v-if="isLoggedIn" index="/orders">我的订单</el-menu-item>
            <el-menu-item v-if="isLoggedIn" index="/tickets">电子票</el-menu-item>
            <el-menu-item v-if="isLoggedIn" index="/messages">消息</el-menu-item>
          </el-menu>
          <div class="user-actions">
            <template v-if="isLoggedIn">
              <el-dropdown @command="handleUserCommand">
                <span class="user-info">
                  <el-avatar :size="26" :src="avatar || ''">
                    <el-icon v-if="!avatar"><User /></el-icon>
                  </el-avatar>
                  <span>{{ username }}</span>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item v-if="role === '1'" command="admin">进入后台</el-dropdown-item>
                    <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button type="primary" @click="$router.push('/login')">登录</el-button>
              <el-button @click="$router.push('/register')">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>
      <el-main class="main-content">
        <slot />
      </el-main>
      <el-footer class="footer">
        <div class="footer-content">
          <p>&copy; 2024 演唱会票务管理系统. All rights reserved.</p>
        </div>
      </el-footer>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Tickets, User } from '@element-plus/icons-vue'
import { getUserInfo } from '@/api/user'

const router = useRouter()
const route = useRoute()

const username = ref('')
const avatar = ref('')
const isLoggedIn = computed(() => !!localStorage.getItem('token'))
const role = computed(() => localStorage.getItem('role'))

const activeMenu = computed(() => route.path)

onMounted(() => {
  const storedAccount = localStorage.getItem('account')
  const storedAvatar = localStorage.getItem('avatar')
  username.value = storedAccount || ''
  avatar.value = storedAvatar || ''
  loadUserProfile()
})

const loadUserProfile = async () => {
  if (!isLoggedIn.value) {
    return
  }
  try {
    const userId = localStorage.getItem('userId')
    if (!userId) {
      return
    }
    const response = await getUserInfo(userId)
    username.value = response.data?.account || username.value
    avatar.value = response.data?.avatar || ''
    localStorage.setItem('account', username.value || '')
    localStorage.setItem('avatar', avatar.value || '')
  } catch (error) {
  }
}

const handleMenuSelect = (index) => {
  router.push(index)
}

const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'logout') {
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
      })
  }
}
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #dcdfe6;
  padding: 0 20px;
}

.sticky-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 20px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
  user-select: none;
}

.logo .el-icon {
  font-size: 24px;
}

.nav-menu {
  flex: 1;
  border: none;
  margin: 0 40px;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.main-content {
  flex: 1;
  background: #f5f7fa;
  padding: 24px;
}

.footer {
  background: #fff;
  border-top: 1px solid #e4e7ed;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.footer-content {
  text-align: center;
  color: #909399;
  font-size: 14px;
}
</style>
