<template>
  <div class="download-progress" v-if="visible">
    <div class="download-progress__header">
      <h4 class="download-progress__title">
        <IconDownload :size="18" />
        下载管理
        <span v-if="activeCount > 0" class="download-progress__badge">{{ activeCount }}</span>
      </h4>
      <div class="download-progress__actions">
        <button 
          v-if="hasCompleted" 
          class="download-progress__clear" 
          @click="$emit('clear')"
          title="清除已完成"
        >
          清除
        </button>
        <button class="download-progress__close" @click="$emit('close')">
          <IconClose :size="18" />
        </button>
      </div>
    </div>

    <div class="download-progress__content">
      <div v-if="downloads.length === 0" class="download-progress__empty">
        <IconEmpty :size="48" />
        <span>暂无下载任务</span>
      </div>

      <div v-else class="download-progress__list">
        <div
          v-for="download in downloads"
          :key="download.id"
          class="download-item"
          :class="{ 'download-item--completed': download.status === 'completed' }"
        >
          <div class="download-item__info">
            <span class="download-item__name">{{ download.appName }}</span>
            <span class="download-item__version">v{{ download.versionNumber }}</span>
          </div>

          <div class="download-item__progress">
            <div class="download-item__bar">
              <div 
                class="download-item__fill"
                :style="{ width: `${download.progress}%` }"
                :class="{
                  'download-item__fill--completed': download.status === 'completed',
                  'download-item__fill--error': download.status === 'error',
                  'download-item__fill--active': download.status === 'downloading'
                }"
              ></div>
            </div>
            <span class="download-item__percent">{{ download.progress }}%</span>
          </div>

          <div class="download-item__details">
            <div class="download-item__status">
              <span v-if="download.status === 'pending'" class="download-item__status-text">
                <IconLoading :size="14" class="icon-spin" />
                等待中
              </span>
              <span v-else-if="download.status === 'downloading'" class="download-item__status-text download-item__status-text--active">
                <IconLoading :size="14" class="icon-spin" />
                {{ formatSpeed(download.speed) }}
              </span>
              <span v-else-if="download.status === 'completed'" class="download-item__status-text download-item__status-text--success">
                <IconCheck :size="14" />
                已完成
              </span>
              <span v-else-if="download.status === 'error'" class="download-item__status-text download-item__status-text--error">
                <IconError :size="14" />
                {{ download.error || '失败' }}
              </span>
              <span v-else-if="download.status === 'cancelled'" class="download-item__status-text download-item__status-text--cancelled">
                <IconClose :size="14" />
                已取消
              </span>
            </div>
            <span v-if="download.status === 'downloading' && download.downloadedSize > 0" class="download-item__size">
              {{ formatSize(download.downloadedSize) }}
            </span>
          </div>

          <div class="download-item__actions">
            <button 
              v-if="download.status === 'downloading' || download.status === 'pending'"
              class="download-item__cancel"
              @click="$emit('cancel', download.id)"
              title="取消下载"
            >
              取消
            </button>
            <button 
              v-if="download.status === 'error' || download.status === 'cancelled'"
              class="download-item__retry"
              @click="$emit('retry', download)"
            >
              重试
            </button>
            <button 
              v-if="download.status !== 'downloading' && download.status !== 'pending'"
              class="download-item__remove"
              @click="$emit('remove', download.id)"
              title="移除"
            >
              <IconClose :size="14" />
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { IconDownload, IconClose, IconEmpty, IconLoading, IconCheck, IconError } from './icons'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  downloads: {
    type: Array,
    default: () => []
  }
})

defineEmits(['close', 'retry', 'remove', 'clear', 'cancel'])

const activeCount = computed(() => {
  return props.downloads.filter(d => d.status === 'downloading' || d.status === 'pending').length
})

const hasCompleted = computed(() => {
  return props.downloads.some(d => d.status === 'completed' || d.status === 'error' || d.status === 'cancelled')
})

const formatSpeed = (bytesPerSecond) => {
  if (!bytesPerSecond || bytesPerSecond <= 0) return '计算中...'
  if (bytesPerSecond < 1024) return `${bytesPerSecond.toFixed(0)} B/s`
  if (bytesPerSecond < 1024 * 1024) return `${(bytesPerSecond / 1024).toFixed(1)} KB/s`
  return `${(bytesPerSecond / (1024 * 1024)).toFixed(1)} MB/s`
}

