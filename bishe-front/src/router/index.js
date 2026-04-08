import { createRouter, createWebHashHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { getToken } from '@/utils/auth'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/LoginView.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/PortalLayout.vue'),
    children: [
      { path: '', redirect: '/home' },
      { path: '/home', name: 'Home', component: () => import('@/views/HomeView.vue'), meta: { title: '首页' } },
      { path: '/profile', name: 'Profile', component: () => import('@/views/ProfileView.vue'), meta: { title: '个人信息' } },
      { path: '/attendance', name: 'Attendance', component: () => import('@/views/AttendanceView.vue'), meta: { title: '考勤管理' } },
      { path: '/salary', name: 'Salary', component: () => import('@/views/SalaryView.vue'), meta: { title: '薪资管理' } },
      { path: '/suggestion', name: 'Suggestion', component: () => import('@/views/SuggestionView.vue'), meta: { title: '建议管理' } },
      { path: '/meeting', name: 'Meeting', component: () => import('@/views/MeetingView.vue'), meta: { title: '会议预约' } },
      { path: '/notice', name: 'Notice', component: () => import('@/views/NoticeView.vue'), meta: { title: '通知公告' } }
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()
  document.title = `${to.meta?.title || '员工端'} - ${__APP_TITLE__}`

  if (to.meta?.public) {
    if (getToken()) {
      return '/home'
    }
    return true
  }

  if (!getToken()) {
    return '/login'
  }

  if (!authStore.loaded) {
    try {
      await authStore.fetchInfo()
    } catch (error) {
      authStore.reset()
      ElMessage.error('登录状态失效，请重新登录')
      return '/login'
    }
  }

  if (!authStore.roles.some((role) => ['admin', 'employee'].includes(role))) {
    ElMessage.error('当前账号没有员工端访问权限')
    authStore.reset()
    return '/login'
  }

  return true
})

export default router
