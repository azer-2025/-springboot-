<template>
  <div v-loading="loading" class="obsidian-admin-dashboard" :class="{ embedded: props.embedded }">
    <!-- 顶部环境光晕 -->
    <div class="nebula-overlay"></div>

    <!-- 顶部标题与筛选 -->
    <div class="dashboard-header-obsidian">
      <div class="header-left">
        <h1 class="obsidian-title">系统数据 <span>实时监控中心</span></h1>
        <p class="obsidian-subtitle">当前统计周期 // {{ queryMonth }}</p>
      </div>
      <div class="header-right">
        <el-date-picker
          v-model="queryMonth"
          type="month"
          value-format="YYYY-MM"
          class="obsidian-date-picker"
          @change="getData"
          :clearable="false"
        />
      </div>
    </div>

    <!-- 核心 KPI 矩阵 (发光卡片) -->
    <div class="kpi-grid-obsidian">
      <div v-for="(card, index) in statCards" :key="card.label" class="kpi-card-obsidian" :class="'card-variant-' + index">
        <div class="kpi-inner">
          <div class="kpi-head">
            <span class="kpi-label">{{ card.label }}</span>
            <div class="kpi-icon-box">
              <el-icon v-if="index === 0"><user /></el-icon>
              <el-icon v-if="index === 1"><circle-check /></el-icon>
              <el-icon v-if="index === 2"><timer /></el-icon>
              <el-icon v-if="index === 3"><money /></el-icon>
            </div>
          </div>
          <div class="kpi-body">
            <strong class="kpi-value">{{ card.value }}</strong>
          </div>
          <div class="kpi-foot">
            <span class="kpi-hint">{{ card.hint }}</span>
            <div class="kpi-status" :class="{ 'is-active': index !== 2 }">
              <span class="pulse-dot"></span>
              {{ index === 3 ? '资产统计' : '实时' }}
            </div>
          </div>
        </div>
        <div class="kpi-glow"></div>
      </div>
    </div>

    <!-- 主便当盒布局 -->
    <div class="bento-layout-obsidian">
      <!-- 增长趋势 (2x1) -->
      <div class="bento-item span-2 trend-panel">
        <div class="bento-header-obsidian">
          <div class="b-title">
            <el-icon><trend-charts /></el-icon>
            <span>员工人数增长趋势 // 6-MONTH</span>
          </div>
        </div>
        <div ref="trendRef" class="chart-box" />
      </div>

      <!-- 薪资结构 -->
      <div class="bento-item salary-panel">
        <div class="bento-header-obsidian">
          <div class="b-title">
            <el-icon><pie-chart /></el-icon>
            <span>薪资结构分布 // RATIO</span>
          </div>
        </div>
        <div ref="salaryRef" class="chart-box" />
      </div>

      <!-- 考勤率 -->
      <div class="bento-item attendance-panel">
        <div class="bento-header-obsidian">
          <div class="b-title">
            <el-icon><histogram /></el-icon>
            <span>部门月度考勤率 // PERCENT</span>
          </div>
        </div>
        <div ref="attendanceRef" class="chart-box" />
      </div>

      <!-- 管理贴士 (暗黑沉浸) -->
      <div class="bento-item tips-panel-obsidian">
        <div class="bento-header-obsidian">
          <div class="b-title">
            <el-icon><magic-stick /></el-icon>
            <span>智能管理贴士 // AI HINTS</span>
          </div>
        </div>
        <div class="tips-flow">
          <div class="tip-card">
            <span class="t-index">01</span>
            <div class="t-text">
              <strong>档案完整度</strong>
              <p>系统检测到有 3 位员工未上传电子档案，建议及时补全以满足合规性。</p>
            </div>
          </div>
          <div class="tip-card">
            <span class="t-index">02</span>
            <div class="t-text">
              <strong>考勤异常</strong>
              <p>研发部门本周出现 2 次未打卡记录，请关注审批流进度。</p>
            </div>
          </div>
        </div>
        <div class="tips-bg-glow"><opportunity /></div>
      </div>
    </div>
  </div>
</template>

<script setup name="EmployeeDashboard">
import { ref, computed, onMounted, onBeforeUnmount, nextTick } from 'vue'
import * as echarts from 'echarts'
import { User, CircleCheck, Timer, Money, TrendCharts, PieChart, Histogram, MagicStick, Opportunity } from '@element-plus/icons-vue'
import { getDashboardOverview } from '@/api/employee/dashboard'

const props = defineProps({
  embedded: { type: Boolean, default: false }
})

const loading = ref(false)
const queryMonth = ref(new Date().toISOString().slice(0, 7))
const trendRef = ref()
const salaryRef = ref()
const attendanceRef = ref()
const dashboardData = ref({
  stats: {},
  employeeTrend: [],
  salaryDistribution: [],
  deptAttendanceRate: []
})