const formatSize = (bytes) => {
  if (!bytes || bytes <= 0) return '0 B'
  if (bytes < 1024) return `${bytes} B`
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`
  if (bytes < 1024 * 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
  return `${(bytes / (1024 * 1024 * 1024)).toFixed(2)} GB`
}
</script>

<style lang="scss" scoped>
.download-progress {
  position: fixed;
  bottom: 24px;
  right: 24px;
  width: 380px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
  border: 1px solid #e2e8f0;
  z-index: 1000;
  overflow: hidden;

  &__header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 20px;
    background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
    color: white;
  }

  &__title {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 15px;
    font-weight: 600;
    margin: 0;
  }

  &__badge {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 20px;
    height: 20px;
    padding: 0 6px;
    font-size: 12px;
    font-weight: 600;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 10px;
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  &__clear {
    padding: 6px 12px;
    font-size: 12px;
    color: white;
    background: rgba(255, 255, 255, 0.2);
    border: none;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.3);
    }
  }

  &__close {
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(255, 255, 255, 0.2);
    border: none;
    border-radius: 8px;
    color: white;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(255, 255, 255, 0.3);
    }
  }

  &__content {
    max-height: 350px;
    overflow-y: auto;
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

  &__list {
    padding: 12px;
    display: flex;
    flex-direction: column;
    gap: 10px;
  }
}

.download-item {
  padding: 14px;
  background: #f8fafc;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
  transition: all 0.2s ease;

  &--completed {
    background: #f0fdf4;
    border-color: #bbf7d0;
  }

  &__info {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;
  }

  &__name {
    font-size: 14px;
    font-weight: 500;
    color: #1e293b;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  &__version {
    font-size: 12px;
    color: #64748b;
    background: #e2e8f0;
    padding: 2px 8px;
    border-radius: 10px;
    flex-shrink: 0;
  }

  &__progress {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 8px;
  }

  &__bar {
    flex: 1;
    height: 6px;
    background: #e2e8f0;
    border-radius: 3px;
    overflow: hidden;
  }

  &__fill {
    height: 100%;
    background: linear-gradient(90deg, #6366f1 0%, #818cf8 100%);
    border-radius: 3px;
    transition: width 0.3s ease;

    &--active {
      background: linear-gradient(90deg, #6366f1 0%, #818cf8 100%);
      animation: progress-pulse 1.5s ease-in-out infinite;
    }

    &--completed {
      background: linear-gradient(90deg, #10b981 0%, #34d399 100%);
    }

    &--error {
      background: linear-gradient(90deg, #ef4444 0%, #f87171 100%);
    }
  }

  &__percent {
    font-size: 12px;
    font-weight: 600;
    color: #64748b;
    min-width: 40px;
    text-align: right;
  }

  &__details {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 4px;
  }

  &__status {
    display: flex;
    align-items: center;
  }

  &__status-text {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #94a3b8;

    &--active {
      color: #6366f1;
    }

    &--success {
      color: #10b981;
    }

    &--error {
      color: #ef4444;
    }

    &--cancelled {
      color: #f59e0b;
    }
  }

  &__size {
    font-size: 11px;
    color: #94a3b8;
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-top: 8px;
  }

  &__cancel {
    padding: 4px 12px;
    font-size: 12px;
    color: #f59e0b;
    background: rgba(245, 158, 11, 0.1);
    border: none;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(245, 158, 11, 0.2);
    }
  }

  &__retry {
    padding: 4px 12px;
    font-size: 12px;
    color: #6366f1;
    background: rgba(99, 102, 241, 0.1);
    border: none;
    border-radius: 6px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      background: rgba(99, 102, 241, 0.2);
    }
  }

  &__remove {
    width: 24px;
    height: 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #94a3b8;
    background: transparent;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      color: #ef4444;
      background: rgba(239, 68, 68, 0.1);
    }
  }
}

.icon-spin {
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

@keyframes progress-pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

@media (max-width: 640px) {
  .download-progress {
    bottom: 0;
    right: 0;
    left: 0;
    width: 100%;
    border-radius: 16px 16px 0 0;
  }
}
</style>
