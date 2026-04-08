<template>
  <div v-loading="loading" class="obsidian-dashboard attendance-view">
    <!-- Header Section -->
    <div class="obsidian-row header-row">
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">终端 // 考勤控制</div>
          <h1 class="title-obsidian">考勤<span class="user-highlight">工作台</span></h1>
          <p class="desc-obsidian">实时监控您的考勤状态与请假申请。系统当前状态：运行中。</p>
          <div class="hero-actions-obsidian">
            <button 
              class="btn-obsidian-primary" 
              :disabled="Boolean(todayAttendance?.checkInTime)" 
              @click="handleCheckIn"
            >
              执行接入签到
            </button>
            <button 
              class="btn-obsidian-secondary" 
              :disabled="!todayAttendance?.checkInTime || Boolean(todayAttendance?.checkOutTime)" 
              @click="handleCheckOut"
            >
              执行下班签退
            </button>
            <button
              class="btn-obsidian-secondary leave-entry-btn"
              @click="openLeaveDialog"
            >
              提交请假申请
            </button>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="status-matrix">
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>本月迟到</span>
            <el-icon><Timer /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ lateCount }}</strong>
            <span class="unit">次</span>
          </div>
          <div class="mini-footer" :class="lateCount > 0 ? 'warning' : 'success'">
            准勤率: {{ attendanceRate }}%
          </div>
        </div>
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>剩余年假</span>
            <el-icon><Calendar /></el-icon>
          </div>
          <div class="mini-body">
            <strong>5.5</strong>
            <span class="unit">天</span>
          </div>
          <div class="mini-footer blue">年度余额</div>
        </div>
      </div>
    </div>

    <!-- Main Content Bento -->
    <div class="obsidian-row bento-row">
      <!-- Today's Detail -->
      <div class="obsidian-card info-bento">
        <h3 class="bento-title">今日规程</h3>
        <div class="bento-list">
          <div class="bento-item">
            <div class="b-icon bg-blue"><el-icon><Clock /></el-icon></div>
            <div class="b-content">
              <label>签到时间</label>
              <span>{{ formatDate(todayAttendance?.checkInTime, true) || '等待中...' }}</span>
            </div>
          </div>
          <div class="bento-item">
            <div class="b-icon bg-purple"><el-icon><AlarmClock /></el-icon></div>
            <div class="b-content">
              <label>签退时间</label>
              <span>{{ formatDate(todayAttendance?.checkOutTime, true) || '处理中...' }}</span>
            </div>
          </div>
          <div class="bento-item">
            <div class="b-icon bg-green"><el-icon><Check /></el-icon></div>
            <div class="b-content">
              <label>今日工时</label>
              <span class="status-active">{{ todayAttendance?.workHours || 0 }} 小时已记录</span>
            </div>
          </div>
        </div>
      </div>


      <!-- Content Area with Tabs -->
      <div class="obsidian-card main-content-card">
        <el-tabs v-model="activeTab" class="obsidian-tabs">
          <el-tab-pane label="考勤流水" name="attendance">
            <div class="table-wrapper">
              <el-table :data="attendanceDisplayRows" :row-class-name="attendanceRowClassName" class="obsidian-table">
                <el-table-column prop="attendanceDate" label="日期" width="120" />
                <el-table-column label="签到时间" min-width="160">
                  <template #default="{ row }">
                    <span class="mono-text">{{ formatDate(row.checkInTime, true) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="签退时间" min-width="160">
                  <template #default="{ row }">
                    <span class="mono-text">{{ formatDate(row.checkOutTime, true) }}</span>
                  </template>
                </el-table-column>
                <el-table-column label="工时" width="100">
                  <template #default="{ row }">
                    <span class="hours-tag">{{ row.workHours || 0 }}h</span>
                  </template>
                </el-table-column>
                <el-table-column label="状态" width="120" align="right">
                  <template #default="{ row }">
                    <StatusTag :map="attendanceStatusMap" :value="row.status" />
                  </template>
                </el-table-column>
              </el-table>
              <div class="obsidian-pager">
                <el-pagination
                  v-if="!highlightAttendanceDate"
                  small
                  layout="prev, pager, next"
                  :total="attendanceTotal"
                  :page-size="attendanceQuery.pageSize"
                  :current-page="attendanceQuery.pageNum"
                  @current-change="handleAttendancePageChange"
                />
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="请假申请" name="leave">
            <div class="tab-header-obsidian">
              <h3>申请列表</h3>
              <button class="btn-obsidian-secondary small" @click="openLeaveDialog">提交申请</button>
            </div>
            <div class="table-wrapper">
              <el-table :data="leaveRows" class="obsidian-table">
                <el-table-column label="类别" width="100">
                  <template #default="{ row }">
                    {{ leaveTypeOptions.find(opt => opt.value === String(row.leaveType))?.label || row.leaveTypeName || '其他' }}
                  </template>
                </el-table-column>
                <el-table-column label="时间周期" min-width="200">
                  <template #default="{ row }">
                    <div class="range-cell">
                      <span>{{ row.beginTime || row.startDate }}</span>
                      <el-icon class="arrow"><Right /></el-icon>
                      <span>{{ row.endTime || row.endDate }}</span>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="days" label="天数" width="80" />
                <el-table-column prop="reason" label="原因" show-overflow-tooltip />
                <el-table-column label="状态" width="100" align="right">
                  <template #default="{ row }">
                    <StatusTag :map="leaveStatusMap" :value="row.status" />
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="100" align="right">
                  <template #default="{ row }">
                    <button v-if="row.status === '0'" class="btn-action-danger" @click="handleCancelLeave(row)">
                      撤销
                    </button>
                  </template>
                </el-table-column>

              </el-table>
              <div class="obsidian-pager">
                <el-pagination
                  small
                  layout="prev, pager, next"
                  :total="leaveTotal"
                  :page-size="leaveQuery.pageSize"
                  :current-page="leaveQuery.pageNum"
                  @current-change="handleLeavePageChange"
                />
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- Leave Application Dialog -->
    <el-dialog 
      v-model="leaveDialogVisible" 
      title="新建请假申请 // 新请求" 
      width="520px"
      class="obsidian-dialog"
      align-center
    >
      <el-form :model="leaveForm" label-position="top" class="obsidian-form">
        <div class="form-row">
          <el-form-item label="类别" class="flex-1">
            <el-select v-model="leaveForm.leaveType" class="obsidian-input obsidian-select" popper-class="obsidian-popper">
              <el-option v-for="item in leaveTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="时长 (天)" class="flex-1">
            <el-input-number 
              v-model="leaveForm.days" 
              :min="0.5" 
              :step="0.5" 
              controls-position="right" 
              class="obsidian-input-number" 
            />
          </el-form-item>
        </div>
        <div class="form-row">
          <el-form-item label="起始日期" class="flex-1">
            <el-date-picker 
              v-model="leaveForm.startDate" 
              type="date" 
              value-format="YYYY-MM-DD" 
              class="obsidian-input" 
              placeholder="选择日期"
            />
          </el-form-item>
          <el-form-item label="截止日期" class="flex-1">
            <el-date-picker 
              v-model="leaveForm.endDate" 
              type="date" 
              value-format="YYYY-MM-DD" 
              class="obsidian-input" 
              placeholder="选择日期"
            />
          </el-form-item>
        </div>
        <el-form-item label="事由说明">
          <el-input 
            v-model="leaveForm.reason" 
            type="textarea" 
            :rows="4" 
            placeholder="请简述请假原因，以便快速审批..." 
            class="obsidian-input" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer-obsidian">
          <button @click="leaveDialogVisible = false" class="btn-obsidian-secondary">取消</button>
          <button @click="submitLeave" class="btn-obsidian-primary">确认并提交请求</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'
import {
  cancelLeave,
  checkIn,
  checkOut,
  createLeave,
  getAttendanceList,
  getLeaveList,
  getTodayAttendance
} from '@/api/portal'
import { attendanceStatusMap, leaveStatusMap, leaveTypeOptions } from '@/constants/dicts'
import { formatDate } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'
import { Timer, Calendar, Clock, AlarmClock, Right, Check } from '@element-plus/icons-vue'

const route = useRoute()
const loading = ref(false)
const activeTab = ref('attendance')
const todayAttendance = ref(null)
const attendanceRows = ref([])
const attendanceTotal = ref(0)
const leaveRows = ref([])
const leaveTotal = ref(0)
const leaveDialogVisible = ref(false)
const highlightAttendanceDate = ref('')
const attendanceFocusActive = ref(false)
let attendanceFocusTimer

const attendanceQuery = reactive({
  pageNum: 1,
  pageSize: 10
})

const leaveQuery = reactive({
  pageNum: 1,
  pageSize: 10
})

const leaveForm = reactive({
  leaveType: '1',
  startDate: '',
  endDate: '',
  days: 1,
  reason: ''
})

const lateCount = computed(() => {
  return attendanceRows.value.filter(r => String(r.status) === '1').length
})

const attendanceRate = computed(() => {
  if (attendanceRows.value.length === 0) return '100'
  // 正常(0) + 请假(4) 视为准勤， 迟到(1)/早退(2)/缺卡(3) 视为非准勤
  const onTime = attendanceRows.value.filter(r => ['0', '4'].includes(String(r.status))).length
  return ((onTime / attendanceRows.value.length) * 100).toFixed(0)
})

const attendanceDisplayRows = computed(() =>
  highlightAttendanceDate.value
    ? attendanceRows.value.filter((item) => item.attendanceDate === highlightAttendanceDate.value)
    : attendanceRows.value
)

async function loadTodayAttendance() {
  const res = await getTodayAttendance()
  todayAttendance.value = res.data || null
}

async function loadAttendanceList() {
  const res = await getAttendanceList(attendanceQuery)
  attendanceRows.value = res.rows || []
  attendanceTotal.value = res.total || 0
}

async function loadLeaveList() {
  const res = await getLeaveList(leaveQuery)
  leaveRows.value = (res.rows || []).map((item) => ({
    ...item,
    startDate: item.startDate || item.startTime,
    endDate: item.endDate || item.endTime,
    days: item.days || item.leaveDays
  }))
  leaveTotal.value = res.total || 0
}

async function handleCheckIn() {
  await checkIn()
  ElMessage.success('签到成功')
  await Promise.all([loadTodayAttendance(), loadAttendanceList()])
}

async function handleCheckOut() {
  await checkOut()
  ElMessage.success('签退成功')
  await Promise.all([loadTodayAttendance(), loadAttendanceList()])
}

async function submitLeave() {
  if (!leaveForm.startDate || !leaveForm.endDate) {
    ElMessage.warning('请选择完整的请假日期')
    return
  }
  if (leaveForm.endDate < leaveForm.startDate) {
    ElMessage.warning('结束日期不能早于开始日期')
    return
  }
  if (!leaveForm.reason.trim()) {
    ElMessage.warning('请填写请假原因')
    return
  }
  // 构建符合后端的载荷
  const payload = {
    leaveType: leaveForm.leaveType,
    startTime: `${leaveForm.startDate} 09:00:00`,
    endTime: `${leaveForm.endDate} 18:00:00`,
    leaveDays: leaveForm.days,
    reason: leaveForm.reason
  }
  await createLeave(payload)
  activeTab.value = 'leave'
  leaveDialogVisible.value = false
  resetLeaveForm()
  ElMessage.success('请假申请已提交')
  await loadLeaveList()
}

function resetLeaveForm() {
  leaveForm.leaveType = '1'
  leaveForm.startDate = ''
  leaveForm.endDate = ''
  leaveForm.days = 1
  leaveForm.reason = ''
}

function openLeaveDialog() {
  resetLeaveForm()
  activeTab.value = 'leave'
  leaveDialogVisible.value = true
}

async function handleCancelLeave(row) {
  await ElMessageBox.confirm(`确认撤销 ${row.leaveTypeName || '该条'} 请假申请吗？`, '提示', {
    type: 'warning'
  })
  await cancelLeave(row.leaveId)
  ElMessage.success('请假申请已撤销')
  await loadLeaveList()
}

function handleAttendancePageChange(page) {
  attendanceQuery.pageNum = page
  loadAttendanceList()
}

function handleLeavePageChange(page) {
  leaveQuery.pageNum = page
  loadLeaveList()
}

function attendanceRowClassName({ row }) {
  return highlightAttendanceDate.value && attendanceFocusActive.value && row.attendanceDate === highlightAttendanceDate.value ? 'is-focused-row' : ''
}

function applyRouteQuery() {
  activeTab.value = route.query.tab === 'leave' ? 'leave' : 'attendance'
  highlightAttendanceDate.value = typeof route.query.focusDate === 'string' ? route.query.focusDate : ''
  attendanceQuery.pageNum = 1
  attendanceQuery.pageSize = highlightAttendanceDate.value ? 31 : 10
}

async function triggerAttendanceFocus() {
  if (!highlightAttendanceDate.value) {
    attendanceFocusActive.value = false
    return
  }
  attendanceFocusActive.value = true
  await nextTick()
  const el = document.querySelector('.main-content-card')
  el?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  clearTimeout(attendanceFocusTimer)
  attendanceFocusTimer = window.setTimeout(() => {
    attendanceFocusActive.value = false
  }, 3000)
}

watch(
  () => [leaveForm.startDate, leaveForm.endDate],
  ([startDate, endDate]) => {
    if (!startDate || !endDate || endDate < startDate) {
      return
    }
    const start = new Date(startDate)
    const end = new Date(endDate)
    const days = Math.floor((end - start) / (24 * 60 * 60 * 1000)) + 1
    leaveForm.days = days
  }
)

onMounted(async () => {
  loading.value = true
  applyRouteQuery()
  await Promise.all([loadTodayAttendance(), loadAttendanceList(), loadLeaveList()])
  await triggerAttendanceFocus()
  loading.value = false
})

watch(
  () => route.query,
  async () => {
    applyRouteQuery()
    await Promise.all([loadAttendanceList(), loadLeaveList()])
    await triggerAttendanceFocus()
  }
)

onBeforeUnmount(() => {
  clearTimeout(attendanceFocusTimer)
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
  background: radial-gradient(circle at center, rgba(59, 130, 246, 0.05) 0%, transparent 50%);
  pointer-events: none;
}
.kicker-obsidian { font-size: 10px; font-weight: 800; color: #3b82f6; letter-spacing: 2px; margin-bottom: 16px; }
.title-obsidian { font-size: 48px; font-weight: 900; line-height: 1.1; letter-spacing: -2px; margin: 0 0 20px; color: #fff; }
.user-highlight { color: #3b82f6; text-shadow: 0 0 20px rgba(59, 130, 246, 0.3); }
.desc-obsidian { font-size: 15px; color: #71717a; max-width: 460px; line-height: 1.6; margin-bottom: 32px; }

.btn-obsidian-primary {
  background: #fff; color: #000; border: none; padding: 12px 28px; border-radius: 10px;
  font-weight: 700; font-size: 14px; cursor: pointer; margin-right: 12px; transition: all 0.2s;
}
.btn-obsidian-primary:disabled { background: #27272a; color: #71717a; cursor: not-allowed; }

.btn-obsidian-secondary {
  background: rgba(255,255,255,0.05); color: #fff; border: 1px solid rgba(255,255,255,0.1); 
  padding: 12px 28px; border-radius: 10px; font-weight: 700; font-size: 14px; cursor: pointer; transition: all 0.2s;
}
.btn-obsidian-secondary:disabled { color: #3f3f46; border-color: rgba(255,255,255,0.02); cursor: not-allowed; }
.btn-obsidian-secondary.small { padding: 8px 16px; font-size: 12px; }
.leave-entry-btn { margin-left: 12px; }

/* --- Stats --- */
.status-matrix { flex: 1; display: flex; flex-direction: column; gap: 24px; }
.mini-stat { flex: 1; padding: 24px; display: flex; flex-direction: column; justify-content: space-between; }
.mini-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 800; color: #71717a; letter-spacing: 1px; }
.mini-body { display: flex; align-items: baseline; gap: 4px; color: #fff; }
.mini-body strong { font-size: 32px; font-weight: 900; letter-spacing: -1px; }
.mini-footer { font-size: 11px; font-weight: 700; }
.mini-footer.success { color: #22c55e; }
.mini-footer.blue { color: #3b82f6; }

/* --- Bento --- */
.bento-row { height: auto; min-height: 500px; }
.info-bento { flex: 1; height: fit-content; }
.main-content-card { flex: 2.5; }

.bento-title { font-size: 14px; font-weight: 800; color: #fff; margin: 0 0 24px; letter-spacing: 0.5px; }
.bento-list { display: flex; flex-direction: column; gap: 20px; }
.bento-item { display: flex; align-items: center; gap: 16px; }
.b-icon { width: 40px; height: 40px; border-radius: 10px; display: flex; align-items: center; justify-content: center; font-size: 18px; }
.bg-blue { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.bg-purple { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }
.bg-green { background: rgba(34, 197, 94, 0.1); color: #22c55e; }
.b-content label { font-size: 10px; font-weight: 700; color: #71717a; display: block; text-transform: uppercase; }
.b-content span { font-size: 14px; font-weight: 600; color: #fff; }
.status-active { color: #22c55e !important; text-shadow: 0 0 10px rgba(34, 197, 94, 0.3); }

/* --- Tabs & Tables --- */
.obsidian-tabs :deep(.el-tabs__header) { margin-bottom: 24px; border-bottom: 1px solid rgba(255,255,255,0.05); }
.obsidian-tabs :deep(.el-tabs__item) { color: #71717a; font-weight: 700; font-size: 14px; }
.obsidian-tabs :deep(.el-tabs__item.is-active) { color: #fff; }
.obsidian-tabs :deep(.el-tabs__active-bar) { background-color: #3b82f6; }
.obsidian-tabs :deep(.el-tabs__nav-wrap::after) { display: none; }

.obsidian-table { background: transparent !important; --el-table-border-color: rgba(255,255,255,0.05); }
:deep(.el-table) { background: transparent !important; color: #a1a1aa; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table th.el-table__cell) { background: transparent !important; color: #71717a; font-weight: 800; font-size: 11px; text-transform: uppercase; letter-spacing: 1px; border-bottom: 1px solid rgba(255,255,255,0.05) !important; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.02) !important; padding: 16px 0; }
:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) { background: rgba(255,255,255,0.02) !important; }

.mono-text { font-family: 'JetBrains Mono', monospace; font-weight: 600; color: #fff; }
.hours-tag { background: rgba(255,255,255,0.05); padding: 4px 10px; border-radius: 6px; color: #fff; font-size: 12px; font-weight: 700; }

.btn-action-danger {
  background: rgba(239, 68, 68, 0.05);
  border: 1px solid rgba(239, 68, 68, 0.2);
  color: #f87171;
  padding: 4px 12px;
  border-radius: 8px;
  font-size: 11px;
  font-weight: 800;
  cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1);
}
.btn-action-danger:hover {
  background: #ef4444;
  border-color: #ef4444;
  color: #fff;
  box-shadow: 0 0 15px rgba(239, 68, 68, 0.4);
}

.tab-header-obsidian { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.tab-header-obsidian h3 { font-size: 14px; font-weight: 800; color: #fff; margin: 0; }

.range-cell { display: flex; align-items: center; gap: 8px; color: #fff; font-size: 13px; font-weight: 600; }
.range-cell .arrow { color: #71717a; }

.obsidian-pager { margin-top: 24px; display: flex; justify-content: center; }
:deep(.el-pagination button) { background: transparent !important; color: #71717a !important; }
:deep(.el-pagination .el-pager li) { background: transparent !important; color: #71717a !important; font-weight: 700; }
:deep(.el-pagination .el-pager li.is-active) { color: #fff !important; }

/* --- Dialog & Forms --- */
:deep(.obsidian-dialog) { background: #09090b !important; border: 1px solid rgba(255,255,255,0.1); border-radius: 24px; }
:deep(.obsidian-dialog .el-dialog__header) { padding: 32px 32px 16px; margin: 0; }
:deep(.obsidian-dialog .el-dialog__title) { color: #fff; font-weight: 900; font-size: 18px; letter-spacing: -0.5px; }
:deep(.obsidian-dialog .el-dialog__body) { padding: 32px; }
:deep(.obsidian-dialog .el-dialog__footer) { padding: 16px 32px 32px; }

.obsidian-form :deep(.el-form-item__label) { color: #71717a; font-weight: 700; font-size: 12px; text-transform: uppercase; margin-bottom: 8px; }
.obsidian-input :deep(.el-input__wrapper), .obsidian-input :deep(.el-textarea__inner) {
  background: #09090b !important; 
  box-shadow: 0 0 0 1px rgba(255,255,255,0.08) inset !important; 
  border-radius: 12px; 
  color: #fff !important;
  transition: all 0.2s ease;
}
.obsidian-input :deep(.el-input__inner) { color: #fff !important; font-weight: 600; }
.obsidian-input :deep(.is-focus) { box-shadow: 0 0 0 1px #3b82f6 inset !important; }

/* 极致暗黑数字输入框 */
.obsidian-input-number {
  width: 100% !important;
}
.obsidian-input-number :deep(.el-input__wrapper) {
  background: #09090b !important;
  box-shadow: 0 0 0 1px rgba(255,255,255,0.08) inset !important;
  border-radius: 12px;
  padding-right: 40px !important; /* 给右侧按钮留出固定空间 */
}
.obsidian-input-number :deep(.el-input-number__decrease),
.obsidian-input-number :deep(.el-input-number__increase) {
  background: rgba(255, 255, 255, 0.03) !important;
  border: none !important;
  color: #a1a1aa !important;
  width: 32px !important;
  height: 14px !important;
  line-height: 14px !important;
  border-radius: 4px !important;
  display: flex;
  align-items: center;
  justify-content: center;
}
.obsidian-input-number :deep(.el-input-number__increase) {
  top: 4px !important;
  right: 4px !important;
}
.obsidian-input-number :deep(.el-input-number__decrease) {
  bottom: 4px !important;
  right: 4px !important;
  top: auto !important;
}
.obsidian-input-number :deep(.el-input-number__decrease:hover),
.obsidian-input-number :deep(.el-input-number__increase:hover) {
  color: #fff !important;
  background: rgba(255, 255, 255, 0.08) !important;
}

.form-row { display: flex; gap: 16px; margin-bottom: 8px; }
.flex-1 { flex: 1; }

.dialog-footer-obsidian {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 12px;
}

.is-focused-row { background: rgba(59, 130, 246, 0.05) !important; }

@media (max-width: 1200px) {
  .obsidian-row { flex-direction: column; }
  .header-row { height: auto; }
}
</style>
