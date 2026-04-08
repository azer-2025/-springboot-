<template>
  <div class="app-container">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="考勤记录" name="attendance">
        <el-form :model="attendanceQuery" :inline="true" v-show="showSearch">
          <el-form-item label="姓名">
            <el-input v-model="attendanceQuery.employeeName" placeholder="请输入员工姓名" clearable style="width: 180px" @keyup.enter="getAttendanceList" />
          </el-form-item>
          <el-form-item label="月份">
            <el-date-picker v-model="attendanceQuery.month" type="month" value-format="YYYY-MM" style="width: 180px" @change="getAttendanceList" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="attendanceQuery.status" clearable style="width: 180px">
              <el-option v-for="item in emp_attendance_status" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="getAttendanceList">搜索</el-button>
            <el-button icon="Refresh" @click="resetAttendanceQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleAttendanceAdd" v-hasPermi="['employee:attendance:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="attendanceSingle" @click="handleAttendanceEdit()" v-hasPermi="['employee:attendance:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="attendanceMultiple" @click="handleAttendanceDelete()" v-hasPermi="['employee:attendance:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleAttendanceExport" v-hasPermi="['employee:attendance:export']">导出</el-button>
          </el-col>
          <right-toolbar v-model:showSearch="showSearch" @queryTable="getAttendanceList" />
        </el-row>

        <el-table v-loading="attendanceLoading" :data="attendanceList" style="width: 100%" @selection-change="handleAttendanceSelection">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="员工" align="center" prop="employeeName" min-width="140" />
          <el-table-column label="日期" align="center" prop="attendanceDate" min-width="130">
            <template #default="scope">{{ parseTime(scope.row.attendanceDate, '{y}-{m}-{d}') }}</template>
          </el-table-column>
          <el-table-column label="上班打卡" align="center" prop="checkInTime" min-width="180">
            <template #default="scope">{{ parseTime(scope.row.checkInTime) }}</template>
          </el-table-column>
          <el-table-column label="下班打卡" align="center" prop="checkOutTime" min-width="180">
            <template #default="scope">{{ parseTime(scope.row.checkOutTime) }}</template>
          </el-table-column>
          <el-table-column label="状态" align="center" prop="status" min-width="110">
            <template #default="scope">
              <dict-tag :options="emp_attendance_status" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="工时" align="center" prop="workHours" min-width="100" />
          <el-table-column label="加班" align="center" prop="overtimeHours" min-width="100" />
          <el-table-column label="操作" align="center" min-width="160">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleAttendanceEdit(scope.row)">修改</el-button>
              <el-button link type="danger" icon="Delete" @click="handleAttendanceDelete(scope.row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="attendanceTotal > 0"
          :total="attendanceTotal"
          v-model:page="attendanceQuery.pageNum"
          v-model:limit="attendanceQuery.pageSize"
          @pagination="getAttendanceList"
        />
      </el-tab-pane>

      <el-tab-pane label="请假审批" name="leave">
        <el-form :model="leaveQuery" :inline="true">
          <el-form-item label="姓名">
            <el-input v-model="leaveQuery.employeeName" placeholder="请输入员工姓名" clearable style="width: 180px" @keyup.enter="getLeaveList" />
          </el-form-item>
          <el-form-item label="月份">
            <el-date-picker v-model="leaveQuery.month" type="month" value-format="YYYY-MM" style="width: 180px" @change="getLeaveList" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="leaveQuery.status" clearable style="width: 180px">
              <el-option v-for="item in emp_leave_status" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="Search" @click="getLeaveList">搜索</el-button>
            <el-button icon="Refresh" @click="resetLeaveQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button type="primary" plain icon="Plus" @click="handleLeaveAdd" v-hasPermi="['employee:leave:add']">新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="success" plain icon="Edit" :disabled="leaveSingle" @click="handleLeaveEdit()" v-hasPermi="['employee:leave:edit']">修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="danger" plain icon="Delete" :disabled="leaveMultiple" @click="handleLeaveDelete()" v-hasPermi="['employee:leave:remove']">删除</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button type="warning" plain icon="Download" @click="handleLeaveExport" v-hasPermi="['employee:leave:export']">导出</el-button>
          </el-col>
        </el-row>

        <el-table v-loading="leaveLoading" :data="leaveList" style="width: 100%" @selection-change="handleLeaveSelection">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="员工" align="center" prop="employeeName" min-width="140" />
          <el-table-column label="类型" align="center" prop="leaveType" min-width="110">
            <template #default="scope">
              <dict-tag :options="emp_leave_type" :value="scope.row.leaveType" />
            </template>
          </el-table-column>
          <el-table-column label="开始时间" align="center" prop="startTime" min-width="180">
            <template #default="scope">{{ parseTime(scope.row.startTime) }}</template>
          </el-table-column>
          <el-table-column label="结束时间" align="center" prop="endTime" min-width="180">
            <template #default="scope">{{ parseTime(scope.row.endTime) }}</template>
          </el-table-column>
          <el-table-column label="天数" align="center" prop="leaveDays" min-width="100" />
          <el-table-column label="状态" align="center" prop="status" min-width="110">
            <template #default="scope">
              <dict-tag :options="emp_leave_status" :value="scope.row.status" />
            </template>
          </el-table-column>
          <el-table-column label="原因" align="center" prop="reason" min-width="220" :show-overflow-tooltip="true" />
          <el-table-column label="操作" align="center" min-width="240">
            <template #default="scope">
              <el-button link type="primary" icon="Edit" @click="handleLeaveEdit(scope.row)" v-hasPermi="['employee:leave:edit']">修改</el-button>
              <el-button link type="danger" icon="Delete" @click="handleLeaveDelete(scope.row)" v-hasPermi="['employee:leave:remove']">删除</el-button>
              <el-button link type="success" @click="handleLeaveReview(scope.row, '1')" v-if="scope.row.status === '0'">通过</el-button>
              <el-button link type="warning" @click="handleLeaveReject(scope.row)" v-if="scope.row.status === '0'">驳回</el-button>
            </template>
          </el-table-column>
        </el-table>

        <pagination
          v-show="leaveTotal > 0"
          :total="leaveTotal"
          v-model:page="leaveQuery.pageNum"
          v-model:limit="leaveQuery.pageSize"
          @pagination="getLeaveList"
        />
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="attendanceOpen" :title="attendanceTitle" width="720px" append-to-body>
      <el-form ref="attendanceRef" :model="attendanceForm" :rules="attendanceRules" label-width="92px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select v-model="attendanceForm.employeeId" filterable style="width: 100%">
                <el-option v-for="item in archiveOptions" :key="item.employeeId" :label="`${item.employeeName} / ${item.employeeNo}`" :value="item.employeeId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="考勤日期" prop="attendanceDate">
              <el-date-picker v-model="attendanceForm.attendanceDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="上班时间">
              <el-date-picker v-model="attendanceForm.checkInTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="下班时间">
              <el-date-picker v-model="attendanceForm.checkOutTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="状态">
              <el-select v-model="attendanceForm.status" style="width: 100%">
                <el-option v-for="item in emp_attendance_status" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="备注">
              <el-input v-model="attendanceForm.remark" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitAttendance">确定</el-button>
          <el-button @click="attendanceOpen = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="leaveOpen" :title="leaveTitle" width="720px" append-to-body>
      <el-form ref="leaveRef" :model="leaveForm" :rules="leaveRules" label-width="92px">
        <el-alert
          v-if="leaveResetNoticeVisible"
          type="warning"
          :closable="false"
          show-icon
          title="修改已审批或已驳回的请假后，这条记录会重新进入待审批，并清空原审批信息。"
          class="mb16"
        />
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select v-model="leaveForm.employeeId" filterable style="width: 100%">
                <el-option v-for="item in archiveOptions" :key="item.employeeId" :label="`${item.employeeName} / ${item.employeeNo}`" :value="item.employeeId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="请假类型" prop="leaveType">
              <el-select v-model="leaveForm.leaveType" style="width: 100%">
                <el-option v-for="item in emp_leave_type" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="leaveForm.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="leaveForm.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="请假原因" prop="reason">
              <el-input v-model="leaveForm.reason" type="textarea" :rows="4" maxlength="300" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitLeave">确定</el-button>
          <el-button @click="leaveOpen = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EmployeeAttendance">
import { addAttendance, delAttendance, getAttendance, listAttendance, updateAttendance } from '@/api/employee/attendance'
import { listArchive } from '@/api/employee/archive'
import { addLeave, approveLeave, delLeave, getLeave, listLeave, updateLeave } from '@/api/employee/leave'

const { proxy } = getCurrentInstance()
const { emp_attendance_status, emp_leave_status, emp_leave_type } = proxy.useDict('emp_attendance_status', 'emp_leave_status', 'emp_leave_type')

const activeTab = ref('attendance')
const showSearch = ref(true)
const archiveOptions = ref([])

const attendanceLoading = ref(false)
const attendanceList = ref([])
const attendanceTotal = ref(0)
const attendanceIds = ref([])
const attendanceSingle = ref(true)
const attendanceMultiple = ref(true)
const attendanceOpen = ref(false)
const attendanceTitle = ref('')

const leaveLoading = ref(false)
const leaveList = ref([])
const leaveTotal = ref(0)
const leaveIds = ref([])
const leaveSingle = ref(true)
const leaveMultiple = ref(true)
const leaveOpen = ref(false)
const leaveTitle = ref('')
const leaveOriginalStatus = ref('0')

const attendanceQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  employeeName: undefined,
  month: new Date().toISOString().slice(0, 7),
  status: undefined
})

