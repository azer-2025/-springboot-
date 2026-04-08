<template>
  <div v-loading="loading" class="obsidian-dashboard profile-view">
    <!-- Header Section -->
    <div class="obsidian-row header-row">
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">身份 // 个人终端</div>
          <h1 class="title-obsidian">个人<span class="user-highlight">中枢</span></h1>
          <p class="desc-obsidian">维护员工基础资料、头像与账号安全设置。前后台档案同步状态：就绪。</p>
          <div class="hero-actions-obsidian">
            <button class="btn-obsidian-primary" @click="loadData">强制同步档案</button>
          </div>
        </div>
      </div>

      <!-- Avatar Card -->
      <div class="obsidian-card avatar-card">
        <div class="avatar-panel-obsidian">
          <div class="avatar-ring">
            <el-avatar :src="avatarPreview" :size="100">
              {{ authStore.displayName.slice(0, 1) }}
            </el-avatar>
          </div>
          <div class="avatar-info">
            <h3>{{ authStore.displayName }}</h3>
            <p>{{ userForm.userName || '--' }}</p>
            <el-upload
              class="avatar-upload-obsidian"
              :action="`${baseApi}/system/user/profile/avatar`"
              :headers="uploadHeaders"
              :show-file-list="false"
              name="avatarfile"
              accept="image/*"
              :on-success="handleAvatarSuccess"
            >
              <button class="btn-obsidian-secondary small">更新头像</button>
            </el-upload>
          </div>
        </div>
      </div>
    </div>

    <!-- Forms Bento Grid -->
    <div class="obsidian-row bento-row">
      <!-- Account Info -->
      <div class="obsidian-card form-bento">
        <h3 class="bento-title">账户 // 账号资料</h3>
        <el-form :model="userForm" label-position="top" class="obsidian-form">
          <el-form-item label="用户名">
            <el-input v-model="userForm.userName" disabled class="obsidian-input" />
          </el-form-item>
          <el-form-item label="昵称">
            <el-input v-model="userForm.nickName" class="obsidian-input" />
          </el-form-item>
          <div class="form-grid-2">
            <el-form-item label="手机号">
              <el-input v-model="userForm.phonenumber" class="obsidian-input" />
            </el-form-item>
            <el-form-item label="性别">
              <el-select v-model="userForm.sex" class="obsidian-input">
                <el-option v-for="item in genderOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
          </div>
          <el-form-item label="邮箱">
            <el-input v-model="userForm.email" class="obsidian-input" />
          </el-form-item>
          <button class="btn-obsidian-primary w-full" @click="saveUserProfile">保存账号变更</button>
        </el-form>
      </div>

      <!-- Employee Profile -->
      <div class="obsidian-card form-bento span-2">
        <h3 class="bento-title">档案 // 员工档案</h3>
        <el-form :model="employeeForm" label-position="top" class="obsidian-form">
          <div class="form-grid-2">
            <el-form-item label="姓名">
              <el-input v-model="employeeForm.employeeName" class="obsidian-input" />
            </el-form-item>
            <el-form-item label="性别">
              <el-select v-model="employeeForm.gender" class="obsidian-input">
                <el-option v-for="item in genderOptions" :key="item.value" :label="item.label" :value="item.value" />
              </el-select>
            </el-form-item>
            <el-form-item label="手机">
              <el-input v-model="employeeForm.phoneNumber" class="obsidian-input" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="employeeForm.email" class="obsidian-input" />
            </el-form-item>
            <el-form-item label="学历">
              <el-input v-model="employeeForm.education" class="obsidian-input" />
            </el-form-item>
            <el-form-item label="生日">
              <el-date-picker v-model="employeeForm.birthday" type="date" value-format="YYYY-MM-DD" class="obsidian-input" />
            </el-form-item>
          </div>
          <el-form-item label="联系地址">
            <el-input v-model="employeeForm.address" class="obsidian-input" />
          </el-form-item>
          <el-form-item label="电子档案">
            <AttachmentGallery :files="employeeForm.archiveFiles" empty-text="管理员暂未上传电子档案" />
          </el-form-item>
          <button class="btn-obsidian-secondary" @click="saveEmployeeProfile">更新档案数据</button>
        </el-form>
      </div>
    </div>

    <!-- Security & Password -->
    <div class="obsidian-row">
      <div class="obsidian-card form-bento">
        <h3 class="bento-title">安全 // 密码修改</h3>
        <el-form :model="passwordForm" label-position="top" class="obsidian-form">
          <el-form-item label="旧密码">
            <el-input v-model="passwordForm.oldPassword" type="password" show-password class="obsidian-input" />
          </el-form-item>
          <div class="form-grid-2">
            <el-form-item label="新密码">
              <el-input v-model="passwordForm.newPassword" type="password" show-password class="obsidian-input" />
            </el-form-item>
            <el-form-item label="确认新密码">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password class="obsidian-input" />
            </el-form-item>
          </div>
          <button class="btn-obsidian-primary" @click="savePassword">执行密码更新</button>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getInfo, updatePassword, updateUserProfile } from '@/api/auth'
import { getPortalProfile, updatePortalProfile } from '@/api/portal'
import { genderOptions } from '@/constants/dicts'
import { useAuthStore } from '@/store/auth'
import { getToken } from '@/utils/auth'
import { resolveFileUrl } from '@/utils/format'
import AttachmentGallery from '@/components/AttachmentGallery.vue'

