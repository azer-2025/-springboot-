<template>
  <div class="attachment-gallery-obsidian">
    <!-- 有文件时的展示状态 -->
    <div v-if="fileList.length > 0" class="file-grid-obsidian">
      <div v-for="(file, index) in fileList" :key="index" class="file-card-obsidian" @click="handlePreview(file)">
        <div class="file-icon-box">
          <el-icon :size="24"><Document /></el-icon>
        </div>
        <div class="file-info-obsidian">
          <span class="file-name">{{ getFileName(file) }}</span>
          <span class="file-meta">点击查看详情</span>
        </div>
      </div>
    </div>

    <!-- 空状态 (重灾区优化) -->
    <div v-else class="empty-state-obsidian">
      <div class="empty-icon-glow">
        <el-icon :size="40"><FolderOpened /></el-icon>
        <div class="orb-glow"></div>
      </div>
      <p class="empty-text">{{ emptyText || '暂无电子档案数据' }}</p>
      <span class="empty-hint">所有上传的文档将在此处安全加密展示</span>
    </div>

    <!-- 预览弹窗适配暗黑模式 -->
    <el-dialog v-model="previewVisible" title="档案预览 // 内容详情" width="80%" class="obsidian-dialog">
      <div class="preview-content-obsidian">
        <img v-if="isImage(previewUrl)" :src="previewUrl" class="preview-img" />
        <div v-else class="no-preview">
          <div class="warning-icon-glow">
            <el-icon :size="64"><Warning /></el-icon>
            <div class="orb-glow-purple"></div>
          </div>
          <p class="no-preview-text">该文件格式暂不支持直接预览</p>
          <p class="no-preview-sub">您可以点击下方按钮下载至本地进行离线查看</p>
          <a :href="previewUrl" target="_blank" class="btn-obsidian-primary mt-32">
            <el-icon class="mr-8"><Download /></el-icon> 下载到本地查看
          </a>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { Document, FolderOpened, Warning } from '@element-plus/icons-vue'
import { resolveFileUrl } from '@/utils/format'

const props = defineProps({
  files: {
    type: String,
    default: ''
  },
  emptyText: {
    type: String,
    default: ''
  }
})

const fileList = computed(() => {
  if (!props.files) return []
  return props.files.split(',').filter(Boolean)
})

const previewVisible = ref(false)
const previewUrl = ref('')

function getFileName(url) {
  if (!url) return 'Unknown File'
  const parts = url.split('/')
  return parts[parts.length - 1]
}

function isImage(url) {
  return /\.(jpg|jpeg|png|gif|webp)$/i.test(url)
}

function handlePreview(file) {
  previewUrl.value = resolveFileUrl(file)
  previewVisible.ref = true // 修正原有的 .ref 错误（应为 .value）
  previewVisible.value = true
}
</script>

<style scoped>
.attachment-gallery-obsidian {
  width: 100%;
}

/* --- 文件网格 --- */
.file-grid-obsidian {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.file-card-obsidian {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.file-card-obsidian:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: #3b82f6;
  transform: translateY(-2px);
}

.file-icon-box {
  width: 44px;
  height: 44px;
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.file-info-obsidian {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.file-name {
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  white-space: nowrap;
  text-overflow: ellipsis;
  overflow: hidden;
}

.file-meta {
  font-size: 11px;
  color: #71717a;
  margin-top: 2px;
}

/* --- 空状态 (重点优化) --- */
.empty-state-obsidian {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 0;
  background: rgba(255, 255, 255, 0.01);
  border: 1px dashed rgba(255, 255, 255, 0.08);
  border-radius: 20px;
}

.empty-icon-glow {
  position: relative;
  margin-bottom: 24px;
  color: #3f3f46;
}

.orb-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 60px;
  height: 60px;
  background: #3b82f6;
  filter: blur(40px);
  opacity: 0.2;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.empty-text {
  font-size: 15px;
  font-weight: 600;
  color: #a1a1aa;
  margin: 0 0 8px;
}

.empty-hint {
  font-size: 12px;
  color: #52525b;
}

/* --- 预览适配 --- */
.preview-content-obsidian {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
  padding: 40px;
}

.preview-img {
  max-width: 100%;
  border-radius: 16px;
  box-shadow: 0 30px 70px rgba(0,0,0,0.6);
  border: 1px solid rgba(255,255,255,0.1);
}

.no-preview {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.warning-icon-glow {
  position: relative;
  margin-bottom: 32px;
  color: #3f3f46;
}

.orb-glow-purple {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 100px;
  height: 100px;
  background: #8b5cf6;
  filter: blur(50px);
  opacity: 0.15;
  transform: translate(-50%, -50%);
  pointer-events: none;
}

.no-preview-text {
  font-size: 18px;
  font-weight: 800;
  color: #fff;
  margin: 0 0 12px;
}

.no-preview-sub {
  font-size: 14px;
  color: #71717a;
  max-width: 320px;
  line-height: 1.6;
}

.btn-obsidian-primary {
  background: #09090b;
  color: #fff;
  border: 1px solid rgba(255,255,255,0.1);
  padding: 14px 32px;
  border-radius: 12px;
  font-weight: 700;
  font-size: 14px;
  text-decoration: none;
  display: inline-flex;
  align-items: center;
  transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
  box-shadow: 0 4px 12px rgba(0,0,0,0.3);
}

.btn-obsidian-primary:hover {
  background: #18181b;
  border-color: rgba(255,255,255,0.3);
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(0,0,0,0.4), 0 0 20px rgba(139, 92, 246, 0.1);
}

.mt-32 { margin-top: 32px; }
.mr-8 { margin-right: 8px; }
</style>

<style>
/* 弹窗全局暗黑适配 */
.obsidian-dialog {
  background: #09090b !important;
  border: 1px solid rgba(255, 255, 255, 0.1) !important;
  border-radius: 24px !important;
}
.obsidian-dialog .el-dialog__title {
  color: #fff !important;
  font-weight: 900 !important;
  font-size: 18px !important;
  letter-spacing: -0.5px;
}
.obsidian-dialog .el-dialog__headerbtn .el-dialog__close {
  color: #71717a !important;
}
.obsidian-dialog .el-dialog__headerbtn:hover .el-dialog__close {
  color: #fff !important;
}
</style>
