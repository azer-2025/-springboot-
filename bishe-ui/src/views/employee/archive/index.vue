<template>
  <div class="app-container">
    <el-form ref="queryRef" :model="queryParams" :inline="true" v-show="showSearch">
      <el-form-item label="员工编号" prop="employeeNo">
        <el-input v-model="queryParams.employeeNo" placeholder="请输入员工编号" clearable style="width: 180px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="员工姓名" prop="employeeName">
        <el-input v-model="queryParams.employeeName" placeholder="请输入员工姓名" clearable style="width: 180px" @keyup.enter="handleQuery" />
      </el-form-item>
      <el-form-item label="员工状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="请选择状态" clearable style="width: 180px">
          <el-option v-for="item in emp_employee_status" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="handleQuery">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button type="primary" plain icon="Plus" @click="handleAdd" v-hasPermi="['employee:archive:add']">新增</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="success" plain icon="Edit" :disabled="single" @click="handleUpdate" v-hasPermi="['employee:archive:edit']">修改</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="danger" plain icon="Delete" :disabled="multiple" @click="handleDelete" v-hasPermi="['employee:archive:remove']">删除</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="warning" plain icon="Download" @click="handleExport" v-hasPermi="['employee:archive:export']">导出</el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button type="info" plain icon="Upload" @click="openImport = true" v-hasPermi="['employee:archive:import']">导入</el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="archiveList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="员工编号" align="center" prop="employeeNo" width="120" />
      <el-table-column label="姓名" align="center" prop="employeeName" width="120" />
      <el-table-column label="电子档案" align="center" width="110">
        <template #default="scope">
          <el-tag v-if="scope.row.archiveFiles" type="primary" effect="plain">
            {{ scope.row.archiveFiles.split(',').filter(Boolean).length }} 份
          </el-tag>
          <span v-else>--</span>
        </template>
      </el-table-column>
      <el-table-column label="部门" align="center" prop="deptName" />
      <el-table-column label="岗位" align="center" prop="postName" />
      <el-table-column label="手机号" align="center" prop="phoneNumber" width="130" />
      <el-table-column label="基础薪资" align="center" prop="baseSalary" width="120" />
      <el-table-column label="入职日期" align="center" prop="entryDate" width="110">
        <template #default="scope">{{ parseTime(scope.row.entryDate, '{y}-{m}-{d}') }}</template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <dict-tag :options="emp_employee_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="操作" align="center" width="220" class-name="small-padding fixed-width">
        <template #default="scope">
          <el-button link type="success" icon="View" @click="handlePreview(scope.row)">预览档案</el-button>
          <el-button link type="primary" icon="Edit" @click="handleUpdate(scope.row)">修改</el-button>
          <el-button link type="primary" icon="Delete" @click="handleDelete(scope.row)">删除</el-button>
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

    <el-dialog v-model="open" :title="title" width="920px" append-to-body>
      <el-form ref="archiveRef" :model="form" :rules="rules" label-width="96px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="系统账号" prop="userId">
              <el-select v-model="form.userId" filterable clearable style="width: 100%" @change="handleUserChange">
                <el-option v-for="item in userOptions" :key="item.userId" :label="`${item.userName} / ${item.nickName}`" :value="item.userId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="员工编号" prop="employeeNo">
              <el-input v-model="form.employeeNo" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="员工姓名" prop="employeeName">
              <el-input v-model="form.employeeName" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="性别" prop="gender">
              <el-radio-group v-model="form.gender">
                <el-radio v-for="item in sys_user_sex" :key="item.value" :value="item.value">{{ item.label }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="部门" prop="deptId">
              <el-tree-select v-model="form.deptId" :data="deptOptions" check-strictly node-key="id" :props="{ value: 'id', label: 'label', children: 'children' }" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="岗位" prop="postId">
              <el-select v-model="form.postId" clearable style="width: 100%">
                <el-option v-for="item in postOptions" :key="item.postId" :label="item.postName" :value="item.postId" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="手机号" prop="phoneNumber">
              <el-input v-model="form.phoneNumber" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="form.email" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="入职日期" prop="entryDate">
              <el-date-picker v-model="form.entryDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="基础薪资" prop="baseSalary">
              <el-input-number v-model="form.baseSalary" :min="0" :precision="2" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="员工状态" prop="status">
              <el-select v-model="form.status" style="width: 100%">
                <el-option v-for="item in emp_employee_status" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="学历">
              <el-input v-model="form.education" />
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="电子档案">
              <file-upload v-model="form.archiveFiles" :limit="5" />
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
          <el-button type="primary" @click="submitForm">确 定</el-button>
          <el-button @click="cancel">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="openImport" title="导入员工档案" width="420px" append-to-body>
      <el-upload
        ref="importRef"
        drag
        :auto-upload="false"
        :limit="1"
        accept=".xls,.xlsx"
        :on-change="handleImportFile"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">拖拽文件到这里，或点击选择 Excel 文件</div>
      </el-upload>
      <div style="display: flex; justify-content: space-between; align-items: center; margin-top: 12px;">
        <el-button link type="primary" icon="Download" @click="downloadTemplate">下载导入模板</el-button>
      </div>
      <el-checkbox v-model="updateSupport" style="margin-top: 12px">已存在员工编号时更新数据</el-checkbox>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitImport">导 入</el-button>
          <el-button @click="openImport = false">取 消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="previewOpen" :title="previewTitle" width="760px" append-to-body>
      <div v-if="previewFiles.length" class="archive-preview-grid">
        <div v-for="item in previewFiles" :key="item.url" class="archive-preview-card">
          <el-image
            v-if="item.isImage"
            :src="item.fullUrl"
            :preview-src-list="previewImages"
            :initial-index="previewImages.indexOf(item.fullUrl)"
            fit="cover"
            preview-teleported
            class="archive-preview-image"
          />
          <div v-else class="archive-preview-file">
            <el-icon><Document /></el-icon>
          </div>
          <div class="archive-preview-meta">
            <span :title="item.name">{{ item.name }}</span>
            <el-link :href="item.fullUrl" target="_blank" type="primary">打开文件</el-link>
          </div>
        </div>
      </div>
      <el-empty v-else description="暂无电子档案" />
    </el-dialog>
  </div>
</template>

<script setup name="EmployeeArchive">
import { listArchive, getArchive, addArchive, updateArchive, delArchive, importArchive } from '@/api/employee/archive'
import { getUser, listUser } from '@/api/system/user'
import { deptTreeSelect } from '@/api/system/user'
import { listPost } from '@/api/system/post'

const { proxy } = getCurrentInstance()
const { emp_employee_status, sys_user_sex } = proxy.useDict('emp_employee_status', 'sys_user_sex')

const loading = ref(false)
const showSearch = ref(true)
const archiveList = ref([])
const total = ref(0)
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const open = ref(false)
const openImport = ref(false)
const previewOpen = ref(false)
const title = ref('')
const previewTitle = ref('电子档案预览')
const updateSupport = ref(false)
const userOptions = ref([])
const deptOptions = ref([])
const postOptions = ref([])
const importFile = ref(null)
const previewFiles = ref([])
const baseUrl = import.meta.env.VITE_APP_BASE_API

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  employeeNo: undefined,
  employeeName: undefined,
  status: undefined
})

