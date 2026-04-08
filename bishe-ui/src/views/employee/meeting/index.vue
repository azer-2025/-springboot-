<template>
  <div class="app-container">
    <el-form v-show="showSearch" :model="queryParams" :inline="true">
      <el-form-item label="主题">
        <el-input v-model="queryParams.subject" placeholder="会议主题" clearable style="width: 180px" @keyup.enter="getList" />
      </el-form-item>
      <el-form-item label="月份">
        <el-date-picker v-model="queryParams.month" type="month" value-format="YYYY-MM" style="width: 180px" @change="handleMonthChange" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" clearable style="width: 180px">
          <el-option v-for="item in emp_meeting_status" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="getList">搜索</el-button>
        <el-button @click="changeMonth(-1)">上个月</el-button>
        <el-button @click="changeMonth(1)">下个月</el-button>
      </el-form-item>
    </el-form>

    <div class="meeting-toolbar-row mb16">
      <div class="action-group">
        <el-button type="primary" icon="Plus" @click="handleAdd" v-hasPermi="['employee:meeting:add']">新增会议</el-button>
        <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['employee:meeting:export']">导出数据</el-button>
      </div>

      <div class="toolbar-divider"></div>

      <div class="filter-group">
        <el-button-group>
          <el-button :type="queryParams.status === undefined ? 'primary' : 'default'" @click="applyStatus(undefined)">全部</el-button>
          <el-button :type="queryParams.status === '0' ? 'warning' : 'default'" @click="applyStatus('0')">待审核</el-button>
          <el-button :type="queryParams.status === '1' ? 'success' : 'default'" @click="applyStatus('1')">已通过</el-button>
          <el-button :type="queryParams.status === '2' ? 'danger' : 'default'" @click="applyStatus('2')">已驳回</el-button>
          <el-button :type="queryParams.status === '3' ? 'primary' : 'default'" @click="applyStatus('3')">已完成</el-button>
        </el-button-group>
      </div>
    </div>

    <div class="meeting-kpi-grid">
      <div class="meeting-kpi-card">
        <span>本月预约总数</span>
        <strong>{{ monthSummary.total }}</strong>
        <p>按当前筛选条件聚合。</p>
      </div>
      <div class="meeting-kpi-card">
        <span>待审核</span>
        <strong>{{ monthSummary.pending }}</strong>
        <p>建议优先处理待审核申请。</p>
      </div>
      <div class="meeting-kpi-card">
        <span>活跃会议室</span>
        <strong>{{ monthSummary.rooms }}</strong>
        <p>本月被预约过的会议室数量。</p>
      </div>
      <div class="meeting-kpi-card">
        <span>最忙日期</span>
        <strong>{{ monthSummary.busiestDate }}</strong>
        <p>{{ monthSummary.busiestCount }} 场会议集中在该日期。</p>
      </div>
    </div>

    <div class="meeting-analytics-grid">
      <el-card shadow="never" class="meeting-analytics-card" v-loading="loading">
        <template #header>
          <div class="meeting-board-header">
            <span>会议室利用率</span>
            <div class="meeting-board-header-actions">
              <el-tag type="success" effect="plain">{{ monthSummary.usageRate }}%</el-tag>
              <el-button
                v-if="heatmapRoomStats.length"
                size="small"
                plain
                :type="onlyRelatedRooms ? 'warning' : 'default'"
                @click="onlyRelatedRooms = !onlyRelatedRooms"
              >
                {{ onlyRelatedRooms ? '查看全部会议室' : '只看关联会议室' }}
              </el-button>
            </div>
          </div>
        </template>

        <div v-if="displayRoomUtilizationRows.length" class="utilization-list">
          <div
            v-for="item in displayRoomUtilizationRows"
            :key="item.room"
            class="utilization-item"
            :class="{
              'is-selected-room': selectedRoomMetric === item.room,
              'is-related-room': !selectedRoomMetric && heatmapSuggestedRoom === item.room
            }"
            @click="handleUtilizationRoomSelect(item.room)"
          >
            <div class="utilization-head">
              <span class="meeting-room-badge">
                <i :style="{ background: roomColor(item.room) }"></i>
                {{ item.room }}
              </span>
              <div class="utilization-head-meta">
                <el-tag
                  v-if="heatmapRelatedRoomMap[item.room]"
                  size="small"
                  :type="selectedRoomMetric === item.room ? 'success' : 'warning'"
                  effect="plain"
                >
                  {{ heatmapRelatedRoomMap[item.room].count }} 场关联
                </el-tag>
                <strong>{{ item.utilization }}%</strong>
              </div>
            </div>
            <el-progress :percentage="item.utilization" :stroke-width="8" :show-text="false" />
            <p>{{ item.days }} 天被预约 · {{ item.count }} 场会议</p>
          </div>
        </div>
        <el-empty v-else description="暂无利用率数据" />
      </el-card>

      <el-card shadow="never" class="meeting-analytics-card" v-loading="loading">
        <template #header>
          <div class="meeting-board-header">
            <span>冲突风险</span>
            <el-tag :type="conflictAnalysis.count ? 'danger' : 'info'" effect="plain">{{ conflictAnalysis.count }} 组</el-tag>
          </div>
        </template>

        <div class="conflict-summary">
          <div>
            <span>冲突会议数</span>
            <strong>{{ conflictAnalysis.meetingCount }}</strong>
          </div>
          <div>
            <span>冲突率</span>
            <strong>{{ conflictAnalysis.rate }}%</strong>
          </div>
        </div>

        <div v-if="conflictAnalysis.list.length" class="conflict-list">
          <div v-for="item in conflictAnalysis.list" :key="item.key" class="conflict-item">
            <strong>{{ item.room }} · {{ item.date }}</strong>
            <p>{{ item.left }} 与 {{ item.right }}</p>
          </div>
        </div>
        <el-empty v-else description="当前筛选条件下未发现会议冲突" />
      </el-card>
    </div>

    <div class="meeting-charts-grid">
      <el-card shadow="never" class="meeting-chart-card" v-loading="loading">
        <template #header>
          <div class="meeting-board-header">
            <span>会议室预约与冲突分布</span>
            <el-tag type="primary" effect="plain">点击柱体联动右侧图表</el-tag>
          </div>
        </template>
        <div ref="roomVolumeChartRef" class="meeting-chart-container"></div>
      </el-card>

      <el-card shadow="never" class="meeting-chart-card" v-loading="loading">
        <template #header>
          <div class="meeting-board-header">
            <span>{{ selectedRoomMetric || '全部会议室' }} 状态分布</span>
            <el-button v-if="selectedRoomMetric" link type="primary" @click="resetRoomMetric">查看全部</el-button>
          </div>
        </template>
        <div ref="roomStatusChartRef" class="meeting-chart-container"></div>
        <div class="room-metric-note">
          <strong>{{ selectedRoomSummary.title }}</strong>
          <p>{{ selectedRoomSummary.desc }}</p>
        </div>
      </el-card>
    </div>

    <el-card shadow="never" class="meeting-chart-card meeting-heatmap-card" v-loading="loading">
      <template #header>
        <div class="meeting-board-header">
          <span>{{ selectedRoomMetric || '全部会议室' }} 时间热力图</span>
          <div class="meeting-heatmap-head-meta">
            <el-tag type="warning" effect="plain">按星期与时段查看拥堵窗口</el-tag>
            <el-tag type="info" effect="plain">按住 Shift 可连续框选</el-tag>
          </div>
        </div>
      </template>
      <div class="meeting-heatmap-layout">
        <div class="meeting-heatmap-controls">
          <el-button
            v-for="item in heatmapStatusOptions"
            :key="item.value || 'all'"
            :type="selectedHeatmapStatus === item.value ? item.type : 'default'"
            plain
            size="small"
            @click="selectedHeatmapStatus = item.value"
          >
            {{ item.label }}
          </el-button>
        </div>
        <div v-if="selectedHeatmapLabels.length" class="meeting-heatmap-selected">
          <div class="meeting-heatmap-selected-head">
            <span>已选时段</span>
            <el-button link type="primary" @click="clearHeatmapSelection">清空全部</el-button>
          </div>
          <div class="meeting-heatmap-selected-list">
            <el-tag
              v-for="item in selectedHeatmapLabels"
              :key="item.key"
              closable
              effect="plain"
              type="warning"
              @close="removeHeatmapCell(item.key)"
            >
              {{ item.label }}
            </el-tag>
          </div>
        </div>
        <div ref="meetingHeatmapRef" class="meeting-chart-container meeting-heatmap-container"></div>
        <div class="room-metric-note meeting-heatmap-note">
          <strong>{{ heatmapSummary.title }}</strong>
          <p>{{ heatmapSummary.desc }}</p>
          <div v-if="heatmapRoomStats.length" class="heatmap-room-insight">
            <span class="heatmap-room-insight-title">关联会议室</span>
            <div class="heatmap-room-insight-list">
              <button
                v-for="item in heatmapRoomStats.slice(0, 4)"
                :key="item.room"
                class="heatmap-room-chip"
                :class="{ active: selectedRoomMetric === item.room || (!selectedRoomMetric && heatmapSuggestedRoom === item.room) }"
                type="button"
                @click="focusSuggestedRoom(item.room)"
              >
                <i :style="{ background: roomColor(item.room) }"></i>
                <span>{{ item.room }}</span>
                <small>{{ item.count }} 场</small>
              </button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="meeting-board-card" v-loading="loading">
      <template #header>
        <div class="meeting-board-header">
          <span>{{ queryParams.month }} 会议室排期</span>
          <div class="meeting-room-legend">
            <span v-for="room in roomLegend" :key="room.name" class="meeting-room-chip">
              <i :style="{ background: room.color }"></i>
              {{ room.name }} {{ room.count }} 场
            </span>
          </div>
        </div>
      </template>

      <div class="meeting-calendar-weekdays">
        <span v-for="label in weekLabels" :key="label">{{ label }}</span>
      </div>
      <div class="meeting-calendar-grid">
        <button
          v-for="day in calendarDays"
          :key="day.key"
          class="meeting-calendar-cell"
          :class="{ muted: !day.currentMonth, active: selectedDate === day.date, today: day.isToday, conflict: day.hasConflict }"
          type="button"
          @click="handleSelectDate(day.date)"
        >
          <strong>{{ day.dayNumber }}</strong>
          <span v-if="day.meetings.length">{{ day.meetings.length }} 场</span>
          <div v-if="day.meetings.length" class="meeting-calendar-dots">
            <i v-for="item in day.meetings.slice(0, 4)" :key="item.meetingId" :style="{ background: roomColor(item.meetingRoom) }"></i>
          </div>
          <small v-if="day.hasConflict" class="conflict-mark">冲突</small>
          <small v-else-if="day.meetings[0]">{{ formatTime(day.meetings[0].startTime) }}</small>
        </button>
      </div>
    </el-card>

    <el-row :gutter="16" class="mb16">
      <el-col :xs="24" :lg="8">
        <el-card shadow="never" class="meeting-agenda-card" v-loading="loading">
          <template #header>
            <div class="meeting-board-header">
              <span>{{ selectedDate }} 日程</span>
              <el-tag type="info" effect="plain">{{ selectedMeetings.length }} 条</el-tag>
            </div>
          </template>

          <div class="meeting-agenda-highlight">
            <div>
              <span>待审核</span>
              <strong>{{ selectedPendingCount }}</strong>
            </div>
            <div>
              <span>已通过</span>
              <strong>{{ selectedApprovedCount }}</strong>
            </div>
          </div>

          <div v-if="selectedMeetings.length" class="meeting-agenda-list">
            <div v-for="item in selectedMeetings" :key="item.meetingId" class="meeting-agenda-item">
              <div class="meeting-agenda-main">
                <div class="meeting-room-badge">
                  <i :style="{ background: roomColor(item.meetingRoom) }"></i>
                  {{ item.meetingRoom }}
                </div>
                <strong>{{ item.subject }}</strong>
                <p>{{ formatTime(item.startTime) }} - {{ formatTime(item.endTime) }} · {{ item.employeeName }}</p>
              </div>
              <dict-tag :options="emp_meeting_status" :value="item.status" />
            </div>
          </div>
          <el-empty v-else description="当天暂无排期" />
        </el-card>
      </el-col>

      <el-col :xs="24" :lg="16">
        <div
          v-if="tableLinkedFilters.length"
          class="table-linked-filter-strip"
          :class="{ 'is-focused': tableFocusActive }"
        >
          <span class="table-linked-filter-label">联动筛选</span>
          <div class="table-linked-filter-tags">
            <el-tag
              v-for="item in tableLinkedFilters"
              :key="item.key"
              closable
              effect="plain"
              :type="item.type"
              @close="clearLinkedFilter(item.key)"
            >
              {{ item.label }}
            </el-tag>
          </div>
        </div>

        <div ref="meetingTableSectionRef" class="meeting-table-section" :class="{ 'is-focused': tableFocusActive }">
        <el-alert
          v-if="selectedRoomMetric"
          class="heatmap-selection-alert"
          type="success"
          :closable="false"
          show-icon
        >
          <template #title>
            <div class="heatmap-selection-title">
              <span>已按会议室 {{ selectedRoomMetric }} 过滤会议列表</span>
              <el-button link type="primary" @click="clearRoomLinkedFilter">恢复列表</el-button>
            </div>
          </template>
        </el-alert>

        <el-alert
          v-if="selectedHeatmapCells.length"
          class="heatmap-selection-alert"
          type="primary"
          :closable="false"
          show-icon
        >
          <template #title>
            <div class="heatmap-selection-title">
              <span>已按 {{ heatmapSelectionSummary }} 联动过滤会议列表</span>
              <el-button link type="primary" @click="clearHeatmapSelection">恢复列表</el-button>
            </div>
          </template>
        </el-alert>

          <el-table ref="meetingTableRef" v-loading="loading" :data="tableMeetingRows" :row-class-name="tableRowClassName">
          <el-table-column label="员工" align="center" prop="employeeName" width="120" />
          <el-table-column label="主题" align="center" prop="subject" min-width="180" />
          <el-table-column label="日期" align="center" prop="meetingDate" width="120">
            <template #default="scope">{{ formatDateValue(scope.row.meetingDate) }}</template>
          </el-table-column>
          <el-table-column label="时间" align="center" width="150">
            <template #default="scope">{{ formatTime(scope.row.startTime) }} - {{ formatTime(scope.row.endTime) }}</template>
          </el-table-column>
          <el-table-column label="会议室" align="center" width="160">
            <template #default="scope">
              <span class="meeting-room-badge">
                <i :style="{ background: roomColor(scope.row.meetingRoom) }"></i>
                {{ scope.row.meetingRoom }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" prop="status" width="100">
            <template #default="scope"><dict-tag :options="emp_meeting_status" :value="scope.row.status" /></template>
          </el-table-column>
          <el-table-column label="会议链接" align="center" prop="meetingLink" :show-overflow-tooltip="true" />
          <el-table-column label="操作" align="center" width="240">
            <template #default="scope">
              <el-button v-if="scope.row.status === '0'" link type="success" @click="handleReview(scope.row, '1')" v-hasPermi="['employee:meeting:review']">通过</el-button>
              <el-button v-if="scope.row.status === '0'" link type="danger" @click="handleReview(scope.row, '2')" v-hasPermi="['employee:meeting:review']">驳回</el-button>
              <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['employee:meeting:edit']">编辑</el-button>
              <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['employee:meeting:remove']">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="!selectedHeatmapCells.length && !selectedRoomMetric && total > 0"
          :total="total"
          v-model:page="queryParams.pageNum"
          v-model:limit="queryParams.pageSize"
          @pagination="getList"
        />
        </div>
      </el-col>
    </el-row>

    <el-dialog v-model="open" :title="dialogTitle" width="720px" append-to-body class="meeting-edit-dialog">
      <el-form ref="meetingRef" :model="form" :rules="rules" label-width="88px">
        <el-alert
          v-if="meetingResetNoticeVisible"
          type="warning"
          :closable="false"
          show-icon
          class="mb16"
          title="修改已审批或已驳回会议的核心信息后，这条预约会重新进入待审批，并清空原审批结果。"
        />
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select v-model="form.employeeId" filterable :teleported="false" style="width: 100%">
                <el-option v-for="item in archiveOptions" :key="item.employeeId" :label="`${item.employeeName} / ${item.employeeNo}`" :value="item.employeeId" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="会议主题" prop="subject">
          <el-input v-model="form.subject" />
        </el-form-item>
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="会议日期" prop="meetingDate">
              <el-date-picker v-model="form.meetingDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="会议室" prop="meetingRoom">
              <el-select v-model="form.meetingRoom" filterable :teleported="false" placeholder="请选择会议室" style="width: 100%">
                <el-option
                  v-for="item in meetingRoomSelectOptions"
                  :key="item.roomName"
                  :label="itemLabel(item)"
                  :value="item.roomName"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-time-picker v-model="form.startTime" value-format="HH:mm:ss" :editable="false" :clearable="false" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-time-picker v-model="form.endTime" value-format="HH:mm:ss" :editable="false" :clearable="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="参会人员" prop="attendeeNames">
          <el-select
            v-model="attendeeSelections"
            multiple
            filterable
            collapse-tags
            collapse-tags-tooltip
            :teleported="false"
            popper-class="meeting-attendee-popper"
            placeholder="请选择参会人员"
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
        <el-form-item label="会议链接">
          <el-input v-model="form.meetingLink" />
        </el-form-item>
        <el-form-item label="会议说明">
          <el-input v-model="form.content" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitForm">确定</el-button>
          <el-button @click="open = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EmployeeMeeting">
import { computed, getCurrentInstance, nextTick, onBeforeUnmount, onMounted, reactive, ref, watch } from 'vue'
import * as echarts from 'echarts'
import { listArchive } from '@/api/employee/archive'
import { addMeeting, delMeeting, getMeeting, listMeeting, listMeetingRooms, reviewMeeting, updateMeeting } from '@/api/employee/meeting'

const { proxy } = getCurrentInstance()
const { emp_meeting_status } = proxy.useDict('emp_meeting_status')

const showSearch = ref(true)
const loading = ref(false)
const meetingList = ref([])
const calendarMeetings = ref([])
const archiveOptions = ref([])
const meetingRoomOptions = ref([])
const attendeeSelections = ref([])
const total = ref(0)
const open = ref(false)
const dialogTitle = ref('')
const meetingOriginalStatus = ref('0')
const form = reactive({})
const selectedDate = ref('')
const selectedRoomMetric = ref('')
const selectedHeatmapStatus = ref('')
const selectedHeatmapCells = ref([])
const lastHeatmapAnchor = ref(null)
const onlyRelatedRooms = ref(false)
const roomVolumeChartRef = ref(null)
const roomStatusChartRef = ref(null)
const meetingHeatmapRef = ref(null)
const meetingTableSectionRef = ref(null)
const meetingTableRef = ref(null)
const tableFocusActive = ref(false)
let roomVolumeChart
let roomStatusChart
let meetingHeatmapChart
let tableFocusTimer

const rules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  subject: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  meetingDate: [{ required: true, message: '请选择会议日期', trigger: 'change' }],
  meetingRoom: [{ required: true, message: '请选择会议室', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  attendeeNames: [{ required: true, message: '请选择参会人员', trigger: 'change' }]
}

const meetingResetNoticeVisible = computed(() => Boolean(form.meetingId) && meetingOriginalStatus.value !== '0' && meetingOriginalStatus.value !== '4')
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
const attendeeOptions = computed(() => {
  const options = archiveOptions.value.map((item) => ({
    value: item.employeeName,
    label: `${item.employeeName} / ${item.employeeNo}${item.deptName ? ` / ${item.deptName}` : ''}`
  }))
  const exists = new Set(options.map((item) => item.value))
  attendeeSelections.value.forEach((name) => {
    if (name && !exists.has(name)) {
      options.push({ value: name, label: `${name} / 历史参会人` })
    }
  })
  return options
})

const weekLabels = ['日', '一', '二', '三', '四', '五', '六']
function normalizeTimeValue(value, fallback) {
  if (typeof value === 'string') {
    const trimmed = value.trim()
    if (/^\d{2}:\d{2}:\d{2}$/.test(trimmed)) {
      return trimmed
    }
    if (/^\d{2}:\d{2}$/.test(trimmed)) {
      return `${trimmed}:00`
    }
  }
  return fallback
}

function ensureMeetingTimeValues(target) {
  const startTime = normalizeTimeValue(target.startTime, '09:00:00')
  let endTime = normalizeTimeValue(target.endTime, '10:00:00')
  if (startTime >= endTime) {
    endTime = '10:00:00'
  }
  target.startTime = startTime
  target.endTime = endTime
}

const roomPalette = ['#1e40af', '#3b82f6', '#0f766e', '#f59e0b', '#7c3aed', '#ef4444', '#64748b', '#14b8a6']
const heatmapWeekLabels = weekLabels.map((item) => `周${item}`)
const heatmapSlotDefs = [
  { label: '08:00-10:00', start: '08:00', end: '10:00' },
  { label: '10:00-12:00', start: '10:00', end: '12:00' },
  { label: '12:00-14:00', start: '12:00', end: '14:00' },
  { label: '14:00-16:00', start: '14:00', end: '16:00' },
  { label: '16:00-18:00', start: '16:00', end: '18:00' },
  { label: '18:00-20:00', start: '18:00', end: '20:00' },
  { label: '20:00-22:00', start: '20:00', end: '22:00' }
]
const heatmapStatusOptions = [
  { label: '全部有效', value: '', type: 'primary' },
  { label: '待审核', value: '0', type: 'warning' },
  { label: '已通过', value: '1', type: 'success' },
  { label: '已完成', value: '3', type: 'primary' }
]

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  subject: undefined,
  month: formatMonth(new Date()),
  status: undefined
})

