<template>
  <div class="app-container">
    <el-form ref="queryRef" :model="queryParams" :inline="true" v-show="showSearch">
      <el-form-item label="标题" prop="title">
        <el-input
          v-model="queryParams.title"
          placeholder="请输入建议标题"
          clearable
          style="width: 180px"
          @keyup.enter="getList"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" clearable style="width: 180px" placeholder="请选择">
          <el-option
            v-for="item in emp_suggestion_status"
            :key="item.value"
            :label="item.label"
            :value="item.value"
          />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="getList">搜索</el-button>
        <el-button icon="Refresh" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8">
      <el-col :span="1.5">
        <el-button
          type="primary"
          plain
          icon="Plus"
          @click="handleAdd"
          v-hasPermi="['employee:suggestion:add']"
        >
          新增
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="success"
          plain
          icon="Edit"
          :disabled="single"
          @click="handleEdit()"
          v-hasPermi="['employee:suggestion:edit']"
        >
          修改
        </el-button>
      </el-col>
      <el-col :span="1.5">
        <el-button
          type="danger"
          plain
          icon="Delete"
          :disabled="multiple"
          @click="handleDelete()"
          v-hasPermi="['employee:suggestion:remove']"
        >
          删除
        </el-button>
      </el-col>
      <right-toolbar v-model:showSearch="showSearch" @queryTable="getList" />
    </el-row>

    <el-table v-loading="loading" :data="suggestionList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="员工" align="center" prop="employeeName" width="120" />
      <el-table-column label="类型" align="center" prop="suggestionType" width="110">
        <template #default="scope">
          <dict-tag :options="emp_suggestion_type" :value="scope.row.suggestionType" />
        </template>
      </el-table-column>
      <el-table-column label="标题" align="center" prop="title" min-width="180" />
      <el-table-column label="内容" align="center" prop="content" :show-overflow-tooltip="true" />
      <el-table-column label="状态" align="center" prop="status" width="100">
        <template #default="scope">
          <dict-tag :options="emp_suggestion_status" :value="scope.row.status" />
        </template>
      </el-table-column>
      <el-table-column label="回复人" align="center" prop="replyBy" width="120" />
      <el-table-column label="操作" align="center" width="220">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '0'"
            link
            type="primary"
            icon="Edit"
            @click="handleEdit(scope.row)"
            v-hasPermi="['employee:suggestion:edit']"
          >
            修改
          </el-button>
          <el-button
            link
            type="primary"
            icon="ChatDotRound"
            @click="handleReply(scope.row)"
            v-hasPermi="['employee:suggestion:reply']"
          >
            回复
          </el-button>
          <el-button
            link
            type="danger"
            icon="Delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['employee:suggestion:remove']"
          >
            删除
          </el-button>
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

    <el-dialog v-model="editOpen" :title="editTitle" width="760px" append-to-body>
      <el-form ref="suggestionRef" :model="form" :rules="rules" label-width="88px">
        <el-row :gutter="16">
          <el-col :xs="24" :md="12">
            <el-form-item label="员工" prop="employeeId">
              <el-select v-model="form.employeeId" filterable style="width: 100%">
                <el-option
                  v-for="item in archiveOptions"
                  :key="item.employeeId"
                  :label="`${item.employeeName} / ${item.employeeNo}`"
                  :value="item.employeeId"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24" :md="12">
            <el-form-item label="建议类型" prop="suggestionType">
              <el-select v-model="form.suggestionType" style="width: 100%">
                <el-option
                  v-for="item in emp_suggestion_type"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="建议标题" prop="title">
              <el-input v-model="form.title" maxlength="100" show-word-limit />
            </el-form-item>
          </el-col>
          <el-col :xs="24">
            <el-form-item label="建议内容" prop="content">
              <el-input v-model="form.content" type="textarea" :rows="4" maxlength="500" show-word-limit />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitEditForm">确定</el-button>
          <el-button @click="editOpen = false">取消</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="replyOpen" title="回复建议" width="680px" append-to-body>
      <el-form ref="replyRef" :model="replyForm" :rules="replyRules" label-width="88px">
        <el-form-item label="建议标题">
          <el-input :model-value="replyForm.title" disabled />
        </el-form-item>
        <el-form-item label="建议内容">
          <el-input :model-value="replyForm.content" type="textarea" :rows="4" disabled />
        </el-form-item>
        <el-form-item label="处理状态" prop="status">
          <el-select v-model="replyForm.status" style="width: 100%">
            <el-option
              v-for="item in replyStatusOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="回复内容" prop="replyContent">
          <el-input v-model="replyForm.replyContent" type="textarea" :rows="4" maxlength="500" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button type="primary" @click="submitReplyForm">确定</el-button>
          <el-button @click="replyOpen = false">取消</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup name="EmployeeSuggestion">