const form = reactive({
  employeeId: undefined,
  userId: undefined,
  employeeNo: '',
  employeeName: '',
  gender: '2',
  deptId: undefined,
  postId: undefined,
  phoneNumber: '',
  email: '',
  entryDate: '',
  baseSalary: 0,
  status: '1',
  education: '',
  archiveFiles: '',
  remark: ''
})

const rules = {
  employeeNo: [{ required: true, message: '请输入员工编号', trigger: 'blur' }],
  employeeName: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  phoneNumber: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择部门', trigger: 'change' }],
  postId: [{ required: true, message: '请选择岗位', trigger: 'change' }]
}

const previewImages = computed(() => previewFiles.value.filter(item => item.isImage).map(item => item.fullUrl))

function getList() {
  loading.value = true
  listArchive(queryParams).then((res) => {
    archiveList.value = res.rows
    total.value = res.total
    loading.value = false
  })
}

function loadOptions() {
  listUser({ pageNum: 1, pageSize: 1000 }).then((res) => {
    userOptions.value = res.rows
  })
  deptTreeSelect().then((res) => {
    deptOptions.value = res.data
  })
  listPost({ pageNum: 1, pageSize: 1000 }).then((res) => {
    postOptions.value = res.rows
  })
}

function handleUserChange(userId) {
  if (!userId) {
    return
  }
  getUser(userId).then((res) => {
    const user = res.data || {}
    form.employeeName = user.nickName || user.userName || form.employeeName
    form.gender = user.sex ?? form.gender
    form.phoneNumber = user.phonenumber || ''
    form.email = user.email || ''
    form.deptId = user.dept?.deptId ?? form.deptId
    form.postId = Array.isArray(res.postIds) && res.postIds.length ? res.postIds[0] : form.postId
  })
}