let trendChart = null
let salaryChart = null
let attendanceChart = null

const statCards = computed(() => [
  { label: '员工总数', value: dashboardData.value.stats?.totalEmployees || 0, hint: '档案库全量统计' },
  { label: '在职人数', value: dashboardData.value.stats?.activeEmployees || 0, hint: '当前服务中节点' },
  { label: '待审请假', value: dashboardData.value.stats?.pendingLeaves || 0, hint: '需优先处理事项' },
  { label: '本月实发合计', value: `¥${Number(dashboardData.value.stats?.salaryTotal || 0).toLocaleString()}`, hint: `统计周期 ${queryMonth.value}` }
])

function getData() {
  loading.value = true
  getDashboardOverview({ month: queryMonth.value }).then((res) => {
    // 关键修复：直接从响应对象获取字段，而不是 res.data
    dashboardData.value = {
      stats: res.stats || {},
      employeeTrend: res.employeeTrend || [],
      salaryDistribution: res.salaryDistribution || [],
      deptAttendanceRate: res.deptAttendanceRate || []
    }
    nextTick(() => renderCharts())
  }).finally(() => {
    loading.value = false
  })
}

function renderCharts() {
  // 1. 趋势图 (Electric Line)
  if (trendRef.value) {
    trendChart = trendChart || echarts.init(trendRef.value)
    trendChart.setOption({
      grid: { left: 40, right: 20, top: 30, bottom: 40 },
      tooltip: { trigger: 'axis', backgroundColor: '#18181b', borderColor: '#27272a', textStyle: { color: '#fff' } },
      xAxis: {
        type: 'category',
        data: (dashboardData.value.employeeTrend || []).map(item => item.month),
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: '#71717a' },
        axisTick: { show: false }
      },
      yAxis: { 
        type: 'value',
        splitLine: { lineStyle: { type: 'dashed', color: 'rgba(255,255,255,0.05)' } },
        axisLabel: { color: '#71717a' }
      },
      series: [{
        type: 'line',
        smooth: 0.4,
        data: (dashboardData.value.employeeTrend || []).map(item => item.count),
        symbol: 'circle', symbolSize: 10,
        itemStyle: { color: '#3b82f6', borderWidth: 3, borderColor: '#fff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.2)' },
            { offset: 1, color: 'transparent' }
          ])
        },
        lineStyle: { width: 4, color: '#3b82f6' }
      }]
    }, true)
  }

  // 2. 薪资分布 (Cyber Donut)
  if (salaryRef.value) {
    salaryChart = salaryChart || echarts.init(salaryRef.value)
    const hasData = dashboardData.value.salaryDistribution.length > 0
    salaryChart.setOption({
      color: ['#3b82f6', '#8b5cf6', '#22c55e', '#f59e0b', '#ef4444'],
      series: [{
        type: 'pie',
        radius: ['65%', '85%'],
        itemStyle: { borderRadius: 10, borderColor: '#18181b', borderWidth: 4 },
        label: { show: false },
        data: hasData 
          ? dashboardData.value.salaryDistribution.map(item => ({ name: item.range, value: item.count }))
          : [{ value: 1, name: '等待录入', itemStyle: { color: 'rgba(255,255,255,0.05)' } }]
      }]
    }, true)
  }

  // 3. 考勤率 (Glowing Bar)
  if (attendanceRef.value) {
    attendanceChart = attendanceChart || echarts.init(attendanceRef.value)
    attendanceChart.setOption({
      grid: { left: 45, right: 20, top: 20, bottom: 60 },
      xAxis: {
        type: 'category',
        data: (dashboardData.value.deptAttendanceRate || []).map(item => item.deptName),
        axisLabel: { color: '#71717a', rotate: 25 },
        axisLine: { show: false }, axisTick: { show: false }
      },
      yAxis: { 
        type: 'value', max: 100,
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } },
        axisLabel: { color: '#71717a', formatter: '{value}%' }
      },
      series: [{
        type: 'bar',
        barWidth: 18,
        itemStyle: {
          borderRadius: [6, 6, 0, 0],
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#3b82f6' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.1)' }
          ])
        },
        data: (dashboardData.value.deptAttendanceRate || []).map(item => item.rate)
      }]
    }, true)
  }
}

function handleResize() {
  trendChart?.resize(); salaryChart?.resize(); attendanceChart?.resize();
}

onMounted(() => {
  getData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose(); salaryChart?.dispose(); attendanceChart?.dispose();
})
</script>

<style scoped lang="scss">
.obsidian-admin-dashboard {
  position: relative;
  padding: 24px;
  background-color: #0f172a; /* 升级为深靛蓝，比纯黑更亮更有活力 */
  min-height: calc(100vh - 84px);
  color: #fff;
  font-family: 'Inter', -apple-system, sans-serif;
  overflow-x: hidden;
}

