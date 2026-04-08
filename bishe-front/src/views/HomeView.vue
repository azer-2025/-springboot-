<template>
  <div v-loading="loading" class="obsidian-dashboard">
    <!-- 第一行：Hero 迎宾与状态 -->
    <div class="obsidian-row hero-row">
      <!-- 核心欢迎区 -->
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">系统就绪 // 权限已确认</div>
          <h1 class="title-obsidian">
            欢迎回来，<br />
            <span class="user-highlight">{{ authStore.displayName }}</span>
          </h1>
          <p class="desc-obsidian">当前系统时间：{{ currentFullDate }}。您的账号目前连接状态稳定，今日有 {{ focusItems.length }} 项待处理任务。</p>
          <div class="hero-actions-obsidian">
            <button class="btn-obsidian-primary" @click="$router.push('/attendance')">
              {{ home.todayAttendance?.checkInTime ? '查看今日考勤' : '立即接入签到' }}
            </button>
            <button class="btn-obsidian-secondary" @click="$router.push('/meeting')">同步会议日程</button>
          </div>
        </div>
      </div>

      <!-- 实时状态矩阵 -->
      <div class="status-matrix">
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>本月薪资预估</span>
            <el-icon><money /></el-icon>
          </div>
          <div class="mini-body">
            <span class="symbol">¥</span>
            <strong>{{ formatMoney(home.currentSalary).replace('¥', '') }}</strong>
          </div>
          <div class="mini-footer success">本月累计实发</div>
        </div>
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>待办任务中心</span>
            <el-icon><files /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ home.pendingLeaveCount || 0 }}</strong>
            <span class="unit">项</span>
          </div>
          <div class="mini-footer warning">待您及时处理</div>
        </div>
      </div>
    </div>

    <!-- 第二行：核心便当盒 -->
    <div class="obsidian-row bento-row">
      <!-- 考勤记录卡片 -->
      <div class="obsidian-card info-bento">
        <h3 class="bento-title">实时状态监控</h3>
        <div class="bento-list">
          <div class="bento-item">
            <div class="b-icon bg-blue"><el-icon><timer /></el-icon></div>
            <div class="b-content">
              <label>今日上班打卡</label>
              <span>{{ home.todayAttendance?.checkInTime ? formatDate(home.todayAttendance.checkInTime, true) : '尚未签到' }}</span>
            </div>
          </div>
          <div class="bento-item">
            <div class="b-icon bg-purple"><el-icon><calendar /></el-icon></div>
            <div class="b-content">
              <label>下一场会议</label>
              <span>{{ nextMeeting.subject }}</span>
            </div>
          </div>
          <div class="bento-item">
            <div class="b-icon bg-green"><el-icon><check /></el-icon></div>
            <div class="b-content">
              <label>节点安全状态</label>
              <span class="status-active">加密连接已激活</span>
            </div>
          </div>
        </div>
      </div>


      <!-- 效能图表 -->
      <div class="obsidian-card chart-bento main-chart">
        <div class="chart-header-obsidian">
          <h3>工时能效趋势</h3>
          <div class="chart-legend-obsidian">
            <span class="l-dot"></span> 有效工时统计 (h)
          </div>
        </div>
        <div class="chart-box">
          <PortalChartCard :option="attendanceChartOption" />
        </div>
      </div>

      <!-- 资源饼图 -->
      <div class="obsidian-card chart-bento sub-chart">
        <h3 class="bento-title">资源利用分布</h3>
        <div class="pie-box">
          <PortalChartCard :option="meetingChartOption" />
        </div>
        <div class="pie-footer">
          <div class="p-item"><span class="p-dot p-blue"></span> 通过</div>
          <div class="p-item"><span class="p-dot p-orange"></span> 待审</div>
        </div>
      </div>
    </div>

    <!-- 第三行：快捷导航 -->
    <div class="obsidian-row quick-row">
      <div class="obsidian-card quick-access">
        <h3 class="bento-title">快捷操作中枢</h3>
        <div class="quick-grid-obsidian">
          <div v-for="item in quickActions" :key="item.title" class="q-box" @click="$router.push(item.path)">
            <div class="q-icon"><el-icon><Right /></el-icon></div>
            <span>{{ item.title }}</span>
          </div>
        </div>
      </div>
      <div class="obsidian-card notification-card">
        <h3 class="bento-title">焦点通知中心</h3>
        <div class="noti-list">
          <div v-for="item in noticeItems" :key="item.noticeId" class="noti-item">
            <div class="noti-text">
              <strong>{{ item.noticeTitle }}</strong>
              <p>{{ item.noticeSummary }}</p>
            </div>
            <el-button link class="noti-btn" @click="$router.push('/notice')">查看</el-button>
          </div>
          <div v-if="!noticeItems.length" class="noti-empty">
            <strong>暂无公告</strong>
            <p>管理员发布新的通知公告后，这里会自动同步。</p>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getAttendanceList, getMeetingList, getNoticeList, getPortalHome } from '@/api/portal'