const roomLegend = computed(() => {
  const groups = new Map()
  calendarMeetings.value.forEach((item) => {
    const room = item.meetingRoom || '未分配会议室'
    if (!groups.has(room)) {
      groups.set(room, 0)
    }
    groups.set(room, groups.get(room) + 1)
  })
  return Array.from(groups.keys()).sort().map((name, index) => ({
    name,
    count: groups.get(name),
    color: roomPalette[index % roomPalette.length]
  }))
})

const roomBookingRows = computed(() => {
  const conflictMap = {}
  conflictAnalysis.value.list.forEach((item) => {
    if (!conflictMap[item.room]) {
      conflictMap[item.room] = 0
    }
    conflictMap[item.room] += 1
  })
  return roomUtilizationRows.value.map((item) => ({
    ...item,
    conflictCount: conflictMap[item.room] || 0
  }))
})

const roomColorMap = computed(() => {
  const map = {}
  roomLegend.value.forEach((item) => {
    map[item.name] = item.color
  })
  return map
})

const meetingMap = computed(() => {
  const result = {}
  calendarMeetings.value.forEach((item) => {
    const date = formatDateValue(item.meetingDate)
    if (!result[date]) {
      result[date] = []
    }
    result[date].push(item)
  })
  return result
})

const selectedMeetings = computed(() =>
  (meetingMap.value[selectedDate.value] || []).slice().sort((a, b) => formatTime(a.startTime).localeCompare(formatTime(b.startTime)))
)

