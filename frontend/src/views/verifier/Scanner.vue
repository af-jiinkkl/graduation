<template>
  <div class="scanner-layout">
    <!-- 顶部导航栏 -->
    <div class="nav-header">
      <div class="back-btn" @click="$router.push('/verifier')">
        <el-icon><arrow-left /></el-icon> 返回
      </div>
      <div class="title">扫码核销</div>
      <div class="placeholder"></div>
    </div>

    <!-- 主要内容区 -->
    <div class="main-content">
      <div class="concert-info" v-if="concertName">
        当前核销：<span class="highlight">{{ concertName }}</span>
      </div>

      <div class="scanner-container">
        <!-- 扫码区域 -->
        <div id="reader" class="reader-box" v-show="!cameraError"></div>
        <div class="camera-error" v-if="cameraError">
          <el-icon class="error-icon"><Warning /></el-icon>
          <p>无法调用摄像头</p>
          <p class="small">请检查浏览器权限，或确保在局域网内通过 HTTPS 访问。您可以在下方手动输入核销码。</p>
        </div>
        <div class="scan-tip" v-if="!cameraError">
          <p v-if="isScanning">请将摄像头对准观众的电子票二维码</p>
          <p v-else>扫描已暂停，处理中...</p>
        </div>
      </div>

      <!-- 手动输入备用方案 -->
      <div class="manual-input-section">
        <el-divider>或者</el-divider>
        <div class="manual-input">
          <el-input 
            v-model="manualCode" 
            placeholder="如扫码失败，可在此输入二维码内容" 
            clearable
            @keyup.enter="handleManualSubmit"
          >
            <template #append>
              <el-button @click="handleManualSubmit" :loading="verifying">核销</el-button>
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- 核销结果弹窗 -->
    <el-dialog
      v-model="resultVisible"
      :title="verifySuccess ? '核销成功' : '核销失败'"
      width="90%"
      :show-close="false"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
      center
      class="verify-dialog"
    >
      <div class="result-content" :class="verifySuccess ? 'success' : 'error'">
        <el-icon class="result-icon">
          <CircleCheckFilled v-if="verifySuccess" />
          <CircleCloseFilled v-else />
        </el-icon>
        <h2 class="result-title">{{ verifySuccess ? '验证通过，允许入场' : '验证失败' }}</h2>
        <p class="result-msg" v-if="!verifySuccess">{{ errorMessage }}</p>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button type="primary" size="large" @click="closeResultAndResume" class="full-width-btn">
            继续扫码
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, CircleCheckFilled, CircleCloseFilled, Warning } from '@element-plus/icons-vue'
import { Html5Qrcode } from 'html5-qrcode'
import request from '@/utils/request'

const route = useRoute()
const router = useRouter()
const concertId = route.params.concertId

const concertName = ref('')
const html5QrCode = ref(null)
const isScanning = ref(false)
const cameraError = ref(false)

// 手动输入
const manualCode = ref('')
const verifying = ref(false)

// 结果弹窗
const resultVisible = ref(false)
const verifySuccess = ref(false)
const errorMessage = ref('')

onMounted(async () => {
  await fetchConcertInfo()
  initScanner()
})

onBeforeUnmount(() => {
  stopScanner()
})

// 获取当前演唱会名称
const fetchConcertInfo = async () => {
  try {
    const res = await request.get(`/concerts/${concertId}`)
    if (res.data && res.data.concert) {
      concertName.value = res.data.concert.name
    }
  } catch (error) {
    console.error('获取演唱会信息失败', error)
  }
}

// 初始化扫码器
const initScanner = () => {
  html5QrCode.value = new Html5Qrcode("reader")
  startScanner()
}

const startScanner = () => {
  if (!html5QrCode.value) return
  
  isScanning.value = true
  cameraError.value = false
  
  // 配置扫码参数
  const config = { 
    fps: 10, 
    qrbox: { width: 250, height: 250 },
    aspectRatio: 1.0 
  }

  // 尝试使用后置摄像头
  html5QrCode.value.start(
    { facingMode: "environment" }, 
    config, 
    onScanSuccess, 
    onScanFailure
  ).catch(err => {
    console.error('启动摄像头失败:', err)
    // ElMessage.error('启动摄像头失败，请检查摄像头权限或是否在HTTPS环境下')
    isScanning.value = false
    cameraError.value = true
  })
}