.nebula-overlay {
  position: absolute; inset: 0; pointer-events: none;
  background: 
    radial-gradient(circle at 10% 10%, rgba(59, 130, 246, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 90% 90%, rgba(139, 92, 246, 0.15) 0%, transparent 50%),
    radial-gradient(circle at 50% 50%, rgba(16, 185, 129, 0.05) 0%, transparent 60%);
}

.dashboard-header-obsidian {
  display: flex; justify-content: space-between; align-items: flex-end;
  margin-bottom: 32px;
  position: relative; z-index: 2;
}

.obsidian-title {
  margin: 0 0 8px; font-size: 32px; font-weight: 900; letter-spacing: -1.5px;
  span { color: #38bdf8; text-shadow: 0 0 30px rgba(56, 189, 248, 0.4); }
}
.obsidian-subtitle { margin: 0; color: #94a3b8; font-size: 12px; font-weight: 800; letter-spacing: 1px; text-transform: uppercase; }

.obsidian-date-picker :deep(.el-input__wrapper) {
  background: rgba(30, 41, 59, 0.7) !important; border: 1px solid rgba(255,255,255,0.1) !important;
  box-shadow: none !important; border-radius: 10px; backdrop-filter: blur(10px);
  .el-input__inner { color: #fff; font-weight: 700; }
}

/* KPI Cards */
.kpi-grid-obsidian {
  display: grid; grid-template-columns: repeat(4, 1fr); gap: 20px; margin-bottom: 32px;
  position: relative; z-index: 2;
}

.kpi-card-obsidian {
  position: relative; 
  background: rgba(30, 41, 59, 0.6); /* 稍微变亮的卡片底色 */
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px; padding: 24px; overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);

  &:hover {
    border-color: rgba(56, 189, 248, 0.4); transform: translateY(-4px);
    background: rgba(30, 41, 59, 0.8);
    .kpi-glow { opacity: 0.15; }
  }
}

.kpi-head { display: flex; justify-content: space-between; margin-bottom: 16px; }
.kpi-label { font-size: 11px; font-weight: 800; color: #71717a; letter-spacing: 1px; text-transform: uppercase; }
.kpi-icon-box { color: #3b82f6; font-size: 20px; }

.kpi-value { font-size: 32px; font-weight: 900; color: #fff; letter-spacing: -1px; }

.kpi-foot { display: flex; justify-content: space-between; align-items: center; margin-top: 16px; }
.kpi-hint { color: #52525b; font-size: 11px; font-weight: 600; }

.kpi-status {
  display: flex; align-items: center; gap: 6px; font-size: 10px; font-weight: 800; color: #52525b;
  &.is-active { color: #22c55e; .pulse-dot { background: #22c55e; box-shadow: 0 0 10px #22c55e; } }
}
.pulse-dot { width: 6px; height: 6px; background: #52525b; border-radius: 50%; }

.kpi-glow {
  position: absolute; inset: 0; background: radial-gradient(circle at center, #3b82f6 0%, transparent 70%);
  opacity: 0; transition: opacity 0.3s; pointer-events: none;
}

/* Bento Grid */
.bento-layout-obsidian {
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px;
}

.bento-item {
  background: #18181b; border: 1px solid rgba(255,255,255,0.08);
  border-radius: 24px; padding: 24px;
}

.span-2 { grid-column: span 2; }

.bento-header-obsidian { margin-bottom: 24px; }
.b-title {
  display: flex; align-items: center; gap: 10px; font-size: 13px; font-weight: 800; color: #fff;
  letter-spacing: 0.5px;
  .el-icon { color: #3b82f6; }
}

.chart-box { width: 100%; height: 280px; }

/* Tips Panel */
.tips-panel-obsidian {
  position: relative; background: linear-gradient(180deg, #1e1e22 0%, #0c0c0e 100%);
  overflow: hidden;
}
.tips-flow { display: flex; flex-direction: column; gap: 16px; position: relative; z-index: 2; }
.tip-card {
  display: flex; gap: 16px; padding: 16px; background: rgba(255,255,255,0.02);
  border-radius: 16px; border: 1px solid rgba(255,255,255,0.05);
}
.t-index { font-size: 20px; font-weight: 900; color: rgba(59, 130, 246, 0.2); }
.t-text {
  strong { display: block; color: #fff; font-size: 14px; margin-bottom: 4px; }
  p { margin: 0; font-size: 12px; color: #71717a; line-height: 1.5; }
}
.tips-bg-glow {
  position: absolute; bottom: -20px; right: -20px; font-size: 100px;
  color: rgba(59, 130, 246, 0.03); transform: rotate(-15deg);
}

@media (max-width: 1200px) {
  .kpi-grid-obsidian { grid-template-columns: repeat(2, 1fr); }
  .bento-layout-obsidian { grid-template-columns: repeat(2, 1fr); }
}
</style>