const selectedPendingCount = computed(() => selectedMeetings.value.filter((item) => item.status === '0').length)
const selectedApprovedCount = computed(() => selectedMeetings.value.filter((item) => item.status === '1').length)

const monthSummary = computed(() => {
  const dateMap = {}
  calendarMeetings.value.forEach((item) => {
    const date = formatDateValue(item.meetingDate)
    if (!dateMap[date]) {
      dateMap[date] = 0
    }
    dateMap[date] += 1
  })
  const busiestDateEntry = Object.entries(dateMap).sort((a, b) => b[1] - a[1])[0]
  return {
    total: calendarMeetings.value.length,
    pending: calendarMeetings.value.filter((item) => item.status === '0').length,
    rooms: roomLegend.value.length,
    busiestDate: busiestDateEntry ? busiestDateEntry[0].slice(5) : '--',
    busiestCount: busiestDateEntry ? busiestDateEntry[1] : 0,
    usageRate: roomLegend.value.length ? ((roomUtilizationRows.value.reduce((sum, item) => sum + item.utilization, 0) / roomLegend.value.length)).toFixed(1) : '0.0'
  }
})

const roomUtilizationRows = computed(() => {
  const [year, month] = queryParams.month.split('-').map(Number)
  const dayCount = new Date(year, month, 0).getDate()
  const groups = new Map()
  calendarMeetings.value
    .filter((item) => !['2', '4'].includes(String(item.status)))
    .forEach((item) => {
      const room = item.meetingRoom || '未分配会议室'
      if (!groups.has(room)) {
        groups.set(room, { count: 0, days: new Set() })
      }
      const current = groups.get(room)
      current.count += 1
      current.days.add(formatDateValue(item.meetingDate))
    })
  return Array.from(groups.entries())
    .map(([room, value]) => ({
      room,
      count: value.count,
      days: value.days.size,
      utilization: Number(((value.days.size / dayCount) * 100).toFixed(1))
    }))
    .sort((a, b) => b.utilization - a.utilization)
})

