<template>
  <div class="page-wrapper">
    <!-- 高端金融风弥散背景层 -->
    <div class="mesh-background">
      <div class="mesh-blob blob-blue"></div>
      <div class="mesh-blob blob-cyan"></div>
      <div class="mesh-blob blob-purple"></div>
    </div>

    <!-- 登录注册一体化容器 -->
    <div class="auth-container">
      <!-- 品牌极简 Logo -->
      <div class="brand-minimal">
        <div class="logo-dot"></div>
        <span class="brand-name">员工信息管理系统</span>
      </div>

      <!-- 悬浮呼吸卡片 -->
      <div class="auth-card" :class="{ 'is-register': isRegister }">
        <!-- 头部文案 -->
        <div class="card-header">
          <transition name="fade-slide" mode="out-in">
            <div :key="isRegister ? 'reg' : 'login'">
              <h2 class="title">{{ isRegister ? '创建新账号' : '欢迎回来' }}</h2>
              <p class="subtitle">{{ isRegister ? '加入现代化的企业协作平台' : '使用您的凭据访问管理后台' }}</p>
            </div>
          </transition>
        </div>

        <!-- 表单区 -->
        <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleSubmit" label-position="top"
          class="minimal-form">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large" class="fin-input" />
          </el-form-item>

          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large"
              class="fin-input" />
          </el-form-item>

          <el-form-item v-if="isRegister" label="确认密码" prop="confirmPassword">
            <el-input v-model="form.confirmPassword" type="password" show-password placeholder="请再次输入密码" size="large"
              class="fin-input" />
          </el-form-item>

          <el-form-item label="安全验证" prop="code">
            <div class="captcha-box">
              <el-input v-model="form.code" placeholder="验证码" size="large" class="fin-input captcha-input" />
              <div class="captcha-img" @click="loadCaptcha">
                <img :src="captchaSrc" alt="captcha" v-if="captchaSrc" />
                <el-icon v-else class="is-loading"><Loading /></el-icon>
              </div>
            </div>
          </el-form-item>

          <!-- 提交按钮 -->
          <div class="action-area">
            <el-button type="primary" class="fin-btn-primary" :loading="loading" @click="handleSubmit">
              {{ isRegister ? '注册并开始' : '立即登录' }}
            </el-button>
          </div>
        </el-form>

        <!-- 模式切换 -->
        <div class="auth-footer">
          <span class="hint">{{ isRegister ? '已有账号？' : '还没有账号？' }}</span>
          <el-link type="primary" :underline="false" class="toggle-link" @click="toggleMode">
            {{ isRegister ? '返回登录' : '立即注册' }}
          </el-link>
        </div>
      </div>

      <!-- 底部版权 (极简) -->
      <div class="minimal-footer">
        <span>© 2026 员工信息管理系统</span>
        <span class="dot">·</span>
        <span>Secure Infrastructure</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import { getCaptcha } from '@/api/auth'
import { useAuthStore } from '@/store/auth'
import request from '@/utils/request' // 用于直接调用注册接口

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)
const isRegister = ref(false)
const captchaSrc = ref('')

const form = reactive({
  username: 'admin',
  password: 'admin123',
  confirmPassword: '',
  code: '',
  uuid: ''
})

