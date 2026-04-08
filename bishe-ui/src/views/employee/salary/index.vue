<template>
  <div class="app-container">
    <el-form :model="queryParams" :inline="true" v-show="showSearch">
      <el-form-item label="员工姓名">
        <el-input v-model="queryParams.employeeName" placeholder="请输入员工姓名" clearable style="width: 180px" @keyup.enter="getList" />
      </el-form-item>
      <el-form-item label="月份">
        <el-date-picker v-model="queryParams.salaryMonth" type="month" value-format="YYYY-MM" style="width: 180px" @change="getList" />
      </el-form-item>
      <el-form-item label="状态">
        <el-select v-model="queryParams.status" clearable style="width: 180px">
          <el-option v-for="item in emp_salary_status" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="getList">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['employee:salary:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleEdit()" v-hasPermi="['employee:salary:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete()" v-hasPermi="['employee:salary:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Refresh" @click="handleGenerate" v-hasPermi="['employee:salary:generate']">重新生成</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['employee:salary:export']">导出</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="salaryList" style="width: 100%" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="员工" align="center" prop="employeeName" min-width="140" />
      <el-table-column label="部门" align="center" prop="deptName" min-width="160" />
      <el-table-column label="月份" align="center" prop="salaryMonth" min-width="120" />
      <el-table-column label="基础薪资" align="center" prop="baseSalary" min-width="110" />
      <el-table-column label="出勤天数" align="center" prop="attendanceDays" min-width="110" />
      <el-table-column label="请假天数" align="center" prop="leaveDays" min-width="110" />
      <el-table-column label="加班工资" align="center" prop="overtimePay" min-width="110" />
      <el-table-column label="应发工资" align="center" prop="shouldSalary" min-width="110" />
      <el-table-column label="实发工资" align="center" prop="actualSalary" min-width="110" />
      <el-table-column label="状态" align="center" prop="status" min-width="110">
        <template #default="scope">
          <dict-tag :options="emp_salary_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" min-width="240">
        <template #default="scope">
          <el-button link type="primary" icon="Edit" @click="handleEdit(scope.row)" v-hasPermi="['employee:salary:edit']">修改</el-button>
          <el-button link type="danger" icon="Delete" @click="handleDelete(scope.row)" v-hasPermi="['employee:salary:remove']">删除</el-button>
          <el-button link type="success" @click="handleIssue(scope.row)" v-if="scope.row.status === '0'" v-hasPermi="['employee:salary:issue']">发放</el-button>
        </template>
      </el-table-column>
    </el-table>

    <pagination
      v-show="total > 0"
      :total="total"
      v-model:page="queryParams.pageNum"
      v-model:limit="queryParams.pageSize"
      @pagination="getList"
    />

    <el-dialog v-model="open" :title="title" width="760px" append-to-body>
      <el-form ref="salaryRef" :model="form" :rules="rules" label-width="96px">
        <el-alert
          type="info"
          :closable="false"
          show-icon
          class="mb16"
          title="同一员工同一薪资月份只能保留一条记录；实发工资不能大于应发工资，发放后将锁定编辑。"
        />
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select v-model="form.employeeId" filterable style="width: 100%">
                <el-option v-for="item in archiveOptions" :key="item.employeeId" :label="`${item.employeeName} / ${item.employeeNo}`" :value="item.employeeId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="薪资月份" prop="salaryMonth">
              <el-date-picker v-model="form.salaryMonth" type="month" value-format="YYYY-MM" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="基础薪资">
              <el-input-number v-model="form.baseSalary" :precision="2" :min="0" style="width: 100%" @change="syncSalaryAmount" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="出勤天数">
              <el-input-number v-model="form.attendanceDays" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="请假天数">
              <el-input-number v-model="form.leaveDays" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="加班时长">
              <el-input-number v-model="form.overtimeHours" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="出勤奖金">
              <el-input-number v-model="form.attendanceBonus" :precision="2" :min="0" style="width: 100%" @change="syncSalaryAmount" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="请假扣款">
              <el-input-number v-model="form.leaveDeduction" :precision="2" :min="0" style="width: 100%" @change="syncSalaryAmount" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="加班工资">
              <el-input-number v-model="form.overtimePay" :precision="2" :min="0" style="width: 100%" @change="syncSalaryAmount" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="应发工资">
              <el-input-number v-model="form.shouldSalary" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="实发工资">
              <el-input-number v-model="form.actualSalary" :precision="2" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="状态">
              <el-select v-model="form.status" style="width: 100%">
                <el-option v-for="item in emp_salary_status" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="备注">
              <el-input v-model="form.remark" type="textarea" :rows="3" />
            </el-form-item>
          </el-col>
        </el-row>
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

<script setup name="EmployeeSalary">
import { listArchive } from '@/api/employee/archive'
import { addSalary, delSalary, generateSalary, getSalary, issueSalary, listSalary, updateSalary } from '@/api/employee/salary'

const { proxy } = getCurrentInstance()
const { emp_salary_status } = proxy.useDict('emp_salary_status')

const showSearch = ref(true)
const loading = ref(false)
const salaryList = ref([])
const archiveOptions = ref([])
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const open = ref(false)
const title = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  employeeName: undefined,
  salaryMonth: new Date().toISOString().slice(0, 7),
  status: undefined
})