const stopScanner = () => {
  if (html5QrCode.value && html5QrCode.value.isScanning) {
    html5QrCode.value.stop().then(() => {
      isScanning.value = false
    }).catch(err => {
      console.error('停止摄像头失败', err)
    })
  }
}

const pauseScanner = () => {
  if (html5QrCode.value && html5QrCode.value.isScanning) {
    html5QrCode.value.pause()
    isScanning.value = false
  }
}

const resumeScanner = () => {
  if (html5QrCode.value) {
    if (html5QrCode.value.getState() === 2) { // 2 = PAUSED
      html5QrCode.value.resume()
      isScanning.value = true
    } else if (!html5QrCode.value.isScanning) {
      startScanner()
    }
  }
}

// 扫码成功回调
const onScanSuccess = (decodedText) => {
  if (!isScanning.value) return // 防抖
  
  // 暂停扫码，防止重复读取
  pauseScanner()
  
  // 调用核销接口
  verifyTicket(decodedText)
}

// 扫码失败（未扫到内容）回调，频繁触发，不需要处理
const onScanFailure = (error) => {
  // console.warn(error)
}

// 手动输入提交
const handleManualSubmit = () => {
  if (!manualCode.value.trim()) {
    ElMessage.warning('请输入核销码')
    return
  }
  pauseScanner()
  verifyTicket(manualCode.value.trim())
}

// 调用后端核销接口
const verifyTicket = async (code) => {
  verifying.value = true
  try {
    const res = await request.post('/tickets/verify', {
      qrcodeContent: code
    })
    
    // 核销成功
    verifySuccess.value = true
    errorMessage.value = ''
    resultVisible.value = true
    manualCode.value = ''
    
  } catch (error) {
    // 核销失败
    verifySuccess.value = false
    errorMessage.value = error.message || '无效的二维码或已核销'
    resultVisible.value = true
  } finally {
    verifying.value = false
  }
}

// 关闭弹窗并恢复扫码
const closeResultAndResume = () => {
  resultVisible.value = false
  setTimeout(() => {
    resumeScanner()
  }, 300)
}
</script>

<style scoped>
.scanner-layout {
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
}

.back-btn {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 16px;
}

.nav-header .title {
  font-size: 18px;
  font-weight: bold;
}

.placeholder {
  width: 50px;
}

.main-content {
  flex: 1;
  padding: 15px;
  max-width: 600px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
}

.concert-info {
  background: white;
  padding: 12px;
  border-radius: 8px;
  margin-bottom: 20px;
  font-size: 14px;
  color: var(--text);
  text-align: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.highlight {
  color: var(--spotlight);
  font-weight: bold;
}

.scanner-container {
  background: white;
  border-radius: 8px;
  padding: 15px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.reader-box {
  width: 100%;
  border-radius: 8px;
  overflow: hidden;
}

.camera-error {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  background-color: rgba(226, 84, 63, 0.08);
  border-radius: 8px;
  color: var(--el-color-danger);
  text-align: center;
}

.camera-error .error-icon {
  font-size: 48px;
  margin-bottom: 15px;
}

.camera-error p {
  margin: 0 0 10px 0;
  font-weight: bold;
}

.camera-error .small {
  font-size: 12px;
  font-weight: normal;
  color: var(--text-muted);
  line-height: 1.5;
}

.scan-tip {
  text-align: center;
  margin-top: 15px;
  color: var(--text-muted);
  font-size: 14px;
}

.manual-input-section {
  margin-top: auto;
  padding-bottom: 20px;
}

/* 弹窗样式 */
.verify-dialog {
  border-radius: 12px;
}

.result-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0;
}

.result-icon {
  font-size: 80px;
  margin-bottom: 15px;
}

.success .result-icon {
  color: #67C23A;
}

.error .result-icon {
  color: #F56C6C;
}

.result-title {
  font-size: 20px;
  font-weight: bold;
  margin: 0 0 10px 0;
  color: var(--text-strong);
}

.success .result-title {
  color: #67C23A;
}

.result-msg {
  font-size: 16px;
  color: #F56C6C;
  text-align: center;
  margin: 0;
}

.full-width-btn {
  width: 100%;
  border-radius: 20px;
}
</style>

<style>
/* 覆盖 html5-qrcode 默认的丑陋样式 */
#reader__dashboard_section_csr span {
  display: none;
}
#reader__dashboard_section_csr button {
  background-color: var(--spotlight);
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 4px;
  margin-bottom: 10px;
}
#reader video {
  border-radius: 8px;
}
</style>