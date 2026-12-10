<template>
  <div class="site-shell">
    <header class="site-header">
      <div class="header-inner">
        <a class="brand" @click="go('/')">
          <span class="brand-mark"><el-icon><Tickets /></el-icon></span>
          <span class="brand-name">现场票务</span>
        </a>

        <nav class="site-nav">
          <a
            v-for="item in navItems"
            :key="item.path"
            class="nav-link"
            :class="{ active: isActive(item.path) }"
            @click="go(item.path)"
          >{{ item.label }}</a>
        </nav>

        <div class="user-actions">
          <template v-if="isLoggedIn">
            <el-dropdown @command="handleUserCommand">
              <span class="user-info">
                <el-avatar :size="30" :src="avatar || ''" class="user-avatar">
                  <el-icon v-if="!avatar"><User /></el-icon>
                </el-avatar>
                <span class="user-name">{{ username }}</span>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item v-if="role === '1'" command="admin">进入后台</el-dropdown-item>
                  <el-dropdown-item v-if="role === '3'" command="verifier">核销工作台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button class="ghost-button" @click="$router.push('/register')">注册</el-button>
            <el-button type="primary" @click="$router.push('/login')">登录</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="site-main">
      <slot />
    </main>

    <footer class="site-footer">
      <div class="footer-inner">
        <div class="footer-brand">
          <span class="brand-mark small"><el-icon><Tickets /></el-icon></span>
          <span>现场票务</span>
        </div>
        <p>&copy; {{ year }} 演唱会票务管理系统 · 把夜晚留给现场</p>
      </div>
    </footer>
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
const year = new Date().getFullYear()

const navItems = computed(() => {
  const items = [
    { label: '首页', path: '/' },
    { label: '全部演出', path: '/concerts' }
  ]
  if (isLoggedIn.value) {
    items.push(
      { label: '我的订单', path: '/orders' },
      { label: '电子票', path: '/tickets' },
      { label: '消息', path: '/messages' }
    )
  }
  return items
})

const isActive = (path) => {
  if (path === '/') {
    return route.path === '/'
  }
  return route.path === path || route.path.startsWith(path + '/')
}

const go = (path) => {
  router.push(path)
}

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

const handleUserCommand = (command) => {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'admin') {
    router.push('/admin/dashboard')
  } else if (command === 'verifier') {
    router.push('/verifier')
  } else if (command === 'logout') {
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
}
</script>

<style scoped>
.site-shell {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ---------- 顶部导航 ---------- */

.site-header {
  position: sticky;
  top: 0;
  z-index: 1000;
  background: rgba(11, 8, 22, 0.92);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
}

.site-header::after {
  content: "";
  position: absolute;
  left: 0;
  right: 0;
  bottom: -1px;
  height: 1px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(255, 107, 87, 0.65),
    rgba(139, 92, 246, 0.65),
    transparent
  );
  pointer-events: none;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 72px;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 26px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 11px;
  cursor: pointer;
  user-select: none;
  text-decoration: none;
  flex-shrink: 0;
}

.brand-mark {
  width: 36px;
  height: 36px;
  display: grid;
  place-items: center;
  border-radius: 11px;
  color: #fff;
  background: linear-gradient(135deg, var(--spotlight), #ff9a6a);
  box-shadow: 0 6px 18px rgba(255, 107, 87, 0.35);
  font-size: 19px;
}

.brand-mark.small {
  width: 28px;
  height: 28px;
  border-radius: 9px;
  font-size: 15px;
}

.brand-name {
  color: #fff;
  font-size: 18px;
  font-weight: 800;
  letter-spacing: 0.02em;
}

.site-nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
  overflow-x: auto;
  scrollbar-width: none;
}

.site-nav::-webkit-scrollbar {
  display: none;
}

.nav-link {
  position: relative;
  padding: 9px 15px;
  border-radius: 999px;
  color: rgba(245, 242, 255, 0.68);
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: color 0.2s ease, background-color 0.2s ease;
}

.nav-link:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.06);
}

.nav-link.active {
  color: #fff;
  background: rgba(255, 107, 87, 0.16);
}

.nav-link.active::after {
  content: "";
  position: absolute;
  left: 50%;
  bottom: -9px;
  transform: translateX(-50%);
  width: 18px;
  height: 2px;
  border-radius: 2px;
  background: var(--spotlight);
  box-shadow: 0 0 10px rgba(255, 107, 87, 0.85);
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-left: auto;
  flex-shrink: 0;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 5px 10px 5px 5px;
  border-radius: 999px;
  color: rgba(255, 255, 255, 0.88);
  transition: background-color 0.2s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.08);
}

.user-avatar {
  border: 2px solid rgba(255, 107, 87, 0.55);
  background: var(--midnight-soft);
  color: rgba(255, 255, 255, 0.8);
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.ghost-button {
  color: rgba(255, 255, 255, 0.85);
  background: transparent;
  border-color: rgba(255, 255, 255, 0.28);
}

.ghost-button:hover {
  color: #fff;
  border-color: rgba(255, 255, 255, 0.6);
  background: rgba(255, 255, 255, 0.08);
}

/* ---------- 内容与页脚 ---------- */

.site-main {
  flex: 1;
  padding: 32px 24px 64px;
  background: transparent;
}

.site-footer {
  background: var(--ink);
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.footer-inner {
  max-width: 1200px;
  margin: 0 auto;
  padding: 26px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  flex-wrap: wrap;
}

.footer-brand {
  display: flex;
  align-items: center;
  gap: 9px;
  color: #fff;
  font-weight: 700;
}

.footer-inner p {
  color: rgba(245, 242, 255, 0.45);
  font-size: 13px;
}

@media (max-width: 860px) {
  .header-inner {
    height: 64px;
    gap: 14px;
    padding: 0 16px;
  }

  .nav-link {
    padding: 8px 12px;
    font-size: 14px;
  }

  .user-name {
    display: none;
  }

  .site-main {
    padding: 20px 16px 48px;
  }
}

@media (max-width: 640px) {
  .brand-name {
    display: none;
  }

  .header-inner {
    flex-wrap: wrap;
    height: auto;
    padding: 10px 16px 8px;
    row-gap: 4px;
  }

  .site-nav {
    order: 3;
    flex-basis: 100%;
    margin: 0 -4px;
  }

  .nav-link.active::after {
    bottom: -5px;
  }
}
</style>
