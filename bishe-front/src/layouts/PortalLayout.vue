<template>
  <div class="obsidian-shell">
    <!-- 全局星云动态背景 -->
    <div class="nebula-bg">
      <div class="nebula-orb orb-1"></div>
      <div class="nebula-orb orb-2"></div>
      <div class="nebula-noise"></div>
    </div>

    <!-- 极细致镜面顶栏 -->
    <header class="top-nav-obsidian">
      <div class="nav-container">
        <div class="brand-obsidian" @click="$router.push('/home')">
          <div class="brand-icon">
            <el-icon><Menu /></el-icon>
          </div>
          <div class="brand-text">
            <span class="main">员工云平台</span>
            <span class="sub">员工信息管理系统</span>
          </div>
        </div>

        <nav class="nav-links-obsidian">
          <div v-for="item in navItems" :key="item.path"
               class="nav-item"
               :class="{ active: route.path === item.path }"
               @click="$router.push(item.path)">
            {{ item.label }}
            <div class="active-line" v-if="route.path === item.path"></div>
          </div>
        </nav>

        <div class="user-area-obsidian">
          <div class="status-badge">
            <span class="dot"></span>
            节点状态: 正常
          </div>
          <el-dropdown trigger="click" popper-class="obsidian-dropdown">
            <div class="user-trigger">
              <img :src="authStore.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=Felix'" alt="avatar" />
              <span class="user-display-name">{{ authStore.displayName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="$router.push('/profile')">系统设置</el-dropdown-item>
                <el-dropdown-item @click="$router.push('/notice')">通知公告</el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout" class="logout">注销连接</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </header>

    <!-- 顶部极简面包屑 -->
    <div class="meta-bar-obsidian" v-if="route.path !== '/home'">
      <div class="meta-content">
        <div class="breadcrumb">
          <span @click="$router.push('/home')">工作台</span>
          <el-icon><ArrowRight /></el-icon>
          <span class="current">{{ currentLabel }}</span>
        </div>
      </div>
    </div>

    <!-- 路由主舞台 -->
    <main class="main-stage">
      <RouterView v-slot="{ Component }">
        <transition name="stage-flow" mode="out-in">
          <component :is="Component" />
        </transition>
      </RouterView>
    </main>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { Menu, ArrowDown, ArrowRight } from '@element-plus/icons-vue'
import { useAuthStore } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const navItems = [
  { label: '控制台', path: '/home' },
  { label: '考勤中心', path: '/attendance' },
  { label: '薪资报表', path: '/salary' },
  { label: '意见反馈', path: '/suggestion' },
  { label: '会议预约', path: '/meeting' },
  { label: '个人中枢', path: '/profile' }
]

const currentLabel = computed(() => {
  return route.meta?.title || navItems.find(item => item.path === route.path)?.label || '页面详情'
})

async function handleLogout () {
  try {
    await ElMessageBox.confirm('确定要断开与系统的安全连接吗？', '安全提示', {
      confirmButtonText: '确定退出',
      cancelButtonText: '取消',
      type: 'warning',
      roundButton: true
    })
    await authStore.logout()
    router.push('/login')
  } catch (e) {}
}
</script>

<style scoped>
/* 原有 Obsidian 样式保持不变，仅增加用户名显示样式 */
.user-display-name {
  font-size: 13px;
  font-weight: 600;
  color: #71717a;
  margin-left: 4px;
}
.user-trigger:hover .user-display-name { color: #fff; }

/* ... 其余 style 保持不变 ... */
.obsidian-shell {
  position: relative;
  height: 100vh;
  min-height: 100vh;
  background-color: #09090b;
  color: #fff;
  display: flex;
  flex-direction: column;
  overflow-x: hidden;
}

.nebula-bg {
  position: fixed;
  inset: 0;
  z-index: 0;
  pointer-events: none;
}
.nebula-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(120px);
  opacity: 0.15;
  animation: drift 20s infinite alternate ease-in-out;
}
.orb-1 { width: 600px; height: 600px; background: #3b82f6; top: -100px; left: -100px; }
.orb-2 { width: 500px; height: 500px; background: #8b5cf6; bottom: -50px; right: -50px; animation-delay: -5s; }
.nebula-noise {
  position: absolute; inset: 0;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 200 200' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.65'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)' opacity='0.05'/%3E%3C/svg%3E");
}

@keyframes drift {
  from { transform: translate(0, 0) scale(1); }
  to { transform: translate(50px, 50px) scale(1.2); }
}

.top-nav-obsidian {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  background: rgba(9, 9, 11, 0.8);
  backdrop-filter: blur(16px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  justify-content: center;
}

.nav-container {
  width: 100%;
  max-width: 1400px;
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand-obsidian { display: flex; align-items: center; gap: 14px; cursor: pointer; }
.brand-icon {
  width: 32px; height: 32px; background: #fff; border-radius: 8px;
  display: flex; align-items: center; justify-content: center; color: #000;
}
.brand-text { display: flex; flex-direction: column; line-height: 1; }
.brand-text .main { font-size: 16px; font-weight: 900; letter-spacing: 1px; }
.brand-text .sub { font-size: 9px; font-weight: 700; color: #71717a; margin-top: 2px; }

.nav-links-obsidian { display: flex; gap: 32px; height: 100%; align-items: center; }
.nav-item {
  position: relative;
  font-size: 14px; font-weight: 500; color: #a1a1aa; cursor: pointer;
  transition: color 0.3s;
}
.nav-item:hover { color: #fff; }
.nav-item.active { color: #fff; font-weight: 600; }
.active-line {
  position: absolute; bottom: -24px; left: 0; right: 0; height: 2px; background: #fff;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

.user-area-obsidian { display: flex; align-items: center; gap: 24px; }
.status-badge {
  font-size: 11px; font-weight: 700; color: #71717a; letter-spacing: 0.5px;
  display: flex; align-items: center; gap: 6px;
}
.status-badge .dot { width: 6px; height: 6px; background: #22c55e; border-radius: 50%; box-shadow: 0 0 10px #22c55e; }

.user-trigger { display: flex; align-items: center; gap: 8px; cursor: pointer; color: #71717a; }
.user-trigger:hover { color: #fff; }
.user-trigger img { width: 28px; height: 28px; border-radius: 50%; border: 1px solid rgba(255, 255, 255, 0.1); }

.meta-bar-obsidian {
  height: 40px; background: rgba(255, 255, 255, 0.02);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  display: flex; justify-content: center;
}
.meta-content { width: 100%; max-width: 1400px; padding: 0 40px; display: flex; align-items: center; }
.breadcrumb { display: flex; align-items: center; gap: 8px; font-size: 12px; font-weight: 600; color: #71717a; }
.breadcrumb span { cursor: pointer; transition: color 0.2s; }
.breadcrumb span:hover { color: #fff; }
.breadcrumb .current { color: #fff; cursor: default; }

.main-stage {
  flex: 1;
  min-height: 0;
  position: relative;
  z-index: 1;
  padding: 40px;
  overflow-y: auto;
  overscroll-behavior: contain;
}

.stage-flow-enter-active,
.stage-flow-leave-active {
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
}
.stage-flow-enter-from { opacity: 0; transform: scale(0.98) translateY(10px); }
.stage-flow-leave-to { opacity: 0; transform: scale(1.02) translateY(-10px); }
</style>


<style>
/* =========================================================
   全局黑曜石组件补丁 (Obsidian Component Patches)
   彻底修复白色扎眼组件，实现全场景暗黑工业风
========================================================= */

/* 1. 深度调优所有输入框、选择器、日期选择器的包装器 */
.el-input__wrapper,
.el-select__wrapper,
.el-textarea__inner,
.el-date-editor.el-input__wrapper {
  background-color: #18181b !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.08) inset !important;
  border-radius: 10px !important;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1) !important;
}

/* 移除原生边框 */
.el-input__wrapper:hover,
.el-select__wrapper:hover {
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.2) inset !important;
}

/* 焦点状态：电光蓝发光 */
.el-input__wrapper.is-focus,
.el-select__wrapper.is-focused {
  background-color: #09090b !important;
  box-shadow: 0 0 0 1px #3b82f6 inset, 0 0 12px rgba(59, 130, 246, 0.2) !important;
}

/* 文字颜色调整 */
.el-input__inner,
.el-select__placeholder,
.el-textarea__inner {
  color: #fff !important;
  font-weight: 500 !important;
}

.el-input__inner::placeholder {
  color: #52525b !important;
}

/* 2. 彻底重塑 Element 按钮体系 */
.el-button--primary {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%) !important;
  border: none !important;
  color: #fff !important;
  font-weight: 700 !important;
  border-radius: 10px !important;
  box-shadow: 0 4px 12px rgba(37, 99, 235, 0.2) !important;
}

.el-button--primary:hover {
  transform: translateY(-1px) !important;
  filter: brightness(1.1) !important;
  box-shadow: 0 8px 20px rgba(37, 99, 235, 0.3) !important;
}

/* 修复您提到的“太白了”的按钮（通常是 Default 按钮） */
.el-button:not(.el-button--primary):not(.el-button--text) {
  background-color: rgba(255, 255, 255, 0.03) !important;
  border: 1px solid rgba(255, 255, 255, 0.08) !important;
  color: #a1a1aa !important;
  border-radius: 10px !important;
}

.el-button:not(.el-button--primary):not(.el-button--text):hover {
  background-color: rgba(255, 255, 255, 0.08) !important;
  color: #fff !important;
  border-color: rgba(255, 255, 255, 0.2) !important;
}

/* 3. 日期选择器、下拉框等弹出面板适配 */
.el-picker-panel,
.el-select__popper,
.el-cascader__dropdown,
.el-dropdown__menu {
  background-color: #18181b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.5) !important;
  border-radius: 14px !important;
}

/* 内部条目 Hover */
.el-select-dropdown__item.is-hovering,
.el-picker-panel__content td.available:hover {
  background-color: rgba(255, 255, 255, 0.05) !important;
}

.el-picker-panel__header,
.el-date-table th {
  color: #71717a !important;
  border-bottom-color: rgba(255, 255, 255, 0.05) !important;
}

.el-date-table td.next-month, .el-date-table td.prev-month {
  color: #3f3f46 !important;
}

/* 4. 滚动条美化（全站统一） */
::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

::-webkit-scrollbar-track {
  background: transparent;
}

::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
}

::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 修复您截图中的面包屑扎眼问题 */
.meta-bar-obsidian {
  background: rgba(255, 255, 255, 0.01) !important;
}

/* 针对全屏 Loading 的适配 */
.el-loading-mask {
  background-color: rgba(9, 9, 11, 0.8) !important;
  backdrop-filter: blur(4px) !important;
}
</style>
