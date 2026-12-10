<template>
  <AuthShell title="创建账号" subtitle="注册后即可选票、下单并管理你的电子票。">
    <el-form
      ref="registerFormRef"
      :model="registerForm"
      :rules="rules"
      label-position="top"
      @submit.prevent
    >
      <el-form-item label="账号" prop="account">
        <el-input
          v-model="registerForm.account"
          placeholder="3-20 个字符"
          size="large"
          autocomplete="username"
        />
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="registerForm.password"
          type="password"
          placeholder="至少 3 位"
          size="large"
          show-password
          autocomplete="new-password"
        />
      </el-form-item>
      <el-form-item label="手机号" prop="mobile">
        <el-input
          v-model="registerForm.mobile"
          placeholder="11 位手机号"
          size="large"
          autocomplete="tel"
        />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input
          v-model="registerForm.email"
          placeholder="用于接收订单与演出提醒"
          size="large"
          autocomplete="email"
        />
      </el-form-item>
      <el-button type="primary" size="large" :loading="loading" @click="handleRegister">
        注册
      </el-button>
    </el-form>

    <div class="auth-links">
      <span>已有账号？</span>
      <router-link to="/login">立即登录</router-link>
    </div>
  </AuthShell>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthShell from '@/components/AuthShell.vue'
import { register } from '@/api/user'

const router = useRouter()
const registerFormRef = ref(null)
const loading = ref(false)

const registerForm = ref({
  account: '',
  password: '',
  mobile: '',
  email: ''
})

const validateMobile = (rule, value, callback) => {
  const mobileRegex = /^1[3-9]\d{9}$/
  if (!value) {
    callback(new Error('请输入手机号'))
  } else if (!mobileRegex.test(value)) {
    callback(new Error('请输入正确的手机号格式'))
  } else {
    callback()
  }
}

const rules = {
  account: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 3, max: 20, message: '账号长度在3到20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 3, message: '密码长度至少3位', trigger: 'blur' }
  ],
  mobile: [{ required: true, validator: validateMobile, trigger: 'blur' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  try {
    const valid = await registerFormRef.value.validate()
    if (!valid) return

    loading.value = true
    await register(registerForm.value)

    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    // 接口错误已在请求拦截器中提示，这里只处理表单校验之外的异常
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