const conflictAnalysis = computed(() => {
  const groups = new Map()
  const conflictIds = new Set()
  const conflicts = []
  const validRows = calendarMeetings.value.filter((item) => !['2', '4'].includes(String(item.status)))

  validRows.forEach((item) => {
    const key = `${formatDateValue(item.meetingDate)}::${item.meetingRoom || '未分配会议室'}`
    if (!groups.has(key)) {
      groups.set(key, [])
    }
    groups.get(key).push(item)
  })

  groups.forEach((items, key) => {
    const sorted = items.slice().sort((a, b) => formatTime(a.startTime).localeCompare(formatTime(b.startTime)))
    for (let index = 0; index < sorted.length; index += 1) {
      for (let inner = index + 1; inner < sorted.length; inner += 1) {
        if (!hasTimeOverlap(sorted[index].startTime, sorted[index].endTime, sorted[inner].startTime, sorted[inner].endTime)) {
          continue
        }
        conflictIds.add(sorted[index].meetingId)
        conflictIds.add(sorted[inner].meetingId)
        const [date, room] = key.split('::')
        conflicts.push({
          key: `${sorted[index].meetingId}-${sorted[inner].meetingId}`,
          date,
          room,
          left: `${formatTime(sorted[index].startTime)}-${formatTime(sorted[index].endTime)} ${sorted[index].subject}`,
          right: `${formatTime(sorted[inner].startTime)}-${formatTime(sorted[inner].endTime)} ${sorted[inner].subject}`
        })
      }
    }
  })

  return {
    ids: conflictIds,
    list: conflicts.slice(0, 6),
    count: conflicts.length,
    meetingCount: conflictIds.size,
    rate: validRows.length ? ((conflictIds.size / validRows.length) * 100).toFixed(1) : '0.0'
  }
})

const roomStatusRows = computed(() => {
  const rows = selectedRoomMetric.value
    ? calendarMeetings.value.filter((item) => (item.meetingRoom || '未分配会议室') === selectedRoomMetric.value)
    : calendarMeetings.value
  const statusMap = [
    { name: '待审核', value: '0', color: '#f59e0b' },
    { name: '已通过', value: '1', color: '#22c55e' },
    { name: '已驳回', value: '2', color: '#ef4444' },
    { name: '已完成', value: '3', color: '#3b82f6' },
    { name: '已取消', value: '4', color: '#94a3b8' }
  ]
  return statusMap.map((item) => ({
    ...item,
    total: rows.filter((row) => String(row.status) === item.value).length
  }))
})

const heatmapMeetings = computed(() => {
  const rows = selectedRoomMetric.value
    ? calendarMeetings.value.filter((item) => (item.meetingRoom || '未分配会议室') === selectedRoomMetric.value)
    : calendarMeetings.value
  return rows.filter((item) => !['2', '4'].includes(String(item.status)))
})

const filteredHeatmapMeetings = computed(() =>
  selectedHeatmapStatus.value
    ? heatmapMeetings.value.filter((item) => String(item.status) === selectedHeatmapStatus.value)
    : heatmapMeetings.value
)

const meetingHeatmapRows = computed(() =>
  heatmapSlotDefs.flatMap((slot, slotIndex) =>
    heatmapWeekLabels.map((_, weekIndex) => {
      const count = filteredHeatmapMeetings.value.filter((item) => {
        const weekday = getWeekdayIndex(item.meetingDate)
        return weekday === weekIndex && hasTimeOverlap(item.startTime, item.endTime, slot.start, slot.end)
      }).length
      return [weekIndex, slotIndex, count]
    })
  )
)

const heatmapSummary = computed(() => {
  const hottest = meetingHeatmapRows.value.slice().sort((a, b) => b[2] - a[2])[0]
  if (!hottest || !hottest[2]) {
    return {
      title: `${selectedRoomMetric.value || '全部会议室'} 当前没有拥堵时段`,
      desc: '本月有效会议还没有覆盖到明显高峰。继续预约后，这里会自动显示最忙的星期和时段。'
    }
  }
  return {
    title: `${heatmapWeekLabels[hottest[0]]} ${heatmapSlotDefs[hottest[1]].label} 最繁忙`,
    desc: `${selectedRoomMetric.value || '全部会议室'} 在该时间窗共有 ${hottest[2]} 场有效会议覆盖，可据此错峰安排新的会议申请。`
  }
})

const heatmapRoomStats = computed(() => {
  if (!selectedHeatmapCells.value.length) {
    return []
  }
  const groups = new Map()
  filteredHeatmapMeetings.value
    .filter((item) => selectedHeatmapCells.value.some((cell) => matchesHeatmapCell(item, cell)))
    .forEach((item) => {
      const room = item.meetingRoom || '未分配会议室'
      if (!groups.has(room)) {
        groups.set(room, { room, count: 0, pending: 0 })
      }
      const current = groups.get(room)
      current.count += 1
      if (String(item.status) === '0') {
        current.pending += 1
      }
    })
  return Array.from(groups.values()).sort((a, b) => b.count - a.count)
})

const heatmapRelatedRoomMap = computed(() =>
  heatmapRoomStats.value.reduce((result, item) => {
    result[item.room] = item
    return result
  }, {})
)

const heatmapSuggestedRoom = computed(() => {
  if (selectedRoomMetric.value || !heatmapRoomStats.value.length) {
    return ''
  }
  return heatmapRoomStats.value[0].room
})

const displayRoomBookingRows = computed(() => {
  if (!onlyRelatedRooms.value || !heatmapRoomStats.value.length) {
    return roomBookingRows.value
  }
  const relatedRooms = new Set(heatmapRoomStats.value.map((item) => item.room))
  return roomBookingRows.value.filter((item) => relatedRooms.has(item.room))
})

const displayRoomUtilizationRows = computed(() => displayRoomBookingRows.value.map(({ conflictCount, ...item }) => item))

