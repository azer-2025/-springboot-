<template>
  <div v-loading="loading" class="notice-center-page">
    <section class="notice-hero">
      <div>
        <p class="notice-kicker">NOTICE STREAM // 同步公告中心</p>
        <h1>通知公告</h1>
        <p class="notice-subtitle">集中查看管理员发布的公告与通知，默认展示系统内正常状态的最新消息。</p>
      </div>
      <div class="notice-metrics">
        <div class="metric-card">
          <span>当前可读</span>
          <strong>{{ noticeRows.length }}</strong>
        </div>
        <div class="metric-card">
          <span>最近更新</span>
          <strong>{{ latestNoticeDate }}</strong>
        </div>
      </div>
    </section>

    <section class="notice-workbench">
      <div class="notice-sidebar obsidian-card">
        <div class="toolbar-row">
          <el-input
            v-model.trim="keyword"
            placeholder="搜索公告标题"
            clearable
          />
          <div class="type-switch">
            <button
              v-for="item in typeOptions"
              :key="item.value"
              type="button"
              class="type-chip"
              :class="{ active: activeType === item.value }"
              @click="activeType = item.value"
            >
              {{ item.label }}
            </button>
          </div>
        </div>

        <div v-if="filteredNotices.length" class="notice-list">
          <button
            v-for="item in filteredNotices"
            :key="item.noticeId"
            type="button"
            class="notice-item"
            :class="{ active: activeNotice?.noticeId === item.noticeId }"
            @click="activeNoticeId = item.noticeId"
          >
            <div class="notice-item-head">
              <span class="notice-type" :class="typeClass(item.noticeType)">{{ typeLabel(item.noticeType) }}</span>
              <span class="notice-date">{{ formatDate(item.createTime) }}</span>
            </div>
            <strong>{{ item.noticeTitle }}</strong>
            <p>{{ excerpt(item.noticeContent) }}</p>
          </button>
        </div>
        <div v-else class="notice-empty">
          <strong>暂无可读公告</strong>
          <p>管理员发布新的通知后，这里会自动同步。</p>
        </div>
      </div>

      <article class="notice-detail obsidian-card">
        <template v-if="activeNotice">
          <div class="detail-head">
            <div class="detail-meta">
              <span class="notice-type large" :class="typeClass(activeNotice.noticeType)">{{ typeLabel(activeNotice.noticeType) }}</span>
              <span>{{ formatDate(activeNotice.createTime, true) }}</span>
              <span>发布人：{{ activeNotice.createBy || 'admin' }}</span>
            </div>
            <h2>{{ activeNotice.noticeTitle }}</h2>
          </div>

          <div class="detail-content" v-html="activeNotice.noticeContent || '<p>暂无内容</p>'"></div>
        </template>
        <div v-else class="notice-empty detail-empty">
          <strong>还没有选中公告</strong>
          <p>从左侧列表选择一条公告即可查看详情。</p>
        </div>
      </article>
    </section>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getNoticeList } from '@/api/portal'
import { formatDate } from '@/utils/format'

const loading = ref(false)
const keyword = ref('')
const activeType = ref('all')
const activeNoticeId = ref(null)
const noticeRows = ref([])

const typeOptions = [
  { label: '全部', value: 'all' },
  { label: '通知', value: '1' },
  { label: '公告', value: '2' }
]

const filteredNotices = computed(() => {
  const q = keyword.value.toLowerCase()
  return noticeRows.value.filter(item => {
    const matchType = activeType.value === 'all' || item.noticeType === activeType.value
    const matchKeyword = !q || String(item.noticeTitle || '').toLowerCase().includes(q)
    return matchType && matchKeyword
  })
})

const activeNotice = computed(() => {
  return filteredNotices.value.find(item => item.noticeId === activeNoticeId.value) || filteredNotices.value[0] || null
})

const latestNoticeDate = computed(() => {
  return noticeRows.value[0]?.createTime ? formatDate(noticeRows.value[0].createTime) : '--'
})

function typeLabel(type) {
  return type === '2' ? '公告' : '通知'
}

function typeClass(type) {
  return type === '2' ? 'type-announcement' : 'type-notice'
}