const rules = computed(() => ({
  username: [{ required: true, message: '用户名不能为空', trigger: 'blur' }],
  password: [{ required: true, message: '密码不能为空', trigger: 'blur' }],
  confirmPassword: [
    { required: isRegister.value, message: '确认密码不能为空', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (isRegister.value && value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [{ required: true, message: '验证码不能为空', trigger: 'blur' }]
}))

function toggleMode () {
  isRegister.value = !isRegister.value
  form.code = ''
  loadCaptcha()
}

async function loadCaptcha () {
  try {
    const res = await getCaptcha()
    captchaSrc.value = `data:image/gif;base64,${res.img}`
    form.uuid = res.uuid
  } catch (err) {
    ElMessage.error('验证码加载失败')
  }
}

async function handleSubmit () {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    loading.value = true
    try {
      if (isRegister.value) {
        // 调用注册接口
        await request({
          url: '/register',
          method: 'post',
          data: form
        })
        ElMessage.success('注册成功，请登录')
        isRegister.value = false
        loadCaptcha()
      } else {
        // 登录逻辑
        await authStore.login(form)
        ElMessage({
          message: '身份验证成功',
          type: 'success',
          plain: true,
          duration: 1500
        })
        router.push('/home')
      }
    } catch (error) {
      console.error(error)
      form.code = ''
      loadCaptcha()
    } finally {
      loading.value = false
    }
  })
}

loadCaptcha()
</script>

<style scoped>
/* 核心：无滚动条容器 */
.page-wrapper {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  background-color: #f8fafc; /* 浅灰色背景，金融风基底 */
  display: flex;
  align-items: center;
  justify-content: center;
  font-family: 'Inter', -apple-system, sans-serif;
}

/* --- 弥散渐变背景 (Mesh Gradient) --- */
.mesh-background {
  position: absolute;
  inset: 0;
  z-index: 0;
  filter: blur(80px);
  opacity: 0.4;
}

.mesh-blob {
  position: absolute;
  border-radius: 50%;
  animation: mesh-move 20s infinite alternate ease-in-out;
}

.blob-blue {
  width: 600px; height: 600px;
  background: #3b82f6;
  top: -100px; left: -100px;
}

.blob-cyan {
  width: 500px; height: 500px;
  background: #06b6d4;
  bottom: -50px; right: 20%;
  animation-delay: -5s;
}

.blob-purple {
  width: 400px; height: 400px;
  background: #8b5cf6;
  top: 30%; right: -50px;
  animation-delay: -10s;
}

@keyframes mesh-move {
  0% { transform: translate(0, 0) rotate(0deg) scale(1); }
  100% { transform: translate(15%, 10%) rotate(30deg) scale(1.1); }
}

/* --- 内容布局 --- */
.auth-container {
  position: relative;
  z-index: 1;
  width: 100%;
  max-width: 460px;
  display: flex;
  flex-direction: column;
  align-items: center;
  animation: content-in 0.8s cubic-bezier(0.16, 1, 0.3, 1);
}

@keyframes content-in {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* --- Logo 极简风 --- */
.brand-minimal {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 32px;
}

.logo-dot {
  width: 12px;
  height: 12px;
  background: #3b82f6; /* 商务蓝 */
  border-radius: 4px;
  box-shadow: 0 0 15px rgba(59, 130, 246, 0.5);
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
  color: #0f172a;
  letter-spacing: -0.5px;
}

/* --- 悬浮呼吸卡片 --- */
.auth-card {
  width: 100%;
  background: rgba(255, 255, 255, 0.85);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 24px; /* 大圆角 24px */
  padding: 48px 40px;
  box-shadow:
    0 40px 100px -20px rgba(0, 0, 0, 0.05),
    0 4px 6px -1px rgba(0, 0, 0, 0.02);
  transition: all 0.5s cubic-bezier(0.16, 1, 0.3, 1);
}

.card-header {
  margin-bottom: 32px;
}

.title {
  font-size: 26px;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 8px;
  letter-spacing: -1px;
}

.subtitle {
  font-size: 15px;
  color: #64748b;
  margin: 0;
}

/* --- 极简金融表单 --- */
.minimal-form :deep(.el-form-item) {
  margin-bottom: 24px;
}

.minimal-form :deep(.el-form-item__label) {
  font-weight: 600;
  color: #475569;
  font-size: 13px;
  padding-bottom: 8px;
  line-height: 1;
}

.fin-input :deep(.el-input__wrapper) {
  background: #ffffff !important;
  box-shadow: 0 0 0 1px #e2e8f0 inset !important;
  border-radius: 12px !important;
  padding: 8px 16px !important;
  transition: all 0.2s ease !important;
}

.fin-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px #cbd5e1 inset !important;
}

.fin-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1), 0 0 0 1px #3b82f6 inset !important;
}

.fin-input :deep(.el-input__inner) {
  height: 32px;
  font-size: 15px;
  font-weight: 500;
  color: #0f172a;
}

/* 验证码布局 */
.captcha-box {
  display: flex;
  gap: 12px;
  width: 100%;
}

.captcha-img {
  width: 120px;
  height: 50px;
  background: #f1f5f9;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: 1px solid #e2e8f0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.captcha-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

/* --- 商务蓝按钮 --- */
.action-area {
  margin-top: 32px;
}

.fin-btn-primary {
  width: 100%;
  height: 52px;
  font-size: 16px;
  font-weight: 700;
  border-radius: 14px;
  background-color: #3b82f6 !important;
  border: none !important;
  box-shadow: 0 10px 20px -5px rgba(59, 130, 246, 0.3) !important;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

.fin-btn-primary:hover {
  transform: translateY(-1px);
  background-color: #2563eb !important;
  box-shadow: 0 15px 30px -5px rgba(59, 130, 246, 0.4) !important;
}

/* --- 注册引导 --- */
.auth-footer {
  margin-top: 24px;
  text-align: center;
  font-size: 14px;
}

.hint {
  color: #94a3b8;
}

.toggle-link {
  font-weight: 700;
  margin-left: 4px;
}

/* --- 底部版权 --- */
.minimal-footer {
  margin-top: 40px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #94a3b8;
  font-weight: 500;
}

.dot {
  opacity: 0.5;
}

/* --- 过渡动画 --- */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(10px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}
</style>

<style>
/* 全局覆盖：移除任何可能的系统滚动条 */
html, body {
  overflow: hidden !important;
  height: 100% !important;
  margin: 0;
  padding: 0;
}

/* 金融风极简 Message */
.el-message {
  border: none !important;
  background: #ffffff !important;
  border-radius: 12px !important;
  padding: 14px 24px !important;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1) !important;
}

.el-message .el-message__content {
  color: #0f172a !important;
  font-weight: 600 !important;
}

.el-message--success .el-message__icon {
  color: #10b981 !important; /* 生机绿 */
}
</style>
