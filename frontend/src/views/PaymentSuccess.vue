<template>
  <div class="payment-success">
    <el-result
      icon="success"
      title="支付成功"
      sub-title="您的订单已支付成功，请前往订单中心查看详情"
    >
      <template #extra>
        <el-button type="primary" @click="$router.push('/orders')">查看订单</el-button>
        <el-button @click="$router.push('/')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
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
  padding: 40px;
  background-color: #fff;
  border-radius: 8px;
  margin-top: 20px;
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
