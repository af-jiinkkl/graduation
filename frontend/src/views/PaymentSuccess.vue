<template>
  <MainLayout>
    <div class="payment-success">
      <div class="success-card">
        <span class="success-mark">
          <el-icon><Select /></el-icon>
        </span>
        <h1>支付成功</h1>
        <p>您的订单已支付完成，电子票将自动生成，可在订单中心查看。</p>
        <div class="success-actions">
          <el-button type="primary" size="large" @click="$router.push('/orders')">查看订单</el-button>
          <el-button size="large" @click="$router.push('/')">返回首页</el-button>
        </div>
      </div>
    </div>
  </MainLayout>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Select } from '@element-plus/icons-vue'
import MainLayout from '../components/MainLayout.vue'
import request from '../utils/request'

const router = useRouter()
const route = useRoute()

onMounted(async () => {
  // 从路由参数中获取支付宝回传的参数
  const { out_trade_no } = route.query
  if (out_trade_no) {
    try {
      // 主动触发后端同步订单状态
      await request.get(`/payments/syncReturn?out_trade_no=${out_trade_no}`)
    } catch (error) {
      console.error('同步订单状态失败', error)
    }
  }
})
</script>

<style scoped>
.payment-success {
  max-width: 640px;
  margin: 32px auto;
  padding: 0 4px;
}

.success-card {
  background: #fff;
  border-radius: 20px;
  border: 1px solid var(--line);
  box-shadow: var(--shadow-card);
  padding: 56px 40px;
  text-align: center;
}

.success-mark {
  width: 68px;
  height: 68px;
  margin: 0 auto 24px;
  display: grid;
  place-items: center;
  border-radius: 50%;
  color: #fff;
  font-size: 32px;
  background: linear-gradient(135deg, var(--spotlight), #ff9a6a);
  box-shadow: 0 10px 26px rgba(255, 107, 87, 0.32);
}

.success-card h1 {
  font-size: 28px;
  color: var(--text-strong);
  margin-bottom: 12px;
}

.success-card p {
  color: var(--text-muted);
  line-height: 1.7;
  margin-bottom: 32px;
}

.success-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  flex-wrap: wrap;
}

@media (max-width: 640px) {
  .success-card {
    padding: 40px 22px;
  }
}
</style>
