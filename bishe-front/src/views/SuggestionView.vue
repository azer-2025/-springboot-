<template>
  <div v-loading="loading" class="obsidian-dashboard suggestion-view">
    <!-- Header Section -->
    <div class="obsidian-row header-row">
      <div class="obsidian-card welcome-card">
        <div class="glow-effect"></div>
        <div class="card-inner">
          <div class="kicker-obsidian">中枢 // 改进链路</div>
          <h1 class="title-obsidian">意见<span class="user-highlight">反馈</span></h1>
          <p class="desc-obsidian">提交您的宝贵建议，共同构建更高效的云平台。所有反馈均将进入加密审核流。</p>
          <div class="hero-actions-obsidian">
            <button class="btn-obsidian-primary" @click="dialogVisible = true">
              <el-icon class="mr-8"><Edit /></el-icon>提交新建议
            </button>
          </div>
        </div>
      </div>

      <!-- Quick Stats -->
      <div class="status-matrix">
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>我的反馈</span>
            <el-icon><ChatLineRound /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ rows?.length || 0 }}</strong>
            <span class="unit">条</span>
          </div>
          <div class="mini-footer blue">全时段统计</div>
        </div>
        <div class="obsidian-card mini-stat">
          <div class="mini-header">
            <span>采纳率</span>
            <el-icon><Medal /></el-icon>
          </div>
          <div class="mini-body">
            <strong>{{ adoptionRate || 0 }}</strong>
            <span class="unit">%</span>
          </div>
          <div class="mini-footer success">正向贡献值</div>
        </div>
      </div>
    </div>

    <!-- Masonry Feed Grid -->
    <div class="obsidian-row">
      <div class="obsidian-card feed-card">
        <div class="tab-header-obsidian">
          <h3>反馈日志 // 时序流</h3>
          <div class="filter-pills">
            <span class="pill" :class="{ active: activeFilter === 'all' }" @click="activeFilter = 'all'">全部</span>
            <span class="pill" :class="{ active: activeFilter === '0' }" @click="activeFilter = '0'">处理中</span>
            <span class="pill" :class="{ active: activeFilter === '1' }" @click="activeFilter = '1'">已归档</span>
          </div>
        </div>

        <div v-if="filteredRows && filteredRows.length > 0" class="suggestion-grid">
          <div v-for="item in filteredRows" :key="item.suggestionId" class="suggestion-box">
            <div class="s-header">
              <span class="s-type">{{ getTypeName(item.suggestionType) }}</span>
              <StatusTag :map="suggestionStatusMap" :value="item.status" />
            </div>
            <h4 class="s-title">{{ item.title }}</h4>
            <p class="s-content">{{ item.content }}</p>
            <div class="s-footer">
              <span class="s-date">{{ item.createTime }}</span>
              <el-button v-if="String(item.status) === '0'" link type="danger" size="small" @click="handleDelete(item)">
                撤回
              </el-button>
            </div>
          </div>
        </div>
        <div v-else class="empty-state-suggestion">
          <div class="empty-icon">
            <el-icon :size="48"><ChatSquare /></el-icon>
            <div class="glow-orb"></div>
          </div>
          <p>当前暂无反馈记录</p>
          <button class="btn-obsidian-action-glow mt-16" @click="dialogVisible = true">
            立即发起首条建议
          </button>
        </div>
      </div>
    </div>

    <!-- Create Dialog -->
    <el-dialog 
      v-model="dialogVisible" 
      title="发起新提议 // 协作请求" 
      width="640px"
      class="obsidian-terminal-dialog"
      :show-close="false"
    >
      <div class="terminal-body">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
          <div class="terminal-title-input">
            <el-input 
              v-model="form.title" 
              placeholder="简述您的核心建议..." 
              maxlength="100"
            />
          </div>
          <div class="terminal-meta-row">
            <span class="meta-label">类别:</span>
            <div class="type-pills">
              <div 
                v-for="opt in suggestionTypeOptions" 
                :key="opt.value" 
                class="type-pill" 
                :class="{ active: form.suggestionType === opt.value }"
                @click="form.suggestionType = opt.value"
              >
                {{ opt.label }}
              </div>
            </div>
          </div>
          <div class="terminal-content-area">
            <el-input
              v-model="form.content"
              type="textarea"
              :rows="6"
              placeholder="请详细描述该提议的背景、痛点及预期的解决方案..."
              maxlength="500"
              show-word-limit
            />
          </div>
        </el-form>
      </div>
      <template #footer>
        <div class="terminal-footer">
          <div class="shortcut-hint">按 <kbd>ESC</kbd> 退出</div>
          <div class="footer-actions">
            <button class="btn-ghost-obsidian" @click="dialogVisible = false">丢弃</button>
            <button class="btn-primary-obsidian-pulse" @click="handleSubmit">
              立即提交请求
            </button>
          </div>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createSuggestion, deleteSuggestion, getSuggestionList } from '@/api/portal'