function reset() {
  Object.assign(form, {
    employeeId: undefined,
    userId: undefined,
    employeeNo: '',
    employeeName: '',
    gender: '2',
    deptId: undefined,
    postId: undefined,
    phoneNumber: '',
    email: '',
    entryDate: '',
    baseSalary: 0,
    status: '1',
    education: '',
    archiveFiles: '',
    remark: ''
  })
  proxy.resetForm('archiveRef')
}

function handleQuery() {
  queryParams.pageNum = 1
  getList()
}

function resetQuery() {
  proxy.resetForm('queryRef')
  handleQuery()
}

function handleSelectionChange(selection) {
  ids.value = selection.map(item => item.employeeId)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function handleAdd() {
  reset()
  open.value = true
  title.value = '新增员工档案'
}

function handleUpdate(row) {
  reset()
  const employeeId = row.employeeId || ids.value[0]
  getArchive(employeeId).then((res) => {
    Object.assign(form, res.data)
    open.value = true
    title.value = '修改员工档案'
  })
}

function handlePreview(row) {
  previewFiles.value = parseFiles(row.archiveFiles)
  previewTitle.value = `${row.employeeName || '员工'}电子档案`
  previewOpen.value = true
}

function cancel() {
  open.value = false
  reset()
}

function submitForm() {
  proxy.$refs.archiveRef.validate((valid) => {
    if (!valid) {
      return
    }
    const action = form.employeeId ? updateArchive : addArchive
    action(form).then(() => {
      proxy.$modal.msgSuccess(form.employeeId ? '修改成功' : '新增成功')
      open.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  const employeeIds = row.employeeId || ids.value
  proxy.$modal.confirm('确认删除选中的员工档案吗？').then(() => {
    return delArchive(employeeIds)
  }).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  })
}

function handleExport() {
  proxy.download('employee/archive/export', queryParams, `employee_archive_${Date.now()}.xlsx`)
}

function handleImportFile(file) {
  importFile.value = file.raw
}

function submitImport() {
  if (!importFile.value) {
    proxy.$modal.msgError('请先选择导入文件')
    return
  }
  const data = new FormData()
  data.append('file', importFile.value)
  data.append('updateSupport', updateSupport.value)
  importArchive(data).then((res) => {
    proxy.$modal.msgSuccess(res.msg || '导入成功')
    openImport.value = false
    importFile.value = null
    getList()
  })
}

function downloadTemplate() {
  proxy.download('employee/archive/importTemplate', {}, `employee_archive_template_${Date.now()}.xlsx`)
}

function parseFiles(files) {
  if (!files) {
    return []
  }
  return files.split(',').map(item => item.trim()).filter(Boolean).map((item) => {
    const name = item.slice(item.lastIndexOf('/') + 1)
    return {
      url: item,
      fullUrl: `${baseUrl}${item}`,
      name,
      isImage: /\.(png|jpe?g|gif|bmp|webp|svg)$/i.test(name)
    }
  })
}

loadOptions()
getList()
</script>

<style scoped>
.archive-preview-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.archive-preview-card {
  overflow: hidden;
  border: 1px solid var(--el-border-color-light);
  border-radius: 14px;
  background: var(--el-bg-color-page);
}

.archive-preview-image,
.archive-preview-file {
  width: 100%;
  height: 140px;
}

.archive-preview-file {
  display: grid;
  place-items: center;
  font-size: 34px;
  color: var(--el-color-primary);
  background: linear-gradient(135deg, #edf4ff 0%, #d9e8ff 100%);
}

.archive-preview-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
}

.archive-preview-meta span {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