const authStore = useAuthStore()
const loading = ref(false)
const baseApi = import.meta.env.VITE_APP_BASE_API
const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${getToken()}`
}))

const userForm = reactive({
  userName: '',
  nickName: '',
  phonenumber: '',
  email: '',
  sex: '0',
  avatar: ''
})

const employeeForm = reactive({
  employeeName: '',
  gender: '0',
  phoneNumber: '',
  email: '',
  education: '',
  birthday: '',
  address: '',
  emergencyContact: '',
  emergencyPhone: '',
  archiveFiles: '',
  intro: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const avatarPreview = computed(() => resolveFileUrl(userForm.avatar) || authStore.avatar)

async function loadData() {
  loading.value = true
  try {
    const [userRes, portalRes] = await Promise.all([getInfo(), getPortalProfile()])
    Object.assign(userForm, userRes.user)
    Object.assign(employeeForm, portalRes.employee)
  } finally {
    loading.value = false
  }
}

async function saveUserProfile() {
  if (userForm.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(userForm.email)) {
    ElMessage.warning('邮箱格式不正确')
    return
  }
  if (userForm.phonenumber && !/^1\d{10}$/.test(userForm.phonenumber)) {
    ElMessage.warning('手机号格式不正确')
    return
  }
  await updateUserProfile(userForm)
  ElMessage.success('账号资料已更新')
  await authStore.fetchInfo()
}

async function saveEmployeeProfile() {
  if (employeeForm.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(employeeForm.email)) {
    ElMessage.warning('员工邮箱格式不正确')
    return
  }
  if (employeeForm.phoneNumber && !/^1\d{10}$/.test(employeeForm.phoneNumber)) {
    ElMessage.warning('员工手机号格式不正确')
    return
  }
  await updatePortalProfile(employeeForm)
  ElMessage.success('员工档案已更新')
}

async function savePassword() {
  if (!passwordForm.oldPassword || !passwordForm.newPassword) {
    ElMessage.warning('请完整填写密码信息')
    return
  }
  if (passwordForm.newPassword !== passwordForm.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  if (passwordForm.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于 6 位')
    return
  }
  await updatePassword({
    oldPassword: passwordForm.oldPassword,
    newPassword: passwordForm.newPassword
  })
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  ElMessage.success('密码修改成功')
}

async function handleAvatarSuccess(res) {
  userForm.avatar = res.imgUrl
  await authStore.fetchInfo()
  ElMessage.success('头像上传成功')
}

onMounted(loadData)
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
  background: #09090b; /* 极夜黑 */
  color: #ffffff; /* 纯白 */
  border: 1px solid rgba(255, 255, 255, 0.15); /* 极细银色描边 */
  padding: 14px 28px;
  border-radius: 14px; /* 大圆角 */
  font-weight: 800;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn-obsidian-primary:hover {
  background: #18181b;
  border-color: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.3), 0 0 15px rgba(255, 255, 255, 0.05);
}

.btn-obsidian-primary:active {
  transform: translateY(0);
}

.btn-obsidian-secondary {
  background: rgba(255, 255, 255, 0.03);
  color: rgba(255, 255, 255, 0.9);
  border: 1px solid rgba(255, 255, 255, 0.08);
  padding: 14px 28px;
  border-radius: 14px;
  font-weight: 700;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-obsidian-secondary:hover {
  background: rgba(255, 255, 255, 0.08);
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}
.btn-obsidian-secondary.small { padding: 8px 16px; font-size: 12px; }

.avatar-card { flex: 1; display: flex; align-items: center; justify-content: center; }
.avatar-panel-obsidian { text-align: center; }
.avatar-ring { 
  display: inline-block; padding: 4px; border-radius: 50%; 
  background: linear-gradient(135deg, #3b82f6, #8b5cf6); margin-bottom: 16px;
}
.avatar-info h3 { font-size: 20px; font-weight: 800; color: #fff; margin: 0 0 4px; }
.avatar-info p { font-size: 13px; color: #71717a; margin: 0 0 16px; }

/* --- Bento Grid --- */
.bento-row { height: auto; }
.form-bento { flex: 1; }
.span-2 { flex: 2; }
.bento-title { font-size: 12px; font-weight: 800; color: #fff; text-transform: uppercase; margin-bottom: 24px; letter-spacing: 1px; }

.obsidian-form :deep(.el-form-item__label) { color: #71717a; font-weight: 700; font-size: 11px; text-transform: uppercase; margin-bottom: 8px; }
.obsidian-input :deep(.el-input__wrapper), .obsidian-input :deep(.el-textarea__inner) {
  background: rgba(255,255,255,0.03) !important; box-shadow: 0 0 0 1px rgba(255,255,255,0.08) inset !important; border-radius: 12px; color: #fff !important;
}
.obsidian-input :deep(.el-input__inner) { color: #fff !important; }
.obsidian-input :deep(.is-focus) { box-shadow: 0 0 0 1px #3b82f6 inset !important; }

.form-grid-2 { display: grid; grid-template-columns: 1fr 1fr; gap: 0 20px; }
.w-full { width: 100%; }

@media (max-width: 1200px) {
  .obsidian-row { flex-direction: column; }
  .header-row { height: auto; }
}
</style>