import { suggestionStatusMap, suggestionTypeOptions } from '@/constants/dicts'
import { Edit, ChatLineRound, Medal, ChatSquare } from '@element-plus/icons-vue'
import StatusTag from '@/components/StatusTag.vue'

const loading = ref(false)
const dialogVisible = ref(false)
const activeFilter = ref('all')
const rows = ref([])
const formRef = ref()

const form = reactive({
  title: '',
  suggestionType: '1',
  content: ''
})

const rules = {
  suggestionType: [{ required: true, message: '请选择建议类型', trigger: 'change' }],
  title: [{ required: true, message: '标题是必须的', trigger: 'blur' }],
  content: [{ required: true, message: '内容是必须的', trigger: 'blur' }]
}

const adoptionRate = computed(() => {
  if (!rows.value || rows.value.length === 0) return '0'
  const adopted = rows.value.filter(r => String(r.status) === '1').length
  return ((adopted / rows.value.length) * 100).toFixed(0)
})

const filteredRows = computed(() => {
  const data = rows.value || []
  if (activeFilter.value === 'all') return data
  return data.filter(item => String(item.status) === activeFilter.value)
})

function getTypeName(val) {
  return suggestionTypeOptions.find(o => o.value === String(val))?.label || '其他'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getSuggestionList()
    rows.value = res.rows || []
  } finally {
    loading.value = false
  }
}

async function handleSubmit() {
  await formRef.value.validate()
  await createSuggestion(form)
  ElMessage.success('建议已同步至中枢')
  dialogVisible.value = false
  form.title = ''
  form.suggestionType = '1'
  form.content = ''
  loadData()
}

async function handleDelete(item) {
  await ElMessageBox.confirm('确定要撤回该条反馈吗？', '操作确认', {
    confirmButtonText: '撤回',
    cancelButtonText: '取消',
    type: 'warning',
    roundButton: true
  })
  await deleteSuggestion(item.suggestionId)
  ElMessage.success('已从序列中移除')
  loadData()
}

onMounted(loadData)
</script>