function excerpt(content) {
  const plain = String(content || '')
    .replace(/<[^>]+>/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
  return plain || '暂无内容摘要'
}

async function loadData() {
  loading.value = true
  try {
    const res = await getNoticeList({ pageNum: 1, pageSize: 100 })
    noticeRows.value = (res.rows || []).slice().sort((a, b) => {
      const left = new Date(b.createTime || 0).getTime()
      const right = new Date(a.createTime || 0).getTime()
      return left - right
    })
    activeNoticeId.value = noticeRows.value[0]?.noticeId ?? null
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<style scoped>
.notice-center-page {
  max-width: 1400px;
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.obsidian-card {
  background: rgba(24, 24, 27, 0.94);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  box-shadow: 0 20px 50px rgba(0, 0, 0, 0.24);
}

.notice-hero {
  display: flex;
  align-items: stretch;
  justify-content: space-between;
  gap: 24px;
  padding: 32px;
  background: linear-gradient(135deg, rgba(24, 24, 27, 0.98) 0%, rgba(9, 9, 11, 0.98) 100%);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 28px;
}

.notice-kicker {
  margin: 0 0 14px;
  font-size: 11px;
  font-weight: 800;
  letter-spacing: 2px;
  color: #3b82f6;
}

.notice-hero h1 {
  margin: 0;
  font-size: 44px;
  line-height: 1;
  letter-spacing: -2px;
}

.notice-subtitle {
  max-width: 620px;
  margin: 16px 0 0;
  color: #a1a1aa;
  font-size: 15px;
  line-height: 1.7;
}

.notice-metrics {
  display: grid;
  grid-template-columns: repeat(2, minmax(160px, 1fr));
  gap: 16px;
}

.metric-card {
  min-width: 160px;
  padding: 22px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.metric-card span {
  display: block;
  font-size: 11px;
  font-weight: 700;
  color: #71717a;
  margin-bottom: 12px;
}

.metric-card strong {
  font-size: 24px;
  font-weight: 900;
  color: #fff;
}

.notice-workbench {
  display: grid;
  grid-template-columns: 420px minmax(0, 1fr);
  gap: 24px;
  min-height: 680px;
}

.notice-sidebar,
.notice-detail {
  padding: 24px;
}

.toolbar-row {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.type-switch {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.type-chip {
  border: 1px solid rgba(255, 255, 255, 0.08);
  background: rgba(255, 255, 255, 0.03);
  color: #a1a1aa;
  border-radius: 999px;
  padding: 8px 14px;
  font-size: 12px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}

.type-chip.active,
.type-chip:hover {
  border-color: rgba(59, 130, 246, 0.5);
  color: #fff;
  background: rgba(59, 130, 246, 0.14);
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 560px;
  overflow-y: auto;
  padding-right: 4px;
}

.notice-item {
  width: 100%;
  text-align: left;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 18px;
  padding: 18px;
  color: inherit;
  cursor: pointer;
  transition: all 0.2s ease;
}

.notice-item:hover,
.notice-item.active {
  border-color: rgba(59, 130, 246, 0.4);
  background: rgba(59, 130, 246, 0.08);
}

.notice-item-head,
.detail-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.notice-type {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 56px;
  height: 26px;
  padding: 0 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 800;
}

.notice-type.large {
  height: 30px;
  font-size: 13px;
}

.type-notice {
  background: rgba(59, 130, 246, 0.14);
  color: #60a5fa;
}

.type-announcement {
  background: rgba(16, 185, 129, 0.14);
  color: #34d399;
}

.notice-date,
.detail-meta span:not(.notice-type) {
  color: #71717a;
  font-size: 12px;
  font-weight: 600;
}

.notice-item strong {
  display: block;
  margin-top: 12px;
  font-size: 16px;
  line-height: 1.5;
  color: #fff;
}

.notice-item p {
  margin: 10px 0 0;
  color: #a1a1aa;
  font-size: 13px;
  line-height: 1.7;
}

.detail-head {
  padding-bottom: 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.detail-head h2 {
  margin: 16px 0 0;
  font-size: 30px;
  line-height: 1.3;
  letter-spacing: -1px;
}

.detail-content {
  padding-top: 24px;
  color: #d4d4d8;
  line-height: 1.9;
  font-size: 15px;
}

.detail-content :deep(p) {
  margin: 0 0 16px;
}

.detail-content :deep(img) {
  max-width: 100%;
}

.notice-empty {
  min-height: 220px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  color: #71717a;
}

.notice-empty strong {
  color: #fff;
  font-size: 18px;
  margin-bottom: 10px;
}

.detail-empty {
  min-height: 520px;
}

@media (max-width: 1100px) {
  .notice-workbench {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .notice-hero {
    flex-direction: column;
    padding: 24px;
  }

  .notice-hero h1 {
    font-size: 34px;
  }

  .notice-metrics {
    grid-template-columns: 1fr;
  }
}
</style>