import { useAuthStore } from '@/store/auth'
import { formatDate, formatMoney } from '@/utils/format'
import { Timer, Calendar, Money, Files, Check, Right } from '@element-plus/icons-vue'
import PortalChartCard from '@/components/PortalChartCard.vue'

const authStore = useAuthStore()
const router = useRouter()
const loading = ref(false)
const home = reactive({})
const attendanceRows = ref([])
const meetingRows = ref([])
const noticeRows = ref([])

const quickActions = [
  { title: '薪资结算', path: '/salary' },
  { title: '接入签到', path: '/attendance' },
  { title: '会议核心', path: '/meeting' },
  { title: '个人中枢', path: '/profile' }
]

const currentFullDate = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年 ${now.getMonth() + 1}月 ${now.getDate()}日`
})

const nextMeeting = computed(() => {
  const item = home.upcomingMeetings?.[0]
  return item ? { subject: item.subject } : { subject: '暂无待办会议' }
})

const focusItems = computed(() => [
  {
    title: home.todayAttendance?.checkInTime ? '接入记录已更新' : '身份签到待执行',
    desc: '系统正在等待主节点考勤同步...',
    action: '执行',
    path: '/attendance'
  },
  {
    title: `${home.pendingLeaveCount || 0} 项请求待审批`,
    desc: '检测到未处理的请假申请。',
    action: '处理',
    path: '/attendance'
  }
])

const noticeItems = computed(() => {
  return noticeRows.value.slice(0, 3).map(item => ({
    noticeId: item.noticeId,
    noticeTitle: item.noticeTitle,
    noticeSummary: summarizeNotice(item.noticeContent)
  }))
})

const attendanceChartOption = computed(() => {
  const rows = attendanceRows.value.slice(0, 7).reverse()
  return {
    color: ['#3b82f6'],
    grid: { left: 40, right: 10, top: 20, bottom: 30 },
    xAxis: {
      type: 'category',
      data: rows.map(item => (item.attendanceDate || '').slice(5)),
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#71717a', fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: { 
      type: 'value', 
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)', type: 'dashed' } },
      axisLabel: { color: '#71717a', fontSize: 11 }
    },
    series: [{
      type: 'line',
      smooth: 0.4,
      showSymbol: false,
      lineStyle: { width: 3, color: '#3b82f6' },
      areaStyle: {
        color: {
          type: 'linear', x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [{ offset: 0, color: 'rgba(59, 130, 246, 0.2)' }, { offset: 1, color: 'transparent' }]
        }
      },
      data: rows.map(item => Number(item.workHours || 0))
    }]
  }
})

const meetingChartOption = computed(() => {
  const counts = [0, 0, 0, 0, 0]
  meetingRows.value.forEach(item => {
    const idx = Number(item.status || 0)
    if (counts[idx] !== undefined) counts[idx]++
  })
  return {
    color: ['#3b82f6', '#f59e0b', '#ef4444'],
    series: [{
      type: 'pie',
      radius: ['70%', '90%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#18181b', borderWidth: 4 },
      label: { show: false },
      data: [
        { value: counts[1], name: '已通过' },
        { value: counts[0], name: '待审批' },
        { value: counts[2], name: '已驳回' }
      ]
    }]
  }
})

async function loadData () {
  loading.value = true
  try {
    const [homeRes, attendanceRes, meetingRes, noticeRes] = await Promise.all([
      getPortalHome(),
      getAttendanceList({ pageNum: 1, pageSize: 7 }),
      getMeetingList({ pageNum: 1, pageSize: 100 }),
      getNoticeList({ pageNum: 1, pageSize: 3 })
    ])
    Object.assign(home, homeRes)
    attendanceRows.value = attendanceRes.rows || []
    meetingRows.value = meetingRes.rows || []
    noticeRows.value = noticeRes.rows || []
  } finally {
    loading.value = false
  }
}

function summarizeNotice(content) {
  const plain = String(content || '')
    .replace(/<[^>]+>/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
  return plain || '暂无内容摘要'
}

onMounted(loadData)
</script>

<style scoped>
.obsidian-dashboard {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.obsidian-row { display: flex; gap: 24px; }

.obsidian-card {
  background: #18181b;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 32px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.obsidian-card:hover { border-color: rgba(255, 255, 255, 0.2); transform: translateY(-2px); }

.hero-row { height: 380px; }
.welcome-card { flex: 2; display: flex; align-items: center; background: linear-gradient(135deg, #18181b 0%, #09090b 100%); }
.glow-effect {
  position: absolute; top: -50%; left: -50%; width: 200%; height: 200%;
  background: radial-gradient(circle at center, rgba(59, 130, 246, 0.05) 0%, transparent 50%);
  pointer-events: none;
}
.kicker-obsidian { font-size: 10px; font-weight: 800; color: #3b82f6; letter-spacing: 2px; margin-bottom: 16px; }
.title-obsidian { font-size: 48px; font-weight: 900; line-height: 1.1; letter-spacing: -2px; margin: 0 0 20px; }
.user-highlight { color: #3b82f6; text-shadow: 0 0 20px rgba(59, 130, 246, 0.3); }
.desc-obsidian { font-size: 15px; color: #71717a; max-width: 460px; line-height: 1.6; margin-bottom: 32px; }

.btn-obsidian-primary {
  background: #fff; color: #000; border: none; padding: 12px 28px; border-radius: 10px;
  font-weight: 700; font-size: 14px; cursor: pointer; margin-right: 12px;
}
.btn-obsidian-secondary {
  background: rgba(255,255,255,0.05); color: #fff; border: 1px solid rgba(255,255,255,0.1); 
  padding: 12px 28px; border-radius: 10px; font-weight: 700; font-size: 14px; cursor: pointer;
}

.status-matrix { flex: 1; display: flex; flex-direction: column; gap: 24px; }
.mini-stat { flex: 1; padding: 24px; display: flex; flex-direction: column; justify-content: space-between; }
.mini-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 800; color: #71717a; letter-spacing: 1px; }
.mini-body { display: flex; align-items: baseline; gap: 4px; }
.mini-body strong { font-size: 32px; font-weight: 900; letter-spacing: -1px; }
.mini-footer { font-size: 11px; font-weight: 700; }
.mini-footer.success { color: #22c55e; }
.mini-footer.warning { color: #f59e0b; }

.bento-row { height: 420px; }
.info-bento { flex: 1; }
.main-chart { flex: 1.5; }
.sub-chart { flex: 0.8; }

.bento-title { font-size: 14px; font-weight: 800; color: #fff; margin: 0 0 24px; letter-spacing: 0.5px; }
.bento-list { display: flex; flex-direction: column; gap: 20px; }
.bento-item { display: flex; align-items: center; gap: 16px; }
.b-icon { width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 18px; }
.bg-blue { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.bg-purple { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }
.bg-green { background: rgba(34, 197, 94, 0.1); color: #22c55e; }
.b-content label { font-size: 10px; font-weight: 700; color: #71717a; display: block; text-transform: uppercase; }
.b-content span { font-size: 14px; font-weight: 600; }
.status-active { color: #22c55e; text-shadow: 0 0 10px rgba(34, 197, 94, 0.3); }

.chart-header-obsidian { display: flex; justify-content: space-between; margin-bottom: 24px; }
.chart-legend-obsidian { font-size: 11px; color: #71717a; font-weight: 700; }
.l-dot { display: inline-block; width: 8px; height: 8px; background: #3b82f6; border-radius: 50%; margin-right: 6px; }
.chart-box { height: 280px; }
.pie-box { height: 240px; }
.pie-footer { display: flex; justify-content: center; gap: 16px; margin-top: 12px; }
.p-item { display: flex; align-items: center; gap: 6px; font-size: 11px; font-weight: 700; color: #71717a; }
.p-dot { width: 6px; height: 6px; border-radius: 50%; }
.p-blue { background: #3b82f6; }
.p-orange { background: #f59e0b; }

.quick-access { flex: 1.5; }
.notification-card { flex: 1; }
.quick-grid-obsidian { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.q-box { 
  background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.05);
  border-radius: 16px; padding: 20px; text-align: center; cursor: pointer; transition: all 0.2s;
}
.q-box:hover { background: #fff; border-color: #fff; }
.q-box:hover .q-icon, .q-box:hover span { color: #000; }
.q-icon { font-size: 20px; color: #3b82f6; margin-bottom: 8px; }
.q-box span { font-size: 12px; font-weight: 700; color: #a1a1aa; }

.noti-list { display: flex; flex-direction: column; gap: 12px; }
.noti-item { 
  display: flex; align-items: center; justify-content: space-between; 
  padding: 16px; background: rgba(255,255,255,0.02); border-radius: 14px;
}
.noti-text strong { font-size: 13px; color: #fff; display: block; }
.noti-text p { font-size: 11px; color: #71717a; margin: 2px 0 0; }
.noti-btn { color: #3b82f6 !important; font-weight: 800 !important; font-size: 11px !important; letter-spacing: 1px; }
.noti-empty { padding: 20px 16px; border-radius: 14px; background: rgba(255,255,255,0.02); }
.noti-empty strong { display: block; font-size: 13px; color: #fff; margin-bottom: 6px; }
.noti-empty p { margin: 0; font-size: 11px; color: #71717a; }

@media (max-width: 1200px) {
  .obsidian-row { flex-direction: column; }
  .hero-row, .bento-row { height: auto; }
}
</style>