<style scoped>
.obsidian-dashboard { max-width: 1400px; margin: 0 auto; display: flex; flex-direction: column; gap: 24px; }
.obsidian-row { display: flex; gap: 24px; }
.obsidian-card { background: #18181b; border: 1px solid rgba(255, 255, 255, 0.08); border-radius: 20px; padding: 32px; position: relative; overflow: hidden; }
.header-row { height: 320px; }
.welcome-card { flex: 2; display: flex; align-items: center; background: linear-gradient(135deg, #18181b 0%, #09090b 100%); }
.glow-effect { position: absolute; top: -50%; left: -50%; width: 200%; height: 200%; background: radial-gradient(circle at center, rgba(59, 130, 246, 0.05) 0%, transparent 50%); pointer-events: none; }
.kicker-obsidian { font-size: 10px; font-weight: 800; color: #3b82f6; letter-spacing: 2px; margin-bottom: 16px; }
.title-obsidian { font-size: 48px; font-weight: 900; line-height: 1.1; letter-spacing: -2px; margin: 0 0 20px; color: #fff; }
.user-highlight { color: #3b82f6; text-shadow: 0 0 20px rgba(59, 130, 246, 0.3); }
.desc-obsidian { font-size: 15px; color: #71717a; max-width: 460px; line-height: 1.6; margin-bottom: 32px; }
.btn-obsidian-primary { background: #fff; color: #000; border: none; padding: 12px 28px; border-radius: 10px; font-weight: 700; font-size: 14px; cursor: pointer; display: flex; align-items: center; transition: all 0.2s; }
.btn-obsidian-primary:hover { background: #e4e4e7; transform: translateY(-1px); }
.status-matrix { flex: 1; display: flex; flex-direction: column; gap: 24px; }
.mini-stat { flex: 1; padding: 24px; display: flex; flex-direction: column; justify-content: space-between; }
.mini-header { display: flex; justify-content: space-between; font-size: 10px; font-weight: 800; color: #71717a; letter-spacing: 1px; }
.mini-body { display: flex; align-items: baseline; gap: 4px; color: #fff; }
.mini-body strong { font-size: 32px; font-weight: 900; letter-spacing: -1px; }
.mini-footer { font-size: 11px; font-weight: 700; }
.mini-footer.blue { color: #3b82f6; }
.mini-footer.success { color: #22c55e; }
.feed-card { flex: 1; min-height: 500px; }
.tab-header-obsidian { display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px; }
.tab-header-obsidian h3 { font-size: 14px; font-weight: 800; color: #fff; letter-spacing: 0.5px; margin: 0; }
.filter-pills { display: flex; gap: 8px; background: rgba(255,255,255,0.03); padding: 4px; border-radius: 10px; }
.pill { padding: 6px 16px; font-size: 12px; font-weight: 700; color: #71717a; border-radius: 6px; cursor: pointer; transition: all 0.2s; }
.pill.active { background: #3b82f6; color: #fff; box-shadow: 0 4px 12px rgba(59, 130, 246, 0.2); }
.suggestion-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 20px; }
.suggestion-box { background: rgba(255,255,255,0.02); border: 1px solid rgba(255,255,255,0.05); border-radius: 16px; padding: 24px; transition: all 0.3s ease; }
.suggestion-box:hover { border-color: rgba(255,255,255,0.15); background: rgba(255,255,255,0.04); transform: translateY(-4px); }
.s-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.s-type { font-size: 10px; font-weight: 800; color: #3b82f6; background: rgba(59, 130, 246, 0.1); padding: 4px 10px; border-radius: 99px; }
.s-title { font-size: 16px; font-weight: 800; color: #fff; margin: 0 0 12px; line-height: 1.4; }
.s-content { font-size: 13px; color: #a1a1aa; line-height: 1.6; margin-bottom: 20px; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; overflow: hidden; }
.s-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 16px; border-top: 1px solid rgba(255,255,255,0.03); }
.s-date { font-size: 11px; font-weight: 600; color: #52525b; }
.empty-state-suggestion { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 80px 0; color: #71717a; }
.empty-icon { position: relative; margin-bottom: 20px; }
.glow-orb { position: absolute; top: 50%; left: 50%; width: 60px; height: 60px; background: #3b82f6; filter: blur(40px); opacity: 0.2; transform: translate(-50%, -50%); }
.btn-obsidian-action-glow { background: rgba(59, 130, 246, 0.05); border: 1px solid rgba(59, 130, 246, 0.2); color: #3b82f6; padding: 12px 32px; border-radius: 12px; font-size: 14px; font-weight: 800; cursor: pointer; transition: all 0.3s; box-shadow: 0 0 20px rgba(59, 130, 246, 0.1); }
.btn-obsidian-action-glow:hover { background: #3b82f6; color: #fff; border-color: #3b82f6; transform: translateY(-2px); box-shadow: 0 0 30px rgba(59, 130, 246, 0.4); }
:deep(.obsidian-terminal-dialog) { background: #0c0c0e !important; border: 1px solid rgba(255, 255, 255, 0.1); border-radius: 24px; box-shadow: 0 30px 100px rgba(0,0,0,0.8); }
.terminal-body { padding: 40px 40px 20px; }
.terminal-title-input :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.03) !important;
  box-shadow: 0 0 0 1px rgba(255, 255, 255, 0.08) inset !important;
  border-radius: 12px !important;
  padding: 12px 16px !important;
  transition: all 0.2s ease;
}
.terminal-title-input :deep(.el-input__inner) {
  font-size: 18px !important;
  font-weight: 700 !important;
  color: #fff !important;
  height: auto !important;
  line-height: 1.4 !important;
}
.terminal-title-input :deep(.is-focus) {
  box-shadow: 0 0 0 1px #3b82f6 inset !important;
}
.terminal-meta-row { display: flex; align-items: center; gap: 16px; margin: 24px 0; }
.meta-label { font-size: 12px; font-weight: 800; color: #52525b; text-transform: uppercase; }
.type-pills { display: flex; gap: 8px; }
.type-pill { padding: 6px 14px; border-radius: 99px; font-size: 12px; font-weight: 700; color: #71717a; background: rgba(255,255,255,0.03); border: 1px solid rgba(255,255,255,0.05); cursor: pointer; transition: all 0.2s; }
.type-pill.active { background: #3b82f6; color: #fff; border-color: #3b82f6; box-shadow: 0 0 15px rgba(59, 130, 246, 0.4); }
.terminal-content-area :deep(.el-textarea__inner) { background: rgba(255,255,255,0.02) !important; border: 1px solid rgba(255,255,255,0.05) !important; border-radius: 16px !important; padding: 20px !important; font-size: 15px !important; color: #a1a1aa !important; line-height: 1.6 !important; }
.terminal-footer { display: flex; justify-content: space-between; align-items: center; padding: 0 40px 40px; }
.shortcut-hint { font-size: 11px; font-weight: 700; color: #3f3f46; letter-spacing: 1px; }
.shortcut-hint kbd { background: #18181b; padding: 2px 6px; border-radius: 4px; border: 1px solid #27272a; margin: 0 4px; }
.footer-actions { display: flex; gap: 16px; }
.btn-ghost-obsidian { background: transparent; color: #71717a; border: none; font-weight: 700; cursor: pointer; padding: 0 16px; }
.btn-ghost-obsidian:hover { color: #fff; }
.btn-primary-obsidian-pulse { background: #3b82f6; color: #fff; border: none; padding: 12px 32px; border-radius: 12px; font-weight: 800; font-size: 14px; cursor: pointer; box-shadow: 0 0 20px rgba(59, 130, 246, 0.4); transition: all 0.2s; }
.btn-primary-obsidian-pulse:hover { transform: translateY(-2px); box-shadow: 0 0 30px rgba(59, 130, 246, 0.6); }

@media (max-width: 1200px) { .obsidian-row { flex-direction: column; } .header-row { height: auto; } }
</style>