const leaveQuery = reactive({
  pageNum: 1,
  pageSize: 10,
  employeeName: undefined,
  month: new Date().toISOString().slice(0, 7),
  status: undefined
})

const attendanceForm = reactive({
  attendanceId: undefined,
  employeeId: undefined,
  attendanceDate: '',
  checkInTime: '',
  checkOutTime: '',
  status: '0',
  remark: ''
})

const leaveForm = reactive({
  leaveId: undefined,
  employeeId: undefined,
  leaveType: '',
  startTime: '',
  endTime: '',
  reason: ''
})

const attendanceRules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  attendanceDate: [{ required: true, message: '请选择考勤日期', trigger: 'change' }]
}

const leaveRules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  leaveType: [{ required: true, message: '请选择请假类型', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  reason: [{ required: true, message: '请输入请假原因', trigger: 'blur' }]
}

const leaveResetNoticeVisible = computed(() => Boolean(leaveForm.leaveId) && leaveOriginalStatus.value !== '0' && leaveOriginalStatus.value !== '3')

function loadArchiveOptions() {
  listArchive({ pageNum: 1, pageSize: 1000 }).then((res) => {
    archiveOptions.value = res.rows || []
  })
}

function getAttendanceList() {
  attendanceLoading.value = true
  listAttendance(attendanceQuery)
    .then((res) => {
      attendanceList.value = res.rows || []
      attendanceTotal.value = res.total || 0
    })
    .finally(() => {
      attendanceLoading.value = false
    })
}

function getLeaveList() {
  leaveLoading.value = true
  listLeave(leaveQuery)
    .then((res) => {
      leaveList.value = res.rows || []
      leaveTotal.value = res.total || 0
    })
    .finally(() => {
      leaveLoading.value = false
    })
}

function resetAttendanceQuery() {
  attendanceQuery.pageNum = 1
  attendanceQuery.employeeName = undefined
  attendanceQuery.status = undefined
  attendanceQuery.month = new Date().toISOString().slice(0, 7)
  getAttendanceList()
}

function resetLeaveQuery() {
  leaveQuery.pageNum = 1
  leaveQuery.employeeName = undefined
  leaveQuery.status = undefined
  leaveQuery.month = new Date().toISOString().slice(0, 7)
  getLeaveList()
}

function resetAttendanceForm() {
  Object.assign(attendanceForm, {
    attendanceId: undefined,
    employeeId: undefined,
    attendanceDate: '',
    checkInTime: '',
    checkOutTime: '',
    status: '0',
    remark: ''
  })
  proxy.resetForm('attendanceRef')
}

function resetLeaveForm() {
  Object.assign(leaveForm, {
    leaveId: undefined,
    employeeId: undefined,
    leaveType: '',
    startTime: '',
    endTime: '',
    reason: ''
  })
  leaveOriginalStatus.value = '0'
  proxy.resetForm('leaveRef')
}

function handleAttendanceSelection(selection) {
  attendanceIds.value = selection.map((item) => item.attendanceId)
  attendanceSingle.value = selection.length !== 1
  attendanceMultiple.value = !selection.length
}

function handleLeaveSelection(selection) {
  leaveIds.value = selection.map((item) => item.leaveId)
  leaveSingle.value = selection.length !== 1
  leaveMultiple.value = !selection.length
}

function handleAttendanceAdd() {
  resetAttendanceForm()
  attendanceTitle.value = '新增考勤记录'
  attendanceOpen.value = true
}

function handleAttendanceEdit(row) {
  resetAttendanceForm()
  const attendanceId = row?.attendanceId || attendanceIds.value[0]
  getAttendance(attendanceId).then((res) => {
    Object.assign(attendanceForm, res.data)
    attendanceTitle.value = '修改考勤记录'
    attendanceOpen.value = true
  })
}

function submitAttendance() {
  proxy.$refs.attendanceRef.validate((valid) => {
    if (!valid) {
      return
    }
    const action = attendanceForm.attendanceId ? updateAttendance : addAttendance
    action(attendanceForm).then(() => {
      proxy.$modal.msgSuccess(attendanceForm.attendanceId ? '修改成功' : '新增成功')
      attendanceOpen.value = false
      getAttendanceList()
    })
  })
}

function handleAttendanceDelete(row) {
  const ids = row?.attendanceId || attendanceIds.value
  proxy.$modal.confirm('确认删除选中的考勤记录吗？').then(() => delAttendance(ids)).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getAttendanceList()
  })
}