import { listArchive } from '@/api/employee/archive'
import { addSuggestion, delSuggestion, getSuggestion, listSuggestion, replySuggestion, updateSuggestion } from '@/api/employee/suggestion'

const { proxy } = getCurrentInstance()
const { emp_suggestion_type, emp_suggestion_status } = proxy.useDict('emp_suggestion_type', 'emp_suggestion_status')

const showSearch = ref(true)
const loading = ref(false)
const suggestionList = ref([])
const archiveOptions = ref([])
const ids = ref([])
const single = ref(true)
const multiple = ref(true)
const total = ref(0)
const editOpen = ref(false)
const replyOpen = ref(false)
const editTitle = ref('')

const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  title: undefined,
  status: undefined
})

const form = reactive({
  suggestionId: undefined,
  employeeId: undefined,
  suggestionType: '',
  title: '',
  content: ''
})

const replyForm = reactive({
  suggestionId: undefined,
  title: '',
  content: '',
  status: '1',
  replyContent: ''
})

const rules = {
  employeeId: [{ required: true, message: '请选择员工', trigger: 'change' }],
  suggestionType: [{ required: true, message: '请选择建议类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入建议标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入建议内容', trigger: 'blur' }]
}

const replyRules = {
  status: [{ required: true, message: '请选择处理状态', trigger: 'change' }],
  replyContent: [{ required: true, message: '请输入回复内容', trigger: 'blur' }]
}

const replyStatusOptions = computed(() =>
  emp_suggestion_status.value.filter((item) => ['1', '2'].includes(String(item.value)))
)

function loadArchiveOptions() {
  listArchive({ pageNum: 1, pageSize: 1000 }).then((res) => {
    archiveOptions.value = res.rows || []
  })
}

function getList() {
  loading.value = true
  listSuggestion(queryParams)
    .then((res) => {
      suggestionList.value = res.rows || []
      total.value = res.total || 0
    })
    .finally(() => {
      loading.value = false
    })
}

function resetQuery() {
  queryParams.pageNum = 1
  queryParams.title = undefined
  queryParams.status = undefined
  proxy.resetForm('queryRef')
  getList()
}

function resetEditForm() {
  Object.assign(form, {
    suggestionId: undefined,
    employeeId: undefined,
    suggestionType: '',
    title: '',
    content: ''
  })
  proxy.resetForm('suggestionRef')
}

function resetReplyForm() {
  Object.assign(replyForm, {
    suggestionId: undefined,
    title: '',
    content: '',
    status: '1',
    replyContent: ''
  })
  proxy.resetForm('replyRef')
}

function handleSelectionChange(selection) {
  ids.value = selection.map((item) => item.suggestionId)
  single.value = selection.length !== 1
  multiple.value = !selection.length
}

function handleAdd() {
  resetEditForm()
  editTitle.value = '新增建议'
  editOpen.value = true
}

function handleEdit(row) {
  resetEditForm()
  const suggestionId = row?.suggestionId || ids.value[0]
  getSuggestion(suggestionId).then((res) => {
    Object.assign(form, res.data)
    editTitle.value = '修改建议'
    editOpen.value = true
  })
}

function submitEditForm() {
  proxy.$refs.suggestionRef.validate((valid) => {
    if (!valid) {
      return
    }
    const action = form.suggestionId ? updateSuggestion : addSuggestion
    action(form).then(() => {
      proxy.$modal.msgSuccess(form.suggestionId ? '修改成功' : '新增成功')
      editOpen.value = false
      getList()
    })
  })
}

function handleReply(row) {
  resetReplyForm()
  getSuggestion(row.suggestionId).then((res) => {
    Object.assign(replyForm, res.data, {
      status: ['1', '2'].includes(String(res.data.status)) ? String(res.data.status) : '1'
    })
    replyOpen.value = true
  })
}

function submitReplyForm() {
  proxy.$refs.replyRef.validate((valid) => {
    if (!valid) {
      return
    }
    replySuggestion(replyForm).then(() => {
      proxy.$modal.msgSuccess('回复成功')
      replyOpen.value = false
      getList()
    })
  })
}

function handleDelete(row) {
  const suggestionIds = row?.suggestionId || ids.value
  proxy.$modal.confirm('确认删除选中的建议记录吗？').then(() => delSuggestion(suggestionIds)).then(() => {
    proxy.$modal.msgSuccess('删除成功')
    getList()
  })
}

loadArchiveOptions()
getList()
</script>
