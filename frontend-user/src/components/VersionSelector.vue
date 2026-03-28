<template>
  <div class="version-selector">
    <div class="version-selector__header">
      <h4 class="version-selector__title">
        <IconVersion :size="18" />
        版本历史
      </h4>
      <div class="version-selector__filter">
        <el-input
          v-model="filterVersion"
          placeholder="搜索版本号"
          size="small"
          clearable
          style="width: 140px"
        />
      </div>
    </div>

    <div class="version-selector__list">
      <div
        v-for="version in filteredVersions"
        :key="version.id"
        class="version-item"
        :class="{ 'version-item--selected': selectedVersion?.id === version.id }"
        @click="selectVersion(version)"
      >
        <div class="version-item__main">
          <div class="version-item__header">
            <span class="version-item__number">v{{ version.versionNumber }}</span>
            <span v-if="isLatest(version)" class="version-item__badge">最新</span>
          </div>
          <div class="version-item__meta">
            <span class="version-item__date">
              <IconCalendar :size="12" />
              {{ formatDate(version.releaseDate) }}
            </span>
            <span class="version-item__size">
              <IconFile :size="12" />
              {{ version.fileSize }}
            </span>
          </div>
        </div>

        <div class="version-item__actions">
          <button 
            class="version-item__btn"
            :class="{ 'version-item__btn--loading': downloading === version.id }"
            :disabled="downloading === version.id"
            @click.stop="handleDownload(version)"
          >
            <IconLoading v-if="downloading === version.id" :size="16" />
            <IconDownload v-else :size="16" />
          </button>
        </div>
      </div>

      <div v-if="filteredVersions.length === 0" class="version-selector__empty">
        <IconEmpty :size="40" />
        <span>暂无版本</span>
      </div>
    </div>

    <!-- 版本详情弹窗 -->
    <el-dialog
      v-model="showDetail"
      :title="`v${selectedVersion?.versionNumber} 更新日志`"
      width="500px"
      :close-on-click-modal="true"
    >
      <div class="version-detail" v-if="selectedVersion">
        <div class="version-detail__info">
          <div class="version-detail__row">
            <span class="version-detail__label">版本号</span>
            <span class="version-detail__value">{{ selectedVersion.versionNumber }}</span>
          </div>
          <div class="version-detail__row">
            <span class="version-detail__label">发布日期</span>
            <span class="version-detail__value">{{ formatDate(selectedVersion.releaseDate) }}</span>
          </div>
          <div class="version-detail__row">
            <span class="version-detail__label">文件大小</span>
            <span class="version-detail__value">{{ selectedVersion.fileSize }}</span>
          </div>
          <div class="version-detail__row">
            <span class="version-detail__label">MD5</span>
            <span class="version-detail__value version-detail__value--mono">{{ selectedVersion.md5 }}</span>
          </div>
        </div>
        <div class="version-detail__changelog">
          <h5>更新内容</h5>
          <pre>{{ selectedVersion.changelog }}</pre>
        </div>
      </div>
      <template #footer>
        <el-button @click="showDetail = false">关闭</el-button>
        <el-button type="primary" @click="handleDownload(selectedVersion)" :loading="downloading === selectedVersion?.id">
          <IconDownload :size="16" />
          下载此版本
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { IconVersion, IconCalendar, IconFile, IconDownload, IconLoading, IconEmpty } from './icons'
import { downloadFile } from '@/api/app'
import { useUserStore } from '@/stores/user'
import { useDownloadStore } from '@/stores/download'

const props = defineProps({
  versions: {
    type: Array,
    default: () => []
  },
  appName: {
    type: String,
    default: ''
  }
})

const userStore = useUserStore()
const downloadStore = useDownloadStore()
const filterVersion = ref('')
const selectedVersion = ref(null)
const showDetail = ref(false)
const downloading = ref(null)

const filteredVersions = computed(() => {
  if (!filterVersion.value) return props.versions
  return props.versions.filter(v => 
    v.versionNumber.toLowerCase().includes(filterVersion.value.toLowerCase())
  )
})

const isLatest = (version) => {
  return props.versions.length > 0 && props.versions[0].id === version.id
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const selectVersion = (version) => {
  selectedVersion.value = version
  showDetail.value = true
}

const handleDownload = async (version) => {
  // 先检查登录状态
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再下载')
    userStore.openLoginDialog()
    return
  }

  downloading.value = version.id
  
  try {
    const url = downloadFile(version.id)
    await downloadStore.startDownload(
      version.id,
      props.appName || 'app',
      version.versionNumber,
      url
    )
    ElMessage.success('下载已开始')
  } catch (error) {
    if (error.message?.includes('401') || error.message?.includes('登录')) {
      userStore.openLoginDialog()
    } else {
      ElMessage.error('下载失败，请重试')
    }
  } finally {
    setTimeout(() => {
      downloading.value = null
    }, 1000)
  }
}
</script>

<style lang="scss" scoped>
.version-selector {
  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 16px;
  }

  &__title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
    margin: 0;
  }

  &__list {
    display: flex;
    flex-direction: column;
    gap: 10px;
    max-height: 400px;
    overflow-y: auto;
    padding-right: 4px;

    &::-webkit-scrollbar {
      width: 6px;
    }

    &::-webkit-scrollbar-track {
      background: #f1f5f9;
      border-radius: 3px;
    }

    &::-webkit-scrollbar-thumb {
      background: #cbd5e1;
      border-radius: 3px;

      &:hover {
        background: #94a3b8;
      }
    }
  }

  &__empty {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 12px;
    padding: 40px 20px;
    color: #94a3b8;
    font-size: 14px;
  }
}

.version-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: #ffffff;
    border-color: #cbd5e1;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  }

  &--selected {
    background: rgba(99, 102, 241, 0.08);
    border-color: #6366f1;
  }

  &__main {
    flex: 1;
  }

  &__header {
    display: flex;
    align-items: center;
    gap: 10px;
    margin-bottom: 6px;
  }

  &__number {
    font-size: 15px;
    font-weight: 600;
    color: #1e293b;
  }

  &__badge {
    padding: 2px 8px;
    font-size: 11px;
    font-weight: 500;
    color: white;
    background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    border-radius: 10px;
  }

  &__meta {
    display: flex;
    gap: 16px;
  }

  &__date,
  &__size {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #94a3b8;
  }

  &__btn {
    width: 40px;
    height: 40px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
    color: white;
    border: none;
    border-radius: 10px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover:not(:disabled) {
      background: linear-gradient(135deg, #818cf8 0%, #6366f1 100%);
      transform: scale(1.05);
    }

    &:disabled {
      opacity: 0.7;
      cursor: not-allowed;
    }
  }
}

.version-detail {
  &__info {
    display: flex;
    flex-direction: column;
    gap: 12px;
    padding: 16px;
    background: #f8fafc;
    border-radius: 12px;
    margin-bottom: 20px;
  }

  &__row {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  &__label {
    font-size: 13px;
    color: #64748b;
  }

  &__value {
    font-size: 14px;
    color: #1e293b;
    font-weight: 500;

    &--mono {
      font-family: monospace;
      font-size: 12px;
      word-break: break-all;
    }
  }

  &__changelog {
    h5 {
      font-size: 14px;
      font-weight: 600;
      color: #1e293b;
      margin: 0 0 12px 0;
    }

    pre {
      font-size: 13px;
      color: #64748b;
      line-height: 1.8;
      white-space: pre-wrap;
      word-break: break-word;
      margin: 0;
      padding: 16px;
      background: #f8fafc;
      border-radius: 10px;
    }
  }
}
</style>