function handleAttendanceExport() {
  proxy.download('employee/attendance/export', attendanceQuery, `attendance_${Date.now()}.xlsx`)
}

function handleLeaveAdd() {
  resetLeaveForm()
  leaveTitle.value = '新增请假申请'
  leaveOpen.value = true
}

function handleLeaveEdit(row) {
  resetLeaveForm()
  const leaveId = row?.leaveId || leaveIds.value[0]
  getLeave(leaveId).then((res) => {
    Object.assign(leaveForm, res.data)
    leaveOriginalStatus.value = String(res.data.status || '0')
    leaveTitle.value = '修改请假申请'
    leaveOpen.value = true
  })
}

function submitLeave() {
  proxy.$refs.leaveRef.validate((valid) => {
    if (!valid) {
      return
    }
    if (new Date(leaveForm.endTime).getTime() <= new Date(leaveForm.startTime).getTime()) {
      proxy.$modal.msgError('请假结束时间必须晚于开始时间')
      return
    }
    const action = leaveForm.leaveId ? updateLeave : addLeave
    action(leaveForm).then(() => {
      proxy.$modal.msgSuccess(leaveForm.leaveId ? '修改成功' : '新增成功')
      leaveOpen.value = false
      getLeaveList()
    })
  })
}

function handleLeaveDelete(row) {
  const ids = row?.leaveId || leaveIds.value
  proxy.$modal.confirm('确认删除选中的请假记录吗？').then(() => delLeave(ids)).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getLeaveList()
  })
}

function handleLeaveReview(row, status) {
  approveLeave({
    leaveId: row.leaveId,
    status,
    approveRemark: status === '1' ? '审批通过' : '审批驳回'
  }).then(() => {
    proxy.$modal.msgSuccess('审批成功')
    getLeaveList()
  })
}

function handleLeaveReject(row) {
  proxy.$prompt('请输入驳回说明', '驳回请假申请').then(({ value }) => {
    return approveLeave({ leaveId: row.leaveId, status: '2', approveRemark: value })
  }).then(() => {
    proxy.$modal.msgSuccess('已驳回')
    getLeaveList()
  })
}

function handleLeaveExport() {
  proxy.download('employee/leave/export', leaveQuery, `leave_${Date.now()}.xlsx`)
}

loadArchiveOptions()
getAttendanceList()
getLeaveList()
</script>
