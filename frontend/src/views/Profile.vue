<template>
  <MainLayout>
    <div class="profile">
      <div class="page-header">
        <el-button @click="$router.back()">返回</el-button>
      </div>
      <el-row :gutter="24">
        <el-col :span="8">
          <el-card class="user-card">
            <div class="user-avatar">
              <el-avatar :size="100" :src="userInfo.avatar || ''">
                <el-icon v-if="!userInfo.avatar"><User /></el-icon>
              </el-avatar>
            </div>
            <el-upload
              action=""
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleAvatarSelect"
              accept="image/png,image/jpeg"
            >
              <el-button type="primary" plain>上传头像</el-button>
            </el-upload>
            <h2>{{ userInfo.account }}</h2>
            <p class="user-role">{{ getRoleText(userInfo.role) }}</p>
          </el-card>
        </el-col>

        <el-col :span="16">
          <el-card>
            <template #header>
              <span>个人信息</span>
            </template>
            <el-form :model="userInfo" label-width="100px">
              <el-form-item label="账号">
                <el-input v-model="userInfo.account" disabled />
              </el-form-item>
              <el-form-item label="手机号">
                <el-input v-model="userInfo.mobile" />
              </el-form-item>
              <el-form-item label="邮箱">
                <el-input v-model="userInfo.email" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleUpdate">保存修改</el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card style="margin-top: 24px;">
            <template #header>
              <span>修改密码</span>
            </template>
            <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px">
              <el-form-item label="原密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password />
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword">修改密码</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </MainLayout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { User } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'
import { getUserInfo, updateUserInfo, uploadAvatar } from '@/api/user'

const userInfo = ref({
  account: '',
  mobile: '',
  email: '',
  role: 0,
  avatar: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const passwordFormRef = ref(null)

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

onMounted(() => {
  loadUserInfo()
})

const loadUserInfo = async () => {
  try {
    const userId = localStorage.getItem('userId')
    const response = await getUserInfo(userId)
    userInfo.value = response.data
    localStorage.setItem('avatar', response.data.avatar || '')
  } catch (error) {
    ElMessage.error('加载用户信息失败')
  }
}

const handleUpdate = async () => {
  try {
    const userId = localStorage.getItem('userId')
    await updateUserInfo(userId, {
      mobile: userInfo.value.mobile,
      email: userInfo.value.email,
      avatar: userInfo.value.avatar
    })
    ElMessage.success('信息更新成功')
    localStorage.setItem('avatar', userInfo.value.avatar || '')
  } catch (error) {
    ElMessage.error('信息更新失败')
  }
}

const handleAvatarSelect = async (file) => {
  const rawFile = file.raw
  if (!rawFile) {
    return
  }
  const isAllowedType = ['image/jpeg', 'image/png'].includes(rawFile.type)
  const isLt10M = rawFile.size / 1024 / 1024 < 10
  if (!isAllowedType) {
    ElMessage.error('仅支持 JPG/PNG 格式的图片')
    return
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return
  }
  try {
    const userId = localStorage.getItem('userId')
    const response = await uploadAvatar(userId, rawFile)
    userInfo.value.avatar = response.data.url
    localStorage.setItem('avatar', response.data.url || '')
    ElMessage.success('头像上传成功')
  } catch (error) {
    ElMessage.error('头像上传失败')
  }
}

const handleChangePassword = () => {
  passwordFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        const userId = localStorage.getItem('userId')
        await request.post(`/users/${userId}/password`, {
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        ElMessage.success('密码修改成功')
        passwordForm.value = {
          oldPassword: '',
          newPassword: '',
          confirmPassword: ''
        }
      } catch (error) {
        ElMessage.error('密码修改失败')
      }
    }
  })
}

const getRoleText = (role) => {
  const roleMap = {
    0: '普通用户',
    1: '管理员',
    2: '核销员'
  }
  return roleMap[role] || '未知'
}
</script>

<style scoped>
.profile {
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  margin-bottom: 20px;
}

.user-card {
  text-align: center;
}

.user-avatar {
  margin-bottom: 16px;
}

.user-card h2 {
  margin-bottom: 8px;
}

.user-role {
  color: var(--text-muted);
}
</style>
