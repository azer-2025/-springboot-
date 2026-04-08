<template>
  <div v-loading="loading" class="obsidian-dashboard salary-view">
    <!-- Header Section -->
    <div class="obsidian-row header-row">
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">财务 // 薪酬中心</div>
          <h1 class="title-obsidian">薪酬<span class="user-highlight">中心</span></h1>
          <p class="desc-obsidian">透明化的薪资明细，实时跟踪您的劳动所得与绩效激励。资产统计已同步至最新节点。</p>
          <div class="hero-actions-obsidian">
            <button class="btn-obsidian-primary" @click="loadData">同步最新账单</button>
            <button class="btn-obsidian-secondary" :loading="exportLoading" @click="handleExport">导出月度报告</button>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="status-matrix">
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>累计所得</span>
            <el-icon><money /></el-icon>
          </div>
          <div class="mini-body">
            <span class="symbol">¥</span>
            <strong>{{ formatMoney(totalEarned).replace('¥', '') }}</strong>
          </div>
          <div class="mini-footer success">终身收益总和</div>
        </div>
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>最近结算</span>
            <el-icon><calendar /></el-icon>
          </div>
          <div class="mini-body">
            <span class="symbol">¥</span>
            <strong>{{ formatMoney(lastMonthSalary).replace('¥', '') }}</strong>
          </div>
          <div class="mini-footer blue">发放日期: {{ latestIssueTime || '--' }}</div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="obsidian-row">
      <div class="obsidian-card main-content-card">
        <div class="tab-header-obsidian">
          <h3>薪资流水明细 // 交易日志</h3>
          <div class="chart-legend-obsidian">
            <span class="l-dot"></span> 统计周期: {{ latestMonth || '--' }}
          </div>
        </div>
        
        <div class="table-wrapper">
          <el-table :data="displayRows" :row-class-name="salaryRowClassName" class="obsidian-table">
            <el-table-column prop="salaryMonth" label="月份" width="120">
              <template #default="{ row }">
                <span class="mono-text">{{ row.salaryMonth }}</span>
              </template>
            </el-table-column>
            <el-table-column label="基础工资" min-width="120">
              <template #default="{ row }">{{ formatMoney(row.baseSalary) }}</template>
            </el-table-column>
            <el-table-column label="绩效工资" min-width="120">
              <template #default="{ row }">{{ formatMoney(row.performanceSalary) }}</template>
            </el-table-column>
            <el-table-column label="补贴" min-width="100">
              <template #default="{ row }">{{ formatMoney(row.allowance) }}</template>
            </el-table-column>
            <el-table-column label="扣款" min-width="100">
              <template #default="{ row }">
                <span class="deduction-value">{{ row.deduction > 0 ? '-' : '' }}{{ formatMoney(row.deduction) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="实发金额" min-width="140">
              <template #default="{ row }">
                <strong class="actual-value">{{ formatMoney(row.actualSalary) }}</strong>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template #default="{ row }">
                <StatusTag :map="salaryStatusMap" :value="row.status" />
              </template>
            </el-table-column>
            <el-table-column label="发放日期" min-width="140" align="right">
              <template #default="{ row }">
                <span class="issue-date">{{ formatDate(row.issueDate, false) || '--' }}</span>
              </template>
            </el-table-column>
          </el-table>

          <div class="obsidian-pager">
            <el-pagination
              v-if="!focusMonth"
              small
              layout="prev, pager, next"
              :total="total"
              :page-size="query.pageSize"
              :current-page="query.pageNum"
              @current-change="handlePageChange"
            />
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getSalaryList } from '@/api/portal'
import { salaryStatusMap } from '@/constants/dicts'
import { formatDate, formatMoney } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'
import { Money, Calendar } from '@element-plus/icons-vue'

const route = useRoute()
const loading = ref(false)
const exportLoading = ref(false)
const rows = ref([])
const total = ref(0)
const focusMonth = ref('')
const salaryFocusActive = ref(false)
let salaryFocusTimer

const query = reactive({
  pageNum: 1,
  pageSize: 10
})

const displayRows = computed(() =>
  focusMonth.value ? rows.value.filter((item) => item.salaryMonth === focusMonth.value) : rows.value
)

const totalEarned = computed(() => {
  return rows.value.reduce((acc, row) => acc + (row.actualSalary || 0), 0)
})

const lastMonthSalary = computed(() => {
  return rows.value[0]?.actualSalary || 0
})

const latestMonth = computed(() => {
  return rows.value[0]?.salaryMonth
})

const latestIssueTime = computed(() => {
  return formatDate(rows.value[0]?.issueDate, false)
})

async function loadData() {
  loading.value = true
  try {
    const res = await getSalaryList(query)
    rows.value = res.rows || []
    total.value = res.total || 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(page) {
  query.pageNum = page
  loadData()
}

function handleExport() {
  if (rows.value.length === 0) {
    ElMessage.warning('当前无账单数据可导出')
    return
  }
  exportLoading.value = true
  
  try {
    // 构造 CSV 内容
    const header = ['月份', '基础工资', '绩效工资', '补贴', '扣款', '实发金额', '发放日期']
    const csvRows = [
      header.join(','),
      ...rows.value.map(row => [
        row.salaryMonth,
        row.baseSalary,
        row.performanceSalary,
        row.allowance,
        row.deduction,
        row.actualSalary,
        formatDate(row.issueDate, false) || '--'
      ].join(','))
    ]
    const csvString = csvRows.join('\n')

    // 加上 BOM 头防止 Excel 打开中文乱码
    const blob = new Blob(['\ufeff' + csvString], { type: 'text/csv;charset=utf-8;' })
    const link = document.createElement('a')
    const url = URL.createObjectURL(blob)
    
    link.setAttribute('href', url)
    link.setAttribute('download', `薪资报告_${new Date().getTime()}.csv`)
    link.style.visibility = 'hidden'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    
    ElMessage.success('月度报告导出成功')
  } catch (error) {
    console.error(error)
    ElMessage.error('导出失败，请重试')
  } finally {
    exportLoading.value = false
  }
}

function salaryRowClassName({ row }) {
  return focusMonth.value && salaryFocusActive.value && row.salaryMonth === focusMonth.value ? 'is-focused-row' : ''
}

function applyRouteQuery() {
  focusMonth.value = typeof route.query.focusMonth === 'string' ? route.query.focusMonth : ''
  query.pageNum = 1
  query.pageSize = focusMonth.value ? 24 : 10
}

async function triggerSalaryFocus() {
  if (!focusMonth.value) {
    salaryFocusActive.value = false
    return
  }
  salaryFocusActive.value = true
  await nextTick()
  const el = document.querySelector('.main-content-card')
  el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  clearTimeout(salaryFocusTimer)
  salaryFocusTimer = window.setTimeout(() => {
    salaryFocusActive.value = false
  }, 3000)
}

onMounted(async () => {
  applyRouteQuery()
  await loadData()
  await triggerSalaryFocus()
})

watch(
  () => route.query,
  async () => {
    applyRouteQuery()
    await loadData()
    await triggerSalaryFocus()
  }
)

onBeforeUnmount(() => {
  clearTimeout(salaryFocusTimer)
})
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

/* --- 通用卡片 --- */
.obsidian-card {
  background: #18181b;
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 32px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.obsidian-card:hover { border-color: rgba(255, 255, 255, 0.2); }

/* --- Header --- */
.header-row { height: 320px; }
.welcome-card { flex: 2; display: flex; align-items: center; background: linear-gradient(135deg, #18181b 0%, #09090b 100%); }
.glow-effect {
  position: absolute; top: -50%; left: -50%; width: 200%; height: 200%;
  background: radial-gradient(circle at center, rgba(34, 197, 94, 0.05) 0%, transparent 50%);
  pointer-events: none;
}
.kicker-obsidian { font-size: 10px; font-weight: 800; color: #22c55e; letter-spacing: 2px; margin-bottom: 16px; }
.title-obsidian { font-size: 48px; font-weight: 900; line-height: 1.1; letter-spacing: -2px; margin: 0 0 20px; color: #fff; }
.user-highlight { color: #22c55e; text-shadow: 0 0 20px rgba(34, 197, 94, 0.3); }
.desc-obsidian { font-size: 15px; color: #71717a; max-width: 460px; line-height: 1.6; margin-bottom: 32px; }

.btn-obsidian-primary {
  background: #fff; color: #000; border: none; padding: 12px 28px; border-radius: 10px;
  font-weight: 700; font-size: 14px; cursor: pointer; margin-right: 12px; transition: all 0.2s;
}
.btn-obsidian-primary:hover { background: #e4e4e7; transform: translateY(-1px); }

.btn-obsidian-secondary {
  background: rgba(255,255,255,0.05); color: #fff; border: 1px solid rgba(255,255,255,0.1); 
  padding: 12px 28px; border-radius: 10px; font-weight: 700; font-size: 14px; cursor: pointer; transition: all 0.2s;
}
.btn-obsidian-secondary:hover { background: rgba(255,255,255,0.1); border-color: rgba(255,255,255,0.2); }

/* --- Stats --- */
.status-matrix { flex: 1; display: flex; flex-direction: column; gap: 24px; }
.mini-stat { flex: 1; padding: 24px; display: flex; flex-direction: column; justify-content: space-between; }
.mini-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 800; color: #71717a; letter-spacing: 1px; }
.mini-body { display: flex; align-items: baseline; gap: 4px; color: #fff; }
.mini-body .symbol { font-size: 16px; font-weight: 700; color: #71717a; }
.mini-body strong { font-size: 32px; font-weight: 900; letter-spacing: -1px; }
.mini-footer { font-size: 11px; font-weight: 700; }
.mini-footer.success { color: #22c55e; }
.mini-footer.blue { color: #3b82f6; }

/* --- Table Area --- */
.main-content-card { flex: 1; }
.tab-header-obsidian { display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px; }
.tab-header-obsidian h3 { font-size: 14px; font-weight: 800; color: #fff; margin: 0; letter-spacing: 0.5px; }
.chart-legend-obsidian { font-size: 11px; color: #71717a; font-weight: 700; }
.l-dot { display: inline-block; width: 8px; height: 8px; background: #22c55e; border-radius: 50%; margin-right: 6px; }

.obsidian-table { background: transparent !important; --el-table-border-color: rgba(255,255,255,0.05); }
:deep(.el-table) { background: transparent !important; color: #a1a1aa; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table th.el-table__cell) { background: transparent !important; color: #71717a; font-weight: 800; font-size: 11px; text-transform: uppercase; letter-spacing: 1px; border-bottom: 1px solid rgba(255,255,255,0.05) !important; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.02) !important; padding: 16px 0; }
:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) { background: rgba(255,255,255,0.02) !important; }

.mono-text { font-family: 'JetBrains Mono', monospace; font-weight: 700; color: #fff; }
.actual-value { color: #22c55e; font-weight: 800; font-size: 15px; }
.deduction-value { color: #ef4444; font-weight: 500; }
.issue-date { color: #71717a; font-size: 13px; font-weight: 600; }

.obsidian-pager { margin-top: 32px; display: flex; justify-content: center; }
:deep(.el-pagination button) { background: transparent !important; color: #71717a !important; }
:deep(.el-pagination .el-pager li) { background: transparent !important; color: #71717a !important; font-weight: 700; }
:deep(.el-pagination .el-pager li.is-active) { color: #fff !important; }

.is-focused-row { background: rgba(34, 197, 94, 0.05) !important; }

@media (max-width: 1200px) {
  .obsidian-row { flex-direction: column; }
  .header-row { height: auto; }
}
</style>