const form = reactive({
  salaryId: undefined,
  employeeId: undefined,
  salaryMonth: '',
  baseSalary: 0,
  attendanceDays: 0,
  leaveDays: 0,
  overtimeHours: 0,
  attendanceBonus: 0,
  leaveDeduction: 0,
  overtimePay: 0,
  shouldSalary: 0,
  actualSalary: 0,
  status: '0',
  remark: ''
})

const rules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  salaryMonth: [{ required: true, message: '请选择薪资月份', trigger: 'change' }]
}

function loadArchiveOptions() {
  listArchive({ pageNum: 1, pageSize: 1000 }).then((res) => {
    archiveOptions.value = res.rows || []
  })
}

function getList() {
  loading.value = true
  listSalary(queryParams)
    .then((res) => {
      salaryList.value = res.rows || []
      total.value = res.total || 0
    })
    .finally(() => {
      loading.value = false
    })
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.employeeName = undefined
  queryParams.status = undefined
  queryParams.salaryMonth = new Date().toISOString().slice(0, 7)
  getList()
}

function resetForm() {
  Object.assign(form, {
    salaryId: undefined,
    employeeId: undefined,
    salaryMonth: queryParams.salaryMonth || new Date().toISOString().slice(0, 7),
    baseSalary: 0,
    attendanceDays: 0,
    leaveDays: 0,
    overtimeHours: 0,
    attendanceBonus: 0,
    leaveDeduction: 0,
    overtimePay: 0,
    shouldSalary: 0,
    actualSalary: 0,
    status: '0',
    remark: ''
  })
  proxy.resetForm('salaryRef')
}

function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.salaryId)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function syncSalaryAmount() {
  const shouldSalary = Number(form.baseSalary || 0) + Number(form.attendanceBonus || 0) + Number(form.overtimePay || 0) - Number(form.leaveDeduction || 0)
  form.shouldSalary = Number(Math.max(shouldSalary, 0).toFixed(2))
  if (!form.salaryId || Number(form.actualSalary || 0) > form.shouldSalary) {
    form.actualSalary = form.shouldSalary
  }
}

function handleAdd() {
  resetForm()
  title.value = '新增薪资记录'
  open.value = true
}

function handleEdit(row) {
  resetForm()
  const salaryId = row?.salaryId || ids.value[0]
  getSalary(salaryId).then((res) => {
    Object.assign(form, res.data)
    title.value = '修改薪资记录'
    open.value = true
  })
}

function submitForm() {
  proxy.$refs.salaryRef.validate((valid) => {
    if (!valid) {
      return
    }
    if (Number(form.actualSalary || 0) > Number(form.shouldSalary || 0)) {
      proxy.$modal.msgError('实发工资不能大于应发工资')
      return
    }
    const action = form.salaryId ? updateSalary : addSalary
    action(form).then(() => {
      proxy.$modal.msgSuccess(form.salaryId ? '修改成功' : '新增成功')
      open.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  const salaryIds = row?.salaryId || ids.value
  proxy.$modal.confirm('确认删除选中的薪资记录吗？').then(() => delSalary(salaryIds)).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  })
}

function handleGenerate() {
  generateSalary(queryParams.salaryMonth).then((res) => {
    proxy.$modal.msgSuccess(res.msg)
    getList()
  })
}

function handleExport() {
  proxy.download('employee/salary/export', queryParams, `salary_${Date.now()}.xlsx`)
}

function handleIssue(row) {
  if (Number(row.actualSalary || 0) > Number(row.shouldSalary || 0)) {
    proxy.$modal.msgError('实发工资不能大于应发工资，无法发放')
    return
  }
  issueSalary(row.salaryId).then(() => {
    proxy.$modal.msgSuccess('发放成功')
    getList()
  })
}

loadArchiveOptions()
getList()
</script>
