<template>
  <div class="auth-page">
    <aside class="auth-brand">
      <div class="brand-top">
        <span class="brand-mark"><el-icon><Tickets /></el-icon></span>
        <span class="brand-name">现场票务</span>
      </div>

      <div class="brand-copy">
        <h1>
          把今晚，
          <span>留给现场。</span>
        </h1>
        <p>选票、下单、电子票扫码入场，所有环节一次完成。</p>
      </div>

      <p class="brand-foot">&copy; {{ year }} 演唱会票务管理系统</p>
    </aside>

    <main class="auth-main">
      <div class="auth-card">
        <router-link to="/" class="back-link">← 返回首页</router-link>
        <div class="mobile-brand">
          <span class="brand-mark small"><el-icon><Tickets /></el-icon></span>
          <span>现场票务</span>
        </div>
        <h2>{{ title }}</h2>
        <p v-if="subtitle" class="auth-sub">{{ subtitle }}</p>
        <slot />
      </div>
    </main>
  </div>
</template>

<script setup>
import { Tickets } from '@element-plus/icons-vue'

defineProps({
  title: { type: String, required: true },
  subtitle: { type: String, default: '' }
})

const year = new Date().getFullYear()
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(360px, 46%) 1fr;
  background: var(--haze);
}

/* ---------- 左侧品牌区 ---------- */

.auth-brand {
  position: relative;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 48px 52px;
  overflow: hidden;
  color: #fff;
  background:
    radial-gradient(52% 70% at 18% 10%, rgba(139, 92, 246, 0.46), transparent 64%),
    radial-gradient(48% 62% at 88% 24%, rgba(255, 107, 87, 0.34), transparent 66%),
    linear-gradient(160deg, #0b0816 0%, #17102e 60%, #0d0919 100%);
}

.auth-brand::before,
.auth-brand::after {
  content: "";
  position: absolute;
  top: -30%;
  height: 170%;
  width: 34%;
  pointer-events: none;
  filter: blur(30px);
}

.auth-brand::before {
  left: 22%;
  background: linear-gradient(180deg, rgba(139, 92, 246, 0.3), transparent 72%);
  transform: rotate(14deg);
}

.auth-brand::after {
  right: 4%;
  background: linear-gradient(180deg, rgba(255, 107, 87, 0.22), transparent 70%);
  transform: rotate(-12deg);
}

.brand-top {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 11px;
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
  font-size: 18px;
  font-weight: 800;
}

.brand-copy {
  position: relative;
  z-index: 1;
  max-width: 420px;
}

.brand-copy h1 {
  margin: 0 0 18px;
  font-size: 48px;
  line-height: 1.18;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.brand-copy h1 span {
  display: block;
  color: var(--spotlight);
  text-shadow: 0 0 34px rgba(255, 107, 87, 0.4);
}

.brand-copy p {
  color: rgba(245, 242, 255, 0.68);
  font-size: 16px;
  line-height: 1.8;
}

.brand-foot {
  position: relative;
  z-index: 1;
  color: rgba(245, 242, 255, 0.4);
  font-size: 12px;
}

/* ---------- 右侧表单区 ---------- */

.auth-main {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 48px 28px;
}

.auth-card {
  width: 100%;
  max-width: 420px;
}

.back-link {
  display: inline-block;
  margin-bottom: 36px;
  color: var(--text-muted);
  font-size: 13px;
  text-decoration: none;
  transition: color 0.2s ease;
}

.back-link:hover {
  color: var(--spotlight);
}

.mobile-brand {
  display: none;
  align-items: center;
  gap: 9px;
  margin-bottom: 22px;
  color: var(--text-strong);
  font-weight: 800;
}

.auth-card h2 {
  margin: 0 0 8px;
  color: var(--text-strong);
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.01em;
}

.auth-sub {
  margin: 0 0 30px;
  color: var(--text-muted);
  font-size: 14px;
  line-height: 1.7;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__label) {
  color: var(--text);
  font-weight: 600;
}

:deep(.el-input__wrapper) {
  padding: 4px 14px;
}

:deep(.el-input__inner) {
  height: 42px;
}

:deep(.el-button--large) {
  width: 100%;
  margin-top: 6px;
}

@media (max-width: 900px) {
  .auth-page {
    grid-template-columns: 1fr;
  }

  .auth-brand {
    display: none;
  }

  .mobile-brand {
    display: flex;
  }

  .auth-card h2 {
    font-size: 28px;
  }

  .back-link {
    margin-bottom: 24px;
  }
}
</style>
