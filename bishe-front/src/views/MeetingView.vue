<template>
  <div v-loading="loading" class="obsidian-dashboard meeting-view">
    <!-- Header Section -->
    <div class="obsidian-row header-row">
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">同步 // 协作节点</div>
          <h1 class="title-obsidian">会议<span class="user-highlight">预约</span></h1>
          <p class="desc-obsidian">按月份查看会议室占用情况，员工可按日期和会议室快速发起预约。状态：实时同步中。</p>
          <div class="hero-actions-obsidian">
            <button class="btn-obsidian-primary" @click="openCreateDialog()">
              执行新建预约
            </button>
            <div class="obsidian-date-stepper">
              <button @click="changeMonth(-1)"><el-icon><arrow-left /></el-icon></button>
              <el-date-picker v-model="query.month" type="month" value-format="YYYY-MM" :clearable="false" @change="handleMonthChange" />
              <button @click="changeMonth(1)"><el-icon><arrow-right /></el-icon></button>
            </div>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="status-matrix">
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>月度总计</span>
            <el-icon><calendar /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ monthStats.total }}</strong>
            <span class="unit">项</span>
          </div>
          <div class="mini-footer blue">已记录请求</div>
        </div>
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>待审核</span>
            <el-icon><timer /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ monthStats.pending }}</strong>
            <span class="unit">项</span>
          </div>
          <div class="mini-footer warning">需处理</div>
        </div>
      </div>
    </div>

    <!-- Filters & Legend -->
    <div class="obsidian-row">
      <div class="obsidian-card legend-card">
        <div class="tab-header-obsidian">
          <h3>会议室资源图例 // 资源池</h3>
        </div>
        <div class="room-chips-container">
          <button class="room-filter-chip" :class="{ active: !activeRoom }" @click="toggleRoom('')">
            <span class="dot" style="background: #3f3f46"></span>
            全部节点
          </button>
          <button v-for="room in roomLegend" :key="room.name" class="room-filter-chip"
            :class="{ active: activeRoom === room.name }" @click="toggleRoom(room.name)">
            <span class="dot" :style="{ background: room.color }"></span>
            {{ room.name }}
            <span class="count">{{ room.count }}</span>
          </button>
        </div>
      </div>
    </div>

    <!-- Calendar & Agenda -->
    <div class="obsidian-row bento-row">
      <!-- Calendar Card -->
      <div class="obsidian-card calendar-card">
        <div class="tab-header-obsidian">
          <h3>{{ query.month }} 会议日历 // 日历</h3>
          <span class="muted-badge">{{ filteredRows.length }} 条记录</span>
        </div>
        <div class="calendar-grid-wrapper">
          <div class="calendar-weekdays">
            <span v-for="label in weekLabels" :key="label">{{ label }}</span>
          </div>
          <div class="calendar-grid">
            <button v-for="day in calendarDays" :key="day.key" class="calendar-cell" :class="{
              muted: !day.currentMonth,
              active: selectedDate === day.date,
              today: day.isToday
            }" :disabled="!day.currentMonth" @click="handleSelectDate(day.date)">
              <div class="cell-header">
                <strong>{{ day.dayNumber }}</strong>
                <span v-if="day.isToday" class="today-dot"></span>
              </div>
              <div class="cell-content">
                <div v-if="day.meetings.length" class="calendar-dots">
                  <i v-for="item in day.meetings.slice(0, 4)" :key="item.meetingId"
                    :style="{ background: roomColor(item.meetingRoom) }"></i>
                </div>
              </div>
            </button>
          </div>
        </div>
      </div>

      <!-- Agenda Card -->
      <div class="obsidian-card agenda-card">
        <div class="tab-header-obsidian">
          <h3>{{ selectedDate }} 日程 // 议程</h3>
          <button class="btn-obsidian-secondary small" @click="openCreateDialog(selectedDate)">预约</button>
        </div>
        
        <div v-if="selectedMeetings.length" class="agenda-scroll-area">
          <div v-for="room in roomMeetings" :key="room.room" class="agenda-room-group">
            <div class="room-group-header">
              <div class="room-title">
                <span class="dot" :style="{ background: roomColor(room.room) }"></span>
                <strong>{{ room.room }}</strong>
              </div>
            </div>
            <div class="agenda-items">
              <div v-for="item in room.items" :key="item.meetingId" class="agenda-item">
                <div class="a-info">
                  <strong>{{ item.subject }}</strong>
                  <span>{{ item.startTime }} - {{ item.endTime }}</span>
                </div>
                <StatusTag :map="meetingStatusMap" :value="item.status" />
              </div>
            </div>
          </div>
        </div>
        <!-- 极致黑曜石空状态 -->
        <div v-else class="empty-agenda-obsidian">
          <div class="empty-glow-icon">
            <el-icon :size="44"><calendar /></el-icon>
            <div class="glow-orb-purple"></div>
          </div>
          <p class="empty-text">当前节点暂无排期</p>
          <span class="empty-sub">点击上方“预约”按钮发起新的协作</span>
        </div>
      </div>
    </div>

    <!-- Table List -->
    <div class="obsidian-row">
      <div class="obsidian-card table-card" ref="meetingListSectionRef">
        <div class="tab-header-obsidian">
          <h3>我的预约列表 // 日志</h3>
          <div class="chart-legend-obsidian">
            <span class="l-dot"></span> 全域同步
          </div>
        </div>

        <el-table ref="meetingTableRef" class="obsidian-table" :data="filteredRows" :row-class-name="meetingRowClassName">
          <el-table-column prop="subject" label="会议主题" min-width="200">
            <template #default="{ row }">
              <span class="subject-text">{{ row.subject }}</span>
            </template>
          </el-table-column>
          <el-table-column label="会议室" min-width="160">
            <template #default="{ row }">
              <span class="room-badge-obsidian">
                <i :style="{ background: roomColor(row.meetingRoom) }"></i>
                {{ row.meetingRoom || '未分配' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="meetingDate" label="日期" width="120" />
          <el-table-column label="时段" min-width="160">
            <template #default="{ row }">
              <span class="mono-text">{{ row.startTime.slice(0, 5) }} - {{ row.endTime.slice(0, 5) }}</span>
            </template>
          </el-table-column>
          <el-table-column label="状态" width="120">
            <template #default="{ row }">
              <StatusTag :map="meetingStatusMap" :value="row.status" />
            </template>
          </el-table-column>
          <el-table-column label="操作" width="100" align="right">
            <template #default="{ row }">
              <button v-if="row.status === '0' || row.status === '1'" class="btn-action-danger"
                @click="handleCancel(row)">
                取消
              </button>
            </template>
          </el-table-column>

        </el-table>
      </div>
    </div>

    <!-- Create Dialog -->
    <el-dialog v-model="dialogVisible" title="预约会议 // 新建预约" width="720px" class="obsidian-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="obsidian-form">
        <el-alert v-if="conflictMeeting" class="obsidian-alert mb-24" type="error" :closable="false" show-icon
          :title="`冲突提示: ${conflictMeeting.subject}`" />

        <el-form-item label="会议主题" prop="subject">
          <el-input v-model="form.subject" placeholder="请输入会议目的或主题" class="obsidian-input" />
        </el-form-item>

        <el-form-item label="会议室资源" prop="meetingRoom">
          <el-select
            v-model="form.meetingRoom"
            filterable
            :teleported="false"
            placeholder="请选择会议室"
            class="obsidian-input"
            style="width: 100%"
          >
            <el-option
              v-for="item in meetingRoomSelectOptions"
              :key="item.roomName"
              :label="meetingRoomLabel(item)"
              :value="item.roomName"
            />
          </el-select>
        </el-form-item>

        <div class="form-grid-2">
          <el-form-item label="会议日期" prop="meetingDate">
            <el-date-picker v-model="form.meetingDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" class="obsidian-input" />
          </el-form-item>
          <el-form-item label="参会人员" prop="attendeeNames">
            <el-select
              v-model="attendeeSelections"
              multiple
              filterable
              collapse-tags
              collapse-tags-tooltip
              :teleported="false"
              placeholder="请选择系统中的参会员工"
              class="obsidian-input"
              style="width: 100%"
            >
              <el-option
                v-for="item in attendeeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="开始时间" prop="startTime">
            <el-time-picker v-model="form.startTime" value-format="HH:mm:ss" style="width: 100%" class="obsidian-input" />
          </el-form-item>
          <el-form-item label="结束时间" prop="endTime">
            <el-time-picker v-model="form.endTime" value-format="HH:mm:ss" style="width: 100%" class="obsidian-input" />
          </el-form-item>
        </div>

        <el-form-item label="会议说明 (选填)" prop="content" class="mt-24">
          <el-input v-model="form.content" type="textarea" :rows="3" class="obsidian-input" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <button @click="dialogVisible = false" class="btn-obsidian-secondary">取消</button>
          <button @click="submitMeeting" class="btn-obsidian-primary">提交预约</button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useRoute } from 'vue-router'
import { ArrowLeft, ArrowRight, Calendar, Timer, Check } from '@element-plus/icons-vue'
import { cancelMeeting, createMeeting, getArchiveList, getMeetingList, getMeetingRoomList } from '@/api/portal'
import { meetingStatusMap } from '@/constants/dicts'
import { formatDate } from '@/utils/format'
import StatusTag from '@/components/StatusTag.vue'

const route = useRoute()
const formRef = ref()
const loading = ref(false)
const rows = ref([])
const archiveOptions = ref([])
const meetingRoomOptions = ref([])
const attendeeSelections = ref([])
const dialogVisible = ref(false)
const selectedDate = ref('')
const activeRoom = ref('')
const focusMeetingStatus = ref('')
const focusMeetingDate = ref('')
const highlightedMeetingIds = ref([])

const weekLabels = ['日', '一', '二', '三', '四', '五', '六']
const roomPalette = ['#3b82f6', '#8b5cf6', '#10b981', '#f59e0b', '#ec4899', '#06b6d4', '#64748b', '#14b8a6']

const query = reactive({
  pageNum: 1,
  pageSize: 100,
  month: getMonthString(new Date())
})

const form = reactive({
  subject: '',
  meetingRoom: '',
  meetingDate: '',
  startTime: '',
  endTime: '',
  attendeeNames: '',
  content: ''
})

const rules = {
  subject: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  meetingRoom: [{ required: true, message: '请选择会议室', trigger: 'change' }],
  meetingDate: [{ required: true, message: '请选择会议日期', trigger: 'change' }],
  attendeeNames: [{ required: true, message: '请选择参会人员', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const meetingRoomSelectOptions = computed(() => {
  const options = [...meetingRoomOptions.value]
  if (form.meetingRoom && !options.some((item) => item.roomName === form.meetingRoom)) {
    options.push({
      roomName: form.meetingRoom,
      roomLocation: '历史会议数据',
      capacity: 0,
      roomType: 'legacy'
    })
  }
  return options
})

const attendeeOptions = computed(() =>
  archiveOptions.value.map((item) => ({
    value: item.employeeName,
    label: `${item.employeeName} / ${item.employeeNo}${item.deptName ? ` / ${item.deptName}` : ''}`
  }))
)

const roomLegend = computed(() => {
  const groups = new Map()
  rows.value.forEach((item) => {
    const room = item.meetingRoom || '未分配'
    groups.set(room, (groups.get(room) || 0) + 1)
  })
  return Array.from(groups.keys()).sort().map((name, index) => ({
    name,
    count: groups.get(name),
    color: roomPalette[index % roomPalette.length]
  }))
})

const roomColorMap = computed(() => {
  const map = {}
  roomLegend.value.forEach((item) => { map[item.name] = item.color })
  return map
})

const filteredRows = computed(() =>
  rows.value.filter((item) => {
    if (activeRoom.value && item.meetingRoom !== activeRoom.value) return false
    if (focusMeetingStatus.value && String(item.status) !== focusMeetingStatus.value) return false
    if (focusMeetingDate.value && item.meetingDate !== focusMeetingDate.value) return false
    return true
  })
)

const meetingMap = computed(() => {
  const result = {}
  filteredRows.value.forEach((item) => {
    const date = item.meetingDate
    if (!result[date]) result[date] = []
    result[date].push(item)
  })
  return result
})

const selectedMeetings = computed(() =>
  (meetingMap.value[selectedDate.value] || []).slice().sort((a, b) => a.startTime.localeCompare(b.startTime))
)

const roomMeetings = computed(() => {
  const map = new Map()
  selectedMeetings.value.forEach((item) => {
    const key = item.meetingRoom || '未分配'
    if (!map.has(key)) map.set(key, [])
    map.get(key).push(item)
  })
  return Array.from(map.entries()).map(([room, items]) => ({ room, items }))
})

const monthStats = computed(() => {
  return {
    total: filteredRows.value.length,
    pending: filteredRows.value.filter((item) => item.status === '0').length
  }
})

const conflictMeeting = computed(() => {
  if (!form.meetingDate || !form.meetingRoom || !form.startTime || !form.endTime) return null
  return rows.value.find((item) => {
    if (item.meetingDate !== form.meetingDate || item.meetingRoom !== form.meetingRoom) return false
    if (!['0', '1'].includes(String(item.status))) return false
    return hasTimeOverlap(item.startTime, item.endTime, form.startTime, form.endTime)
  }) || null
})

const calendarDays = computed(() => {
  const [year, month] = query.month.split('-').map(Number)
  const firstDay = new Date(year, month - 1, 1)
  const lastDay = new Date(year, month, 0)
  const leading = firstDay.getDay()
  const days = []

  for (let i = leading; i > 0; i -= 1) {
    const date = new Date(year, month - 1, 1 - i)
    days.push(createDay(date, false))
  }
  for (let day = 1; day <= lastDay.getDate(); day += 1) {
    const date = new Date(year, month - 1, day)
    days.push(createDay(date, true))
  }
  while (days.length % 7 !== 0) {
    const extra = days.length % 7
    const date = new Date(year, month - 1, lastDay.getDate() + extra + 1)
    days.push(createDay(date, false))
  }
  return days
})

function createDay (date, currentMonth) {
  const formatted = formatDateOnly(date)
  return {
    key: `${formatted}-${currentMonth ? '1' : '0'}`,
    date: formatted,
    currentMonth,
    dayNumber: String(date.getDate()),
    meetings: meetingMap.value[formatted] || [],
    isToday: formatted === formatDateOnly(new Date())
  }
}

function formatDateOnly (date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function getMonthString (date) { return formatDateOnly(date).slice(0, 7) }
function roomColor (room) { return roomColorMap.value[room || '未分配'] || '#94a3b8' }

function hasTimeOverlap (startA, endA, startB, endB) {
  const normalize = (value) => String(value || '').slice(0, 5)
  return normalize(startA) < normalize(endB) && normalize(startB) < normalize(endA)
}

async function loadData () {
  loading.value = true
  try {
    const res = await getMeetingList(query)
    rows.value = res.rows || []
    if (focusMeetingDate.value && focusMeetingDate.value.startsWith(query.month)) {
      selectedDate.value = focusMeetingDate.value
    } else if (!selectedDate.value || !selectedDate.value.startsWith(query.month)) {
      selectedDate.value = `${query.month}-01`
    }
  } finally {
    loading.value = false
  }
}

async function loadArchiveOptions () {
  const res = await getArchiveList({ pageNum: 1, pageSize: 1000 })
  archiveOptions.value = res.rows || []
}

async function loadMeetingRoomOptions () {
  const res = await getMeetingRoomList()
  meetingRoomOptions.value = res.data || []
}

function joinAttendeeNames (value) {
  return value.filter(Boolean).join('、')
}

function meetingRoomLabel (item) {
  const suffix = item.roomLocation ? ` / ${item.roomLocation}` : ''
  return `${item.roomName}${suffix}`
}

function handleSelectDate (date) { selectedDate.value = date }
function handleMonthChange () { selectedDate.value = `${query.month}-01`; loadData() }
function changeMonth (step) {
  const [year, month] = query.month.split('-').map(Number)
  const date = new Date(year, month - 1 + step, 1)
  query.month = getMonthString(date)
  handleMonthChange()
}

function toggleRoom (room) {
  activeRoom.value = activeRoom.value === room ? '' : room
  if (activeRoom.value) {
    const firstMeeting = rows.value.find(item => item.meetingRoom === activeRoom.value)
    if (firstMeeting) selectedDate.value = firstMeeting.meetingDate
  }
}

function openCreateDialog (date = selectedDate.value) {
  dialogVisible.value = true
  Object.assign(form, {
    subject: '', meetingRoom: activeRoom.value || '', meetingDate: date || `${query.month}-01`,
    startTime: '09:00:00', endTime: '10:00:00', attendeeNames: '', content: ''
  })
  attendeeSelections.value = []
}

async function submitMeeting () {
  await formRef.value.validate()
  if (form.startTime >= form.endTime) { ElMessage.warning('结束时间必须晚于开始时间'); return }
  if (conflictMeeting.value) { ElMessage.warning('存在时段冲突'); return }
  await createMeeting(form)
  dialogVisible.value = false
  ElMessage.success('预约提交成功')
  await loadData()
}

async function handleCancel (row) {
  await ElMessageBox.confirm(`确认取消会议《${row.subject}》吗？`, '提示', { type: 'warning' })
  await cancelMeeting(row.meetingId)
  ElMessage.success('会议已取消')
  await loadData()
}

function applyRouteQuery () {
  activeRoom.value = typeof route.query.room === 'string' ? route.query.room : ''
  focusMeetingStatus.value = typeof route.query.status === 'string' ? route.query.status : ''
  focusMeetingDate.value = typeof route.query.date === 'string' ? route.query.date : ''
}

function meetingRowClassName ({ row }) {
  return highlightedMeetingIds.value.includes(row.meetingId) ? 'is-route-row' : ''
}

onMounted(async () => {
  applyRouteQuery()
  selectedDate.value = selectedDate.value || formatDateOnly(new Date())
  await loadMeetingRoomOptions()
  await loadArchiveOptions()
  await loadData()
})

watch(attendeeSelections, (value) => {
  form.attendeeNames = joinAttendeeNames(value)
}, { deep: true })

watch(() => route.query, async () => { applyRouteQuery(); await loadData() })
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
  background: radial-gradient(circle at center, rgba(139, 92, 246, 0.05) 0%, transparent 50%);
  pointer-events: none;
}
.kicker-obsidian { font-size: 10px; font-weight: 800; color: #8b5cf6; letter-spacing: 2px; margin-bottom: 16px; }
.title-obsidian { font-size: 48px; font-weight: 900; line-height: 1.1; letter-spacing: -2px; margin: 0 0 20px; color: #fff; }
.user-highlight { color: #8b5cf6; text-shadow: 0 0 20px rgba(139, 92, 246, 0.3); }
.desc-obsidian { font-size: 15px; color: #71717a; max-width: 460px; line-height: 1.6; margin-bottom: 32px; }

.hero-actions-obsidian { display: flex; align-items: center; gap: 16px; }
.btn-obsidian-primary {
  background: #fff; color: #000; border: none; padding: 12px 28px; border-radius: 10px;
  font-weight: 700; font-size: 14px; cursor: pointer;
}
.btn-obsidian-secondary {
  background: rgba(255,255,255,0.05); color: #fff; border: 1px solid rgba(255,255,255,0.1); 
  padding: 12px 28px; border-radius: 10px; font-weight: 700; font-size: 14px; cursor: pointer;
}
.btn-obsidian-secondary.small { padding: 8px 16px; font-size: 12px; }

.obsidian-date-stepper { display: flex; align-items: center; background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.08); border-radius: 12px; padding: 4px; }
.obsidian-date-stepper button { background: transparent; border: none; color: #71717a; cursor: pointer; padding: 8px; border-radius: 8px; }
.obsidian-date-stepper button:hover { color: #fff; background: rgba(255,255,255,0.05); }
:deep(.el-date-editor.el-input__wrapper) { background: transparent !important; box-shadow: none !important; width: 120px; }
:deep(.el-input__inner) { color: #fff !important; font-weight: 700; text-align: center; }

/* --- Stats --- */
.status-matrix { flex: 1; display: flex; flex-direction: column; gap: 24px; }
.mini-stat { flex: 1; padding: 24px; display: flex; flex-direction: column; justify-content: space-between; }
.mini-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 800; color: #71717a; letter-spacing: 1px; }
.mini-body { display: flex; align-items: baseline; gap: 4px; color: #fff; }
.mini-body strong { font-size: 32px; font-weight: 900; letter-spacing: -1px; }
.mini-footer { font-size: 11px; font-weight: 700; }
.mini-footer.blue { color: #3b82f6; }
.mini-footer.warning { color: #f59e0b; }

/* --- Legend --- */
.legend-card { padding: 24px 32px; }
.room-chips-container { display: flex; flex-wrap: wrap; gap: 12px; margin-top: 20px; }
.room-filter-chip {
  display: flex; align-items: center; gap: 8px; padding: 10px 20px; 
  background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.05); 
  border-radius: 100px; color: #71717a; font-size: 13px; font-weight: 700; cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.room-filter-chip:hover { border-color: rgba(255,255,255,0.15); color: #fff; }
.room-filter-chip.active { 
  color: #fff; border-color: #3b82f6; background: rgba(59, 130, 246, 0.1);
  box-shadow: 0 0 20px rgba(59, 130, 246, 0.2);
}
.room-filter-chip.active .dot { box-shadow: 0 0 10px currentColor; }
.dot { width: 8px; height: 8px; border-radius: 50%; }
.room-filter-chip .count { opacity: 0.5; font-size: 10px; }

/* --- Bento Row --- */
.bento-row { height: 600px; }
.calendar-card { flex: 1.8; }
.agenda-card { flex: 1.2; display: flex; flex-direction: column; }

.tab-header-obsidian { display: flex; justify-content: space-between; align-items: center; margin-bottom: 24px; }
.tab-header-obsidian h3 { font-size: 14px; font-weight: 800; color: #fff; margin: 0; letter-spacing: 0.5px; }
.muted-badge { background: rgba(255,255,255,0.05); color: #71717a; padding: 4px 10px; border-radius: 6px; font-size: 11px; font-weight: 700; }

.calendar-grid-wrapper { flex: 1; }
.calendar-weekdays { display: grid; grid-template-columns: repeat(7, 1fr); text-align: center; color: #3f3f46; font-size: 11px; font-weight: 800; margin-bottom: 12px; }
.calendar-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 8px; }
.calendar-cell {
  background: rgba(255,255,255,0.01); border: 1px solid rgba(255,255,255,0.03); border-radius: 12px;
  height: 80px; padding: 10px; cursor: pointer; transition: all 0.2s; text-align: left;
}
.calendar-cell:hover:not(:disabled) { background: rgba(255,255,255,0.03); border-color: rgba(255,255,255,0.1); }
.calendar-cell.active { border-color: #8b5cf6; background: rgba(139, 92, 246, 0.05); }
.calendar-cell.muted { opacity: 0.2; cursor: default; }
.cell-header strong { color: #71717a; font-size: 14px; font-weight: 800; }
.calendar-cell.active .cell-header strong, .calendar-cell.today .cell-header strong { color: #fff; }
.today-dot { display: inline-block; width: 4px; height: 4px; background: #8b5cf6; border-radius: 50%; margin-left: 4px; }
.calendar-dots { display: flex; gap: 4px; margin-top: 8px; }
.calendar-dots i { width: 4px; height: 4px; border-radius: 50%; }

.agenda-scroll-area { flex: 1; overflow-y: auto; display: flex; flex-direction: column; gap: 20px; }
.agenda-room-group { display: flex; flex-direction: column; gap: 12px; }
.room-group-header { display: flex; align-items: center; gap: 8px; color: #fff; font-size: 13px; font-weight: 700; }
.agenda-items { display: flex; flex-direction: column; gap: 8px; }
.agenda-item {
  display: flex; justify-content: space-between; align-items: center; padding: 12px;
  background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.05); border-radius: 12px;
}
.a-info strong { display: block; color: #fff; font-size: 13px; margin-bottom: 2px; }
.a-info span { color: #71717a; font-size: 11px; font-weight: 700; }

/* --- 空状态重塑 --- */
.empty-agenda-obsidian {
  flex: 1; display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 40px 0;
}
.empty-glow-icon {
  position: relative; color: #3f3f46; margin-bottom: 20px;
  animation: soft-float 4s infinite alternate ease-in-out;
}
.glow-orb-purple {
  position: absolute; top: 50%; left: 50%; width: 60px; height: 60px;
  background: #8b5cf6; filter: blur(40px); opacity: 0.2; transform: translate(-50%, -50%);
}
.empty-text { font-size: 15px; font-weight: 700; color: #a1a1aa; margin: 0 0 6px; }
.empty-sub { font-size: 12px; color: #52525b; }

@keyframes soft-float {
  from { transform: translateY(0); }
  to { transform: translateY(-8px); }
}

/* --- Table --- */
.table-card { flex: 1; }
.obsidian-table { background: transparent !important; --el-table-border-color: rgba(255,255,255,0.05); }
:deep(.el-table) { background: transparent !important; color: #a1a1aa; }
:deep(.el-table tr) { background: transparent !important; }
:deep(.el-table th.el-table__cell) { background: transparent !important; color: #71717a; font-weight: 800; font-size: 11px; text-transform: uppercase; letter-spacing: 1px; border-bottom: 1px solid rgba(255,255,255,0.05) !important; }
:deep(.el-table td.el-table__cell) { border-bottom: 1px solid rgba(255,255,255,0.02) !important; padding: 16px 0; }
:deep(.el-table--enable-row-hover .el-table__body tr:hover > td) { background: rgba(255,255,255,0.02) !important; }

.subject-text { color: #fff; font-weight: 700; font-size: 14px; }
.room-badge-obsidian { display: inline-flex; align-items: center; gap: 6px; background: rgba(255,255,255,0.05); padding: 4px 10px; border-radius: 100px; font-size: 11px; font-weight: 700; color: #fff; }
.room-badge-obsidian i { width: 6px; height: 6px; border-radius: 50%; }
.mono-text { font-family: 'JetBrains Mono', monospace; font-weight: 600; color: #71717a; }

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

/* --- Dialog & Forms --- */
:deep(.obsidian-dialog) { background: #09090b !important; border: 1px solid rgba(255,255,255,0.1); border-radius: 24px; }
:deep(.obsidian-dialog .el-dialog__header) { padding: 32px 32px 16px; margin: 0; }
:deep(.obsidian-dialog .el-dialog__title) { color: #fff; font-weight: 900; font-size: 18px; letter-spacing: -0.5px; }
:deep(.obsidian-dialog .el-dialog__body) { padding: 32px; }
:deep(.obsidian-dialog .el-dialog__footer) { padding: 16px 32px 32px; }

.obsidian-form :deep(.el-form-item__label) { color: #71717a; font-weight: 700; font-size: 11px; text-transform: uppercase; margin-bottom: 8px; }
.obsidian-input :deep(.el-input__wrapper), .obsidian-input :deep(.el-textarea__inner) {
  background: rgba(255,255,255,0.03) !important; box-shadow: 0 0 0 1px rgba(255,255,255,0.08) inset !important; border-radius: 12px; color: #fff !important;
}
.obsidian-input :deep(.el-input__inner) { color: #fff !important; }
.obsidian-input :deep(.is-focus) { box-shadow: 0 0 0 1px #8b5cf6 inset !important; }

/* 极致暗黑多选标签 (Premium Dark Tags) */
.obsidian-select :deep(.el-tag.el-tag--info) {
  background: #18181b !important;
  border: 1px solid rgba(255, 255, 255, 0.12) !important;
  color: #ffffff !important;
  border-radius: 8px !important;
  font-weight: 600 !important;
  padding: 0 8px !important;
  height: 24px !important;
}

.obsidian-select :deep(.el-tag.el-tag--info .el-tag__close) {
  color: #71717a !important;
}

.obsidian-select :deep(.el-tag.el-tag--info .el-tag__close:hover) {
  background: rgba(239, 68, 68, 0.2) !important;
  color: #ef4444 !important;
}

/* 折叠标签 (+N) 样式 */
.obsidian-select :deep(.el-select__tags .el-tag--info:last-child) {
  background: rgba(139, 92, 246, 0.1) !important;
  border-color: rgba(139, 92, 246, 0.2) !important;
  color: #a78bfa !important;
}

/* 下拉菜单容器暗黑化 */
:deep(.obsidian-popper) {
  background: #09090b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 12px !important;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.4) !important;
}

:deep(.obsidian-popper .el-select-dropdown__item) {
  color: #a1a1aa !important;
}

:deep(.obsidian-popper .el-select-dropdown__item.hover),
:deep(.obsidian-popper .el-select-dropdown__item:hover) {
  background: rgba(255, 255, 255, 0.05) !important;
  color: #fff !important;
}

:deep(.obsidian-popper .el-select-dropdown__item.selected) {
  color: #8b5cf6 !important;
  font-weight: 700 !important;
  background: rgba(139, 92, 246, 0.08) !important;
}

:deep(.obsidian-popper .el-popper__arrow::before) {
  background: #09090b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
}

.form-grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 20px; }
.mt-24 { margin-top: 24px; }
.mb-24 { margin-bottom: 24px; }
.mb-12 { margin-bottom: 12px; }

.dialog-footer { display: flex; justify-content: flex-end; gap: 12px; }

@media (max-width: 1200px) {
  .obsidian-row { flex-direction: column; }
  .header-row, .bento-row { height: auto; }
}
</style>