const selectedRoomSummary = computed(() => {
  if (!selectedRoomMetric.value) {
    return {
      title: '全部会议室状态分布',
      desc: '点击左侧柱体后，右侧会切换到指定会议室的状态统计，便于判断审批堆积和执行密度。'
    }
  }
  const roomData = roomBookingRows.value.find((item) => item.room === selectedRoomMetric.value)
  return {
    title: `${selectedRoomMetric.value} 利用率 ${roomData?.utilization ?? 0}%`,
    desc: `${roomData?.days ?? 0} 天被预约，累计 ${roomData?.count ?? 0} 场会议，冲突风险 ${roomData?.conflictCount ?? 0} 组。`
  }
})

function heatmapCellKey(weekday, slot) {
  return `${weekday}-${slot}`
}

function isHeatmapCellSelected(weekday, slot) {
  return selectedHeatmapCells.value.some((item) => item.key === heatmapCellKey(weekday, slot))
}

function clearHeatmapSelection() {
  selectedHeatmapCells.value = []
  lastHeatmapAnchor.value = null
}

function removeHeatmapCell(key) {
  selectedHeatmapCells.value = selectedHeatmapCells.value.filter((item) => item.key !== key)
  if (!selectedHeatmapCells.value.length) {
    lastHeatmapAnchor.value = null
  }
}

const selectedHeatmapLabels = computed(() =>
  selectedHeatmapCells.value.map((item) => ({
    ...item,
    label: `${heatmapWeekLabels[item.weekday]} ${heatmapSlotDefs[item.slot].label}`
  }))
)

const heatmapSelectionSummary = computed(() => {
  if (!selectedHeatmapCells.value.length) {
    return ''
  }
  if (selectedHeatmapCells.value.length === 1) {
    const current = selectedHeatmapCells.value[0]
    return `${heatmapWeekLabels[current.weekday]} ${heatmapSlotDefs[current.slot].label}`
  }
  const labels = selectedHeatmapCells.value
    .slice(0, 2)
    .map((item) => `${heatmapWeekLabels[item.weekday]} ${heatmapSlotDefs[item.slot].label}`)
  return `${labels.join('、')} 等 ${selectedHeatmapCells.value.length} 个时段`
})

const tableLinkedFilters = computed(() => {
  const items = []
  if (selectedRoomMetric.value) {
    items.push({
      key: 'room',
      label: `会议室：${selectedRoomMetric.value}`,
      type: 'success'
    })
  }
  if (selectedHeatmapCells.value.length) {
    items.push({
      key: 'heatmap',
      label: `时段：${heatmapSelectionSummary.value}`,
      type: 'warning'
    })
  }
  if (selectedHeatmapStatus.value && (selectedRoomMetric.value || selectedHeatmapCells.value.length)) {
    const statusOption = heatmapStatusOptions.find((item) => item.value === selectedHeatmapStatus.value)
    items.push({
      key: 'status',
      label: `状态：${statusOption?.label || selectedHeatmapStatus.value}`,
      type: 'info'
    })
  }
  return items
})

const tableMeetingRows = computed(() => {
  if (!selectedHeatmapCells.value.length && !selectedRoomMetric.value) {
    return meetingList.value
  }
  const baseRows = calendarMeetings.value
  return baseRows.filter((item) => {
    if (selectedRoomMetric.value && (item.meetingRoom || '未分配会议室') !== selectedRoomMetric.value) {
      return false
    }
    if (selectedHeatmapStatus.value && String(item.status) !== selectedHeatmapStatus.value) {
      return false
    }
    if (!selectedHeatmapCells.value.length) {
      return true
    }
    return selectedHeatmapCells.value.some((cell) => matchesHeatmapCell(item, cell))
  })
})

const calendarDays = computed(() => {
  const [year, month] = queryParams.month.split('-').map(Number)
  const firstDay = new Date(year, month - 1, 1)
  const lastDay = new Date(year, month, 0)
  const leading = firstDay.getDay()
  const days = []

  for (let i = leading; i > 0; i -= 1) {
    days.push(createDay(new Date(year, month - 1, 1 - i), false))
  }

  for (let day = 1; day <= lastDay.getDate(); day += 1) {
    days.push(createDay(new Date(year, month - 1, day), true))
  }

  while (days.length % 7 !== 0) {
    const extra = days.length % 7
    days.push(createDay(new Date(year, month - 1, lastDay.getDate() + extra + 1), false))
  }

  return days
})

function createDay(date, currentMonth) {
  const formatted = formatDateValue(date)
  return {
    key: `${formatted}-${currentMonth ? '1' : '0'}`,
    date: formatted,
    currentMonth,
    dayNumber: String(date.getDate()).padStart(2, '0'),
    meetings: meetingMap.value[formatted] || [],
    isToday: formatted === formatDateValue(new Date()),
    hasConflict: (meetingMap.value[formatted] || []).some((item) => conflictAnalysis.value.ids.has(item.meetingId))
  }
}

