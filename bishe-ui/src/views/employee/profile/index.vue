<template>
  <div class="app-container">
    <el-row :gutter="18">
      <el-col :xs="24" :lg="8">
        <el-card class="profile-side" shadow="never">
          <user-avatar />
          <h3>{{ profile.employee?.employeeName || profile.user?.nickName }}</h3>
          <p>{{ profile.employee?.employeeNo }}</p>
          <el-tag type="success" effect="light">{{ employeeStatusLabel }}</el-tag>
          <div class="meta-list">
            <span>所属部门</span>
            <strong>{{ profile.employee?.deptName || '-' }}</strong>
            <span>所属岗位</span>
            <strong>{{ profile.employee?.postName || '-' }}</strong>
            <span>登录账号</span>
            <strong>{{ profile.user?.userName || '-' }}</strong>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="16">
        <el-card shadow="never">
          <template #header>个人信息管理</template>
          <el-form ref="profileRef" :model="form" :rules="rules" label-width="96px">
            <el-row :gutter="16">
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
                <el-form-item label="学历">
                  <el-input v-model="form.education" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="生日">
                  <el-date-picker v-model="form.birthday" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
                </el-form-item>
              </el-col>
              <el-col :xs="24">
                <el-form-item label="联系地址">
                  <el-input v-model="form.address" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="紧急联系人">
                  <el-input v-model="form.emergencyContact" />
                </el-form-item>
              </el-col>
              <el-col :xs="24" :md="12">
                <el-form-item label="紧急电话">
                  <el-input v-model="form.emergencyPhone" />
                </el-form-item>
              </el-col>
              <el-col :xs="24">
                <el-form-item label="个人简介">
                  <el-input v-model="form.intro" type="textarea" :rows="4" />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item>
              <el-button type="primary" @click="submitForm">保存信息</el-button>
              <el-button @click="goPassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup name="EmployeeProfile">
import { getPortalProfile, updatePortalProfile } from '@/api/employee/portal'
import UserAvatar from '@/views/system/user/profile/userAvatar.vue'

const { proxy } = getCurrentInstance()
const router = useRouter()
const { sys_user_sex, emp_employee_status } = proxy.useDict('sys_user_sex', 'emp_employee_status')

const profile = ref({})
const form = reactive({
  employeeName: '',
  gender: '2',
  phoneNumber: '',
  email: '',
  education: '',
  birthday: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  intro: ''
})

const rules = {
  employeeName: [{ required: true, message: '请输入员工姓名', trigger: 'blur' }],
  phoneNumber: [{ required: true, message: '请输入手机号', trigger: 'blur' }]
}

const employeeStatusLabel = computed(() => {
  const current = emp_employee_status.value.find(item => item.value === profile.value.employee?.status)
  return current ? current.label : '未建档'
})

function getData() {
  getPortalProfile().then((res) => {
    profile.value = res.data
    Object.assign(form, res.data.employee || {})
  })
}

function submitForm() {
  proxy.$refs.profileRef.validate((valid) => {
    if (!valid) {
      return
    }
    updatePortalProfile(form).then(() => {
      proxy.$modal.msgSuccess('保存成功')
      getData()
    })
  })
}

function goPassword() {
  router.push({ name: 'Profile', params: { activeTab: 'resetPwd' } })
}

getData()
</script>

<style scoped lang="scss">
.profile-side {
  text-align: center;
}

.profile-side h3 {
  margin: 12px 0 4px;
  color: #0f172a;
}

.profile-side p {
  margin: 0 0 12px;
  color: #64748b;
}

.meta-list {
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
  margin-top: 18px;
  text-align: left;
}

.meta-list span {
  color: #94a3b8;
  font-size: 12px;
}

.meta-list strong {
  color: #1e293b;
  font-size: 14px;
}
</style>
