<template>
  <div id="app">
    <router-view />
    
    <!-- 下载进度面板 -->
    <DownloadProgress
      :visible="downloadStore.showPanel"
      :downloads="downloadStore.downloads"
      @close="downloadStore.closePanel"
      @retry="handleRetry"
      @remove="downloadStore.removeDownload"
      @clear="downloadStore.clearCompleted"
      @cancel="downloadStore.cancelDownload"
    />
    
    <!-- 下载按钮（有下载任务时显示） -->
    <button 
      v-if="downloadStore.downloads.length > 0 && !downloadStore.showPanel"
      class="download-fab"
      @click="downloadStore.togglePanel"
    >
      <IconDownload :size="24" />
      <span v-if="downloadStore.activeDownloads.length > 0" class="download-fab__badge">
        {{ downloadStore.activeDownloads.length }}
      </span>
    </button>
  </div>
</template>

<script setup>
import { useDownloadStore } from '@/stores/download'
import DownloadProgress from '@/components/DownloadProgress.vue'
import { IconDownload } from '@/components/icons'
import { downloadFile } from '@/api/app'

const downloadStore = useDownloadStore()

const handleRetry = async (download) => {
  const url = downloadFile(download.versionId)
  downloadStore.removeDownload(download.id)
  try {
    await downloadStore.startDownload(
      download.versionId,
      download.appName,
      download.versionNumber,
      url
    )
  } catch (err) {
    console.error('重试下载失败:', err)
  }
}
</script>

<style lang="scss">
#app {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.download-fab {
  position: fixed;
  bottom: 24px;
  right: 24px;
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  color: white;
  border: none;
  border-radius: 50%;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.4);
  cursor: pointer;
  transition: all 0.3s ease;
  z-index: 999;

  &:hover {
    transform: scale(1.1);
    box-shadow: 0 6px 20px rgba(99, 102, 241, 0.5);
  }

  &__badge {
    position: absolute;
    top: -4px;
    right: -4px;
    min-width: 20px;
    height: 20px;
    padding: 0 6px;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 12px;
    font-weight: 600;
    background: #ef4444;
    border-radius: 10px;
    animation: pulse 2s infinite;
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}
</style>