function formatDateValue(value) {
  if (!value) {
    return ''
  }
  const date = value instanceof Date ? value : new Date(value)
  const pad = (item) => String(item).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`
}

function formatMonth(date) {
  return formatDateValue(date).slice(0, 7)
}

function getWeekdayIndex(value) {
  if (!value) {
    return 0
  }
  const date = value instanceof Date ? value : new Date(`${formatDateValue(value)}T00:00:00`)
  return Number.isNaN(date.getTime()) ? 0 : date.getDay()
}

function matchesHeatmapCell(item, cell) {
  if (!cell) {
    return true
  }
  const slot = heatmapSlotDefs[cell.slot]
  if (!slot) {
    return true
  }
  return getWeekdayIndex(item.meetingDate) === cell.weekday && hasTimeOverlap(item.startTime, item.endTime, slot.start, slot.end)
}

function buildHeatmapRange(fromCell, toCell) {
  if (!fromCell || !toCell) {
    return []
  }
  const weekdayStart = Math.min(fromCell.weekday, toCell.weekday)
  const weekdayEnd = Math.max(fromCell.weekday, toCell.weekday)
  const slotStart = Math.min(fromCell.slot, toCell.slot)
  const slotEnd = Math.max(fromCell.slot, toCell.slot)
  const result = []
  for (let weekday = weekdayStart; weekday <= weekdayEnd; weekday += 1) {
    for (let slot = slotStart; slot <= slotEnd; slot += 1) {
      result.push({ weekday, slot, key: heatmapCellKey(weekday, slot) })
    }
  }
  return result
}

function formatTime(value) {
  return String(value || '').slice(0, 5)
}

function loadArchiveOptions() {
  listArchive({ pageNum: 1, pageSize: 1000 }).then((res) => {
    archiveOptions.value = res.rows || []
  })
}

function loadMeetingRoomOptions() {
  listMeetingRooms().then((res) => {
    meetingRoomOptions.value = res.data || []
  })
}

function itemLabel(item) {
  const suffix = item.roomLocation ? ` / ${item.roomLocation}` : ''
  return `${item.roomName}${suffix}`
}

function parseAttendeeNames(value) {
  return String(value || '')
    .split(/[、,，;\n]+/)
    .map((item) => item.trim())
    .filter(Boolean)
}

function joinAttendeeNames(value) {
  return value.filter(Boolean).join('、')
}

function resetForm() {
  Object.assign(form, {
    meetingId: undefined,
    employeeId: undefined,
    subject: '',
    meetingDate: '',
    startTime: '09:00:00',
    endTime: '10:00:00',
    meetingRoom: '',
    attendeeNames: '',
    meetingLink: '',
    content: '',
    status: '0'
  })
  attendeeSelections.value = []
  meetingOriginalStatus.value = '0'
  proxy.resetForm('meetingRef')
  ensureMeetingTimeValues(form)
}

function handleAdd() {
  resetForm()
  dialogTitle.value = '新增会议'
  open.value = true
}

function roomColor(room) {
  return roomColorMap.value[room || '未分配会议室'] || roomPalette[0]
}

function hasTimeOverlap(startA, endA, startB, endB) {
  return formatTime(startA) < formatTime(endB) && formatTime(startB) < formatTime(endA)
}

function resetRoomMetric() {
  selectedRoomMetric.value = ''
  tableFocusActive.value = false
}

async function focusMeetingTable() {
  await nextTick()
  tableFocusActive.value = true
  meetingTableSectionRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
  const highlightedRow = meetingTableRef.value?.$el?.querySelector('.el-table__body-wrapper tbody tr.is-room-linked-row')
  highlightedRow?.scrollIntoView({ behavior: 'smooth', block: 'center' })
  clearTimeout(tableFocusTimer)
  tableFocusTimer = window.setTimeout(() => {
    tableFocusActive.value = false
  }, 3200)
}

async function handleUtilizationRoomSelect(room) {
  selectedRoomMetric.value = selectedRoomMetric.value === room ? '' : room
  if (selectedRoomMetric.value) {
    await focusMeetingTable()
  }
}

async function focusSuggestedRoom(room) {
  selectedRoomMetric.value = room
  await focusMeetingTable()
}

function clearRoomLinkedFilter() {
  selectedRoomMetric.value = ''
  tableFocusActive.value = false
}

function clearLinkedFilter(key) {
  if (key === 'room') {
    clearRoomLinkedFilter()
    return
  }
  if (key === 'heatmap') {
    clearHeatmapSelection()
    return
  }
  if (key === 'status') {
    selectedHeatmapStatus.value = ''
  }
}

function syncRelatedRoomFilterState() {
  if (onlyRelatedRooms.value && !heatmapRoomStats.value.length) {
    onlyRelatedRooms.value = false
    return
  }
  if (!onlyRelatedRooms.value || !selectedRoomMetric.value) {
    return
  }
  if (!displayRoomBookingRows.value.some((item) => item.room === selectedRoomMetric.value)) {
    selectedRoomMetric.value = heatmapSuggestedRoom.value || ''
  }
}

function handleSelectDate(date) {
  selectedDate.value = date
}

function handleMonthChange() {
  selectedDate.value = `${queryParams.month}-01`
  getList()
}

function changeMonth(step) {
  const [year, month] = queryParams.month.split('-').map(Number)
  const nextDate = new Date(year, month - 1 + step, 1)
  queryParams.month = formatMonth(nextDate)
  handleMonthChange()
}

function applyStatus(status) {
  queryParams.status = status
  queryParams.pageNum = 1
  getList()
}

function tableRowClassName({ row }) {
  const classNames = []
  if (selectedRoomMetric.value && (row.meetingRoom || '未分配会议室') === selectedRoomMetric.value) {
    classNames.push('is-room-linked-row')
  }
  if (selectedHeatmapCells.value.length && selectedHeatmapCells.value.some((cell) => matchesHeatmapCell(row, cell))) {
    classNames.push('is-heatmap-row')
  }
  if (conflictAnalysis.value.ids.has(row.meetingId)) {
    classNames.push('is-conflict-row')
  }
  if (row.status === '0') {
    classNames.push('is-pending-row')
  }
  if (row.status === '2') {
    classNames.push('is-rejected-row')
  }
  return classNames.join(' ')
}

function getList() {
  loading.value = true
  Promise.all([
    listMeeting(queryParams),
    listMeeting({ ...queryParams, pageNum: 1, pageSize: 200 })
  ])
    .then(([tableRes, calendarRes]) => {
      meetingList.value = tableRes.rows || []
      total.value = tableRes.total || 0
      calendarMeetings.value = calendarRes.rows || []
      if (selectedRoomMetric.value && !roomLegend.value.some((item) => item.name === selectedRoomMetric.value)) {
        selectedRoomMetric.value = ''
      }
      if (!selectedDate.value || !selectedDate.value.startsWith(queryParams.month)) {
        const firstDate = calendarMeetings.value[0] ? formatDateValue(calendarMeetings.value[0].meetingDate) : `${queryParams.month}-01`
        selectedDate.value = firstDate
      }
    })
    .finally(() => {
      loading.value = false
    })
}

function handleReview(row, status) {
  reviewMeeting({
    meetingId: row.meetingId,
    status,
    approveRemark: status === '1' ? '审批通过' : '审批驳回'
  }).then(() => {
    proxy.$modal.msgSuccess('处理成功')
    getList()
  })
}

function handleEdit(row) {
  resetForm()
  getMeeting(row.meetingId).then((res) => {
    Object.assign(form, res.data)
    ensureMeetingTimeValues(form)
    attendeeSelections.value = parseAttendeeNames(res.data.attendeeNames)
    meetingOriginalStatus.value = String(res.data.status || '0')
    dialogTitle.value = '编辑会议'
    open.value = true
  })
}

function submitForm() {
  proxy.$refs.meetingRef.validate((valid) => {
    if (!valid) {
      return
    }
    if (!form.meetingDate || !form.startTime || !form.endTime) {
      proxy.$modal.msgError('请完整填写会议日期和时间')
      return
    }
    if (`${form.startTime}` >= `${form.endTime}`) {
      proxy.$modal.msgError('会议结束时间必须晚于开始时间')
      return
    }
    const action = form.meetingId ? updateMeeting : addMeeting
    action(form).then(() => {
      proxy.$modal.msgSuccess(form.meetingId ? '修改成功' : '新增成功')
      open.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  proxy.$modal.confirm('确认删除该会议记录吗？').then(() => delMeeting(row.meetingId)).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  })
}

function handleExport() {
  proxy.download('employee/meeting/export', queryParams, `meeting_${Date.now()}.xlsx`)
}

function renderCharts() {
  if (!roomVolumeChartRef.value || !roomStatusChartRef.value || !meetingHeatmapRef.value) {
    return
  }
  roomVolumeChart = roomVolumeChart || echarts.init(roomVolumeChartRef.value)
  roomStatusChart = roomStatusChart || echarts.init(roomStatusChartRef.value)
  meetingHeatmapChart = meetingHeatmapChart || echarts.init(meetingHeatmapRef.value)

  roomVolumeChart.off('click')
  meetingHeatmapChart.off('click')
  roomVolumeChart.on('click', async (params) => {
    selectedRoomMetric.value = params.name
    await focusMeetingTable()
  })
  meetingHeatmapChart.on('click', (params) => {
    const value = params.data?.value || params.value || []
    const [weekday, slot] = value
    const key = heatmapCellKey(weekday, slot)
    const currentCell = { weekday, slot, key }
    const shiftKey = Boolean(params.event?.event?.shiftKey || params.event?.shiftKey)
    if (shiftKey && lastHeatmapAnchor.value) {
      const rangeCells = buildHeatmapRange(lastHeatmapAnchor.value, currentCell)
      const merged = new Map(selectedHeatmapCells.value.map((item) => [item.key, item]))
      rangeCells.forEach((item) => {
        merged.set(item.key, item)
      })
      selectedHeatmapCells.value = Array.from(merged.values())
      lastHeatmapAnchor.value = currentCell
      return
    }
    if (isHeatmapCellSelected(weekday, slot)) {
      selectedHeatmapCells.value = selectedHeatmapCells.value.filter((item) => item.key !== key)
      if (!selectedHeatmapCells.value.length) {
        lastHeatmapAnchor.value = null
      } else {
        lastHeatmapAnchor.value = selectedHeatmapCells.value[selectedHeatmapCells.value.length - 1]
      }
      return
    }
    selectedHeatmapCells.value = [...selectedHeatmapCells.value, currentCell]
    lastHeatmapAnchor.value = currentCell
  })

  roomVolumeChart.setOption({
    color: ['#1e40af', '#ef4444'],
    tooltip: { trigger: 'axis' },
    legend: { top: 0 },
    grid: { left: 36, right: 18, top: 40, bottom: 36 },
    xAxis: {
      type: 'category',
      data: displayRoomBookingRows.value.map((item) => item.room),
      axisLabel: { color: '#64748b', interval: 0, rotate: 20 }
    },
    yAxis: {
      type: 'value',
      axisLabel: { color: '#64748b' },
      splitLine: { lineStyle: { color: '#e5edf7' } }
    },
    series: [
      {
        name: '预约场次',
        type: 'bar',
        barMaxWidth: 22,
        data: displayRoomBookingRows.value.map((item) => ({
          value: item.count,
          itemStyle: {
            color: selectedRoomMetric.value === item.room ? '#22c55e' : heatmapSuggestedRoom.value === item.room ? '#f59e0b' : '#1e40af',
            borderRadius: [6, 6, 0, 0]
          }
        }))
      },
      {
        name: '冲突组数',
        type: 'bar',
        barMaxWidth: 22,
        data: displayRoomBookingRows.value.map((item) => ({
          value: item.conflictCount,
          itemStyle: {
            color: selectedRoomMetric.value === item.room ? '#f97316' : heatmapSuggestedRoom.value === item.room ? '#fb7185' : '#ef4444',
            borderRadius: [6, 6, 0, 0]
          }
        }))
      }
    ]
  })

  roomStatusChart.setOption({
    color: roomStatusRows.value.map((item) => item.color),
    tooltip: { trigger: 'item' },
    legend: { bottom: 0 },
    series: [
      {
        type: 'pie',
        radius: ['46%', '72%'],
        center: ['50%', '44%'],
        label: { formatter: '{b}\n{c}' },
        data: roomStatusRows.value.map((item) => ({
          name: item.name,
          value: item.total
        }))
      }
    ]
  })

  meetingHeatmapChart.setOption({
    tooltip: {
      position: 'top',
      backgroundColor: 'rgba(255, 255, 255, 0.92)',
      borderColor: 'rgba(226, 232, 240, 0.8)',
      borderWidth: 1,
      padding: [12, 16],
      textStyle: { color: '#1e293b', fontSize: 13, fontWeight: 600 },
      extraCssText: 'backdrop-filter: blur(12px); box-shadow: 0 10px 25px -5px rgba(15, 23, 42, 0.12); border-radius: 12px;',
      formatter: (params) => {
        const value = params.data?.value || params.value || [0, 0, 0]
        const count = value[2]
        return `
          <div style="margin-bottom: 4px; color: #64748b; font-size: 11px; font-weight: 700; text-transform: uppercase; letter-spacing: 0.5px;">${heatmapWeekLabels[value[0]]}</div>
          <div style="font-size: 14px; margin-bottom: 4px; color: #0f172a;">${heatmapSlotDefs[value[1]].label}</div>
          <div style="color: #1d7dfa; display: flex; align-items: center; gap: 4px;">
            <span style="width: 8px; height: 8px; border-radius: 50%; background: #1d7dfa;"></span>
            ${count} 场预定
          </div>
        `
      }
    },
    grid: { left: 20, right: 24, top: 20, bottom: 80, containLabel: true },
    xAxis: {
      type: 'category',
      data: heatmapWeekLabels,
      axisTick: { show: false },
      axisLine: { show: false },
      splitLine: { show: false },
      axisLabel: { color: '#94a3b8', fontSize: 12, fontWeight: 500, margin: 16 }
    },
    yAxis: {
      type: 'category',
      data: heatmapSlotDefs.map((item) => item.label),
      axisTick: { show: false },
      axisLine: { show: false },
      splitLine: { show: false },
      axisLabel: { color: '#94a3b8', fontSize: 12, fontWeight: 500, margin: 16 }
    },
    visualMap: {
      min: 0,
      max: Math.max(1, ...meetingHeatmapRows.value.map((item) => item[2])),
      orient: 'horizontal',
      left: 'center',
      bottom: 12,
      itemWidth: 14,
      itemHeight: 180,
      text: ['繁忙', '空闲'],
      textStyle: { color: '#94a3b8', fontWeight: 700, fontSize: 11 },
      inRange: {
        color: ['#f8fafc', '#e2e8f0', '#94a3b8', '#1d7dfa', '#1e40af']
      }
    },
    series: [
      {
        type: 'heatmap',
        data: meetingHeatmapRows.value.map((item) => {
          const isSelected = isHeatmapCellSelected(item[0], item[1])
          return {
            value: item,
            itemStyle: {
              borderRadius: 6,
              borderWidth: 2,
              borderColor: isSelected ? '#f59e0b' : '#fff',
              shadowBlur: isSelected ? 12 : 0,
              shadowColor: 'rgba(245, 158, 11, 0.4)'
            }
          }
        }),
        label: {
          show: true,
          color: '#10233a',
          fontWeight: 800,
          fontSize: 13,
          formatter: ({ data }) => (data?.value?.[2] ? data.value[2] : '')
        },
        emphasis: {
          itemStyle: {
            shadowBlur: 20,
            shadowColor: 'rgba(29, 125, 250, 0.2)',
            scale: 1.05
          }
        }
      }
    ]
  })
}

function handleResize() {
  roomVolumeChart?.resize()
  roomStatusChart?.resize()
  meetingHeatmapChart?.resize()
}

watch(attendeeSelections, (value) => {
  form.attendeeNames = joinAttendeeNames(value)
}, { deep: true })

watch([displayRoomBookingRows, roomStatusRows, meetingHeatmapRows, selectedRoomMetric, selectedHeatmapCells, onlyRelatedRooms], async () => {
  syncRelatedRoomFilterState()
  await nextTick()
  renderCharts()
}, { deep: true })

onMounted(async () => {
  loadArchiveOptions()
  loadMeetingRoomOptions()
  getList()
  await nextTick()
  renderCharts()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  clearTimeout(tableFocusTimer)
  roomVolumeChart?.dispose()
  roomStatusChart?.dispose()
  meetingHeatmapChart?.dispose()
  roomVolumeChart = null
  roomStatusChart = null
  meetingHeatmapChart = null
})
</script>

<style scoped>
.mb16 {
  margin-top: 16px;
}

.meeting-toolbar-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
  padding: 14px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.6);
  border: 1px solid rgba(132, 150, 176, 0.12);
  box-shadow: 0 10px 24px -10px rgba(30, 64, 175, 0.04);
}

.action-group, .filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.toolbar-divider {
  width: 1px;
  height: 24px;
  background: rgba(132, 150, 176, 0.18);
}

.meeting-filter-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.meeting-kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  margin-bottom: 16px;
}

.meeting-analytics-grid {
  display: grid;
  grid-template-columns: 1.2fr 0.8fr;
  gap: 16px;
  margin-bottom: 16px;
}

.meeting-analytics-card {
  min-height: 100%;
}

.meeting-charts-grid {
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  gap: 16px;
  margin-bottom: 16px;
}

.meeting-chart-card {
  min-height: 100%;
}

.meeting-chart-container {
  width: 100%;
  height: 320px;
}

.meeting-heatmap-card {
  margin-bottom: 16px;
}

.meeting-heatmap-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 300px;
  gap: 16px;
  align-items: stretch;
}

.meeting-heatmap-controls {
  grid-column: 1 / -1;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.meeting-heatmap-head-meta {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.meeting-heatmap-selected {
  grid-column: 1 / -1;
  padding: 14px 16px;
  border-radius: 16px;
  border: 1px solid var(--el-color-warning-light-5);
  background: rgb(245 158 11 / 6%);
}

.meeting-heatmap-selected-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 10px;
}

.meeting-heatmap-selected-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.heatmap-selection-alert {
  margin-bottom: 12px;
}

.meeting-table-section {
  transition: box-shadow 0.28s ease;
}

.meeting-table-section.is-focused,
.table-linked-filter-strip.is-focused {
  box-shadow: 0 0 0 2px rgb(34 197 94 / 14%);
}

.table-linked-filter-strip {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 12px;
  padding: 12px 14px;
  border: 1px solid rgb(34 197 94 / 18%);
  border-radius: 16px;
  background: rgb(240 253 244 / 80%);
  transition: box-shadow 0.28s ease;
}

.table-linked-filter-label {
  color: #15803d;
  font-weight: 600;
  white-space: nowrap;
}

.table-linked-filter-tags {
  display: flex;
  justify-content: flex-end;
  flex-wrap: wrap;
  gap: 8px;
}

.heatmap-selection-title {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.meeting-heatmap-container {
  height: 360px;
}

.meeting-heatmap-note {
  margin-top: 0;
}

.room-metric-note {
  margin-top: 16px;
  padding: 14px 16px;
  border-radius: 16px;
  background: var(--el-fill-color-light);
}

.room-metric-note p {
  margin: 8px 0 0;
  color: var(--el-text-color-secondary);
}

.heatmap-room-insight {
  margin-top: 14px;
}

.heatmap-room-insight-title {
  display: block;
  margin-bottom: 10px;
  color: var(--el-text-color-secondary);
  font-size: 12px;
  font-weight: 600;
}

.heatmap-room-insight-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.heatmap-room-chip {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border: 1px solid var(--el-border-color-light);
  border-radius: 999px;
  background: var(--el-bg-color);
  color: var(--el-text-color-primary);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.heatmap-room-chip:hover,
.heatmap-room-chip.active {
  transform: translateY(-1px);
  border-color: rgb(245 158 11 / 45%);
  box-shadow: 0 10px 24px rgb(245 158 11 / 12%);
}

.heatmap-room-chip i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.heatmap-room-chip small {
  color: var(--el-text-color-secondary);
}

.meeting-kpi-card {
  padding: 18px 20px;
  border-radius: 18px;
  border: 1px solid var(--el-border-color-light);
  background: linear-gradient(180deg, #fff 0%, #f6f9ff 100%);
  box-shadow: 0 12px 28px rgb(30 64 175 / 8%);
}

.meeting-kpi-card span,
.meeting-kpi-card p,
.meeting-calendar-cell span,
.meeting-calendar-cell small,
.meeting-agenda-item p,
.meeting-agenda-highlight span {
  color: var(--el-text-color-secondary);
}

.meeting-kpi-card strong {
  display: block;
  margin-top: 8px;
  font-size: 28px;
  color: var(--el-text-color-primary);
}

.meeting-kpi-card p {
  margin: 10px 0 0;
  font-size: 13px;
}

.utilization-list,
.conflict-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.utilization-item,
.conflict-item {
  padding: 14px 16px;
  border-radius: 16px;
  background: var(--el-fill-color-light);
}

.utilization-item {
  cursor: pointer;
  transition: transform 0.2s ease, border-color 0.2s ease, box-shadow 0.2s ease;
}

.utilization-item:hover {
  transform: translateY(-1px);
  box-shadow: 0 12px 24px rgb(30 64 175 / 8%);
}

.utilization-head,
.conflict-summary {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.utilization-head-meta {
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.utilization-item p,
.conflict-item p,
.conflict-summary span {
  margin: 8px 0 0;
  color: var(--el-text-color-secondary);
}

.utilization-item.is-related-room {
  border: 1px solid rgb(245 158 11 / 28%);
  box-shadow: inset 0 0 0 1px rgb(245 158 11 / 12%);
}

.utilization-item.is-selected-room {
  border: 1px solid rgb(34 197 94 / 24%);
  box-shadow: inset 0 0 0 1px rgb(34 197 94 / 12%);
}

.conflict-summary {
  margin-bottom: 14px;
}

.conflict-summary div {
  flex: 1;
  padding: 14px 16px;
  border-radius: 16px;
  background: var(--el-fill-color-light);
}

.conflict-summary strong {
  display: block;
  margin-top: 8px;
  font-size: 28px;
}

.meeting-board-card,
.meeting-agenda-card {
  margin-bottom: 16px;
}

.meeting-board-header,
.meeting-room-legend {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
  justify-content: space-between;
}

.meeting-board-header-actions {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.meeting-room-chip,
.meeting-room-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border-radius: 999px;
  background: var(--el-fill-color-light);
  color: var(--el-text-color-primary);
}

.meeting-room-chip i,
.meeting-room-badge i,
.meeting-calendar-dots i {
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.meeting-calendar-weekdays,
.meeting-calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(0, 1fr));
  gap: 10px;
}

.meeting-calendar-weekdays {
  margin-bottom: 12px;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.meeting-calendar-cell {
  min-height: 104px;
  padding: 12px;
  border-radius: 14px;
  border: 1px solid var(--el-border-color-light);
  background: var(--el-fill-color-blank);
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease, border-color 0.2s ease;
}

.meeting-calendar-cell:hover,
.meeting-calendar-cell.active {
  border-color: var(--el-color-primary);
  box-shadow: 0 8px 24px rgb(30 64 175 / 12%);
  transform: translateY(-2px);
}

.meeting-calendar-cell.muted {
  opacity: 0.4;
}

.meeting-calendar-cell.today {
  background: linear-gradient(180deg, #eef4ff 0%, #fff 100%);
}

.meeting-calendar-cell.conflict {
  border-color: var(--el-color-danger-light-5);
  box-shadow: 0 8px 24px rgb(239 68 68 / 10%);
}

.meeting-calendar-cell strong,
.meeting-agenda-highlight strong {
  display: block;
}

.meeting-calendar-dots {
  display: flex;
  gap: 6px;
  margin-top: 8px;
}

.conflict-mark {
  color: var(--el-color-danger);
  font-weight: 600;
}

.meeting-agenda-highlight {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
  margin-bottom: 14px;
}

.meeting-agenda-highlight div {
  padding: 12px 14px;
  border-radius: 14px;
  background: var(--el-fill-color-light);
}

.meeting-agenda-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.meeting-agenda-item {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.meeting-agenda-item:last-child {
  border-bottom: 0;
}

.meeting-agenda-main {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

:deep(.meeting-attendee-popper.el-select__popper) {
  max-height: 160px;
}

:deep(.meeting-edit-dialog .el-dialog),
:deep(.meeting-edit-dialog .el-dialog__body),
:deep(.meeting-edit-dialog .el-form) {
  overflow: visible;
}

:deep(.el-table .is-pending-row) {
  --el-table-tr-bg-color: rgb(245 158 11 / 7%);
}

:deep(.el-table .is-heatmap-row) {
  --el-table-tr-bg-color: rgb(59 130 246 / 7%);
}

:deep(.el-table .is-room-linked-row) {
  --el-table-tr-bg-color: rgb(34 197 94 / 8%);
}

:deep(.el-table .is-rejected-row) {
  --el-table-tr-bg-color: rgb(239 68 68 / 6%);
}

:deep(.el-table .is-conflict-row) {
  --el-table-tr-bg-color: rgb(239 68 68 / 7%);
}

@media (max-width: 1200px) {
  .meeting-kpi-grid,
  .meeting-analytics-grid,
  .meeting-charts-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .meeting-heatmap-layout {
    grid-template-columns: 1fr;
  }

  .heatmap-selection-title {
    flex-wrap: wrap;
  }

  .table-linked-filter-strip {
    flex-direction: column;
  }

  .table-linked-filter-tags {
    justify-content: flex-start;
  }

  .meeting-heatmap-selected-head {
    flex-wrap: wrap;
  }
}

@media (max-width: 768px) {
  .meeting-kpi-grid,
  .meeting-analytics-grid,
  .meeting-charts-grid,
  .meeting-agenda-highlight,
  .meeting-calendar-weekdays,
  .meeting-calendar-grid {
    grid-template-columns: 1fr;
  }
}
</style>
