<template>
  <AuthShell title="登录" subtitle="使用账号进入现场票务，继续你的演出计划。">
    <el-form
      ref="loginFormRef"
      :model="loginForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="账号" prop="account">
        <el-input
          v-model="loginForm.account"
          placeholder="请输入账号"
          size="large"
          autocomplete="username"
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="loginForm.password"
          type="password"
          placeholder="请输入密码"
          size="large"
          show-password
          autocomplete="current-password"
          @keyup.enter="handleLogin"
        />
      </el-form-item>
      <el-button type="primary" size="large" :loading="loading" @click="handleLogin">
        登录
      </el-button>
    </el-form>

    <div class="auth-links">
      <span>还没有账号？</span>
      <router-link to="/register">立即注册</router-link>
    </div>
  </AuthShell>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/AuthShell.vue'
import { login } from '@/api/user'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)

const loginForm = ref({
  account: '',
  password: ''
})

const rules = {
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, message: '账号长度至少3位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, message: '密码长度至少3位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    const valid = await loginFormRef.value.validate()
    if (!valid) return

    loading.value = true

    const response = await login(loginForm.value)

    if (!response || !response.data) {
      throw new Error('登录响应数据格式错误')
    }

    const token = response.data.token
    const user = response.data.user

    if (!token || !user) {
      throw new Error('登录响应缺少必要信息')
    }

    localStorage.setItem('token', token)
    localStorage.setItem('userId', String(user.id))
    localStorage.setItem('account', user.account)
    localStorage.setItem('role', String(user.role))

    // 按角色进入对应工作台
    const targetPath = user.role === 1 ? '/admin/dashboard' : user.role === 3 ? '/verifier' : '/'

    ElMessage.success('登录成功')
    await router.push(targetPath)
  } catch (error) {
    if (error?.message && !error.message.includes('请求失败')) {
      ElMessage.error(error.message)
    }
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-links {
  margin-top: 26px;
  text-align: center;
  color: var(--text-muted);
  font-size: 14px;
}

.auth-links a {
  margin-left: 6px;
  color: var(--spotlight);
  font-weight: 700;
  text-decoration: none;
}

.auth-links a:hover {
  text-decoration: underline;
}
</style>
