import { defineStore } from 'pinia'
import { confirmDownload } from '@/api/app'

export const useDownloadStore = defineStore('download', {
  state: () => ({
    downloads: [],
    history: [],
    showPanel: false,
    xhrMap: new Map() // 存储XHR对象以支持取消下载
  }),

  getters: {
    activeDownloads: (state) => {
      return state.downloads.filter(d => d.status === 'downloading' || d.status === 'pending')
    },
    completedDownloads: (state) => {
      return state.downloads.filter(d => d.status === 'completed')
    },
    hasActiveDownloads: (state) => {
      return state.downloads.some(d => d.status === 'downloading' || d.status === 'pending')
    }
  },

  actions: {
    addDownload(versionId, appName, versionNumber, fileSize = 0) {
      // 检查是否已存在相同的下载任务（排除已完成、错误、已取消的）
      const existing = this.downloads.find(d => d.versionId === versionId && d.status !== 'completed' && d.status !== 'error' && d.status !== 'cancelled')
      if (existing) {
        return existing.id
      }

      const download = {
        id: Date.now(),
        versionId,
        appName,
        versionNumber,
        fileSize,
        downloadedSize: 0,
        progress: 0,
        speed: 0,
        status: 'pending',
        startTime: new Date().toISOString(),
        error: null
      }
      this.downloads.push(download)
      this.showPanel = true
      return download.id
    },

    updateProgress(downloadId, progress, downloadedSize = 0, speed = 0) {
      const download = this.downloads.find(d => d.id === downloadId)
      if (download) {
        download.progress = Math.min(100, Math.round(progress))
        download.downloadedSize = downloadedSize
        download.speed = speed
        // 只更新状态，不在这里标记完成（由 onload 处理）
        if (download.status === 'pending') {
          download.status = 'downloading'
        }
      }
    },

    setStatus(downloadId, status, error = null) {
      const download = this.downloads.find(d => d.id === downloadId)
      if (download) {
        download.status = status
        download.error = error
        if (status === 'completed') {
          download.progress = 100
          this.addToHistory(download)
        }
      }
    },

    addToHistory(download) {
      const exists = this.history.find(h => h.versionId === download.versionId)
      if (!exists) {
        this.history.unshift({
          ...download,
          completedTime: new Date().toISOString()
        })
        // 只保留最近50条记录
        if (this.history.length > 50) {
          this.history = this.history.slice(0, 50)
        }
      }
    },

    removeDownload(downloadId) {
      // 如果有正在进行的 XHR，先取消它
      const xhr = this.xhrMap.get(downloadId)
      if (xhr) {
        xhr.abort()
        this.xhrMap.delete(downloadId)
      }
      
      const index = this.downloads.findIndex(d => d.id === downloadId)
      if (index > -1) {
        this.downloads.splice(index, 1)
      }
    },

    clearCompleted() {
      this.downloads = this.downloads.filter(d => d.status !== 'completed' && d.status !== 'error' && d.status !== 'cancelled')
    },

    clearHistory() {
      this.history = []
    },

    // 取消下载
    cancelDownload(downloadId) {
      const download = this.downloads.find(d => d.id === downloadId)
      // 只有正在下载或等待中的任务才能取消
      if (!download || (download.status !== 'downloading' && download.status !== 'pending')) {
        return
      }
      
      const xhr = this.xhrMap.get(downloadId)
      if (xhr) {
        xhr.abort()
        this.xhrMap.delete(downloadId)
      }
      this.setStatus(downloadId, 'cancelled', '下载已取消')
    },

    togglePanel() {
      this.showPanel = !this.showPanel
    },

    closePanel() {
      this.showPanel = false
    },

    // 使用XMLHttpRequest实现带进度的下载
    async startDownload(versionId, appName, versionNumber, downloadUrl) {
      const downloadId = this.addDownload(versionId, appName, versionNumber)
      
      return new Promise((resolve, reject) => {
        const xhr = new XMLHttpRequest()
        this.xhrMap.set(downloadId, xhr) // 保存XHR引用以支持取消
        
        xhr.open('GET', downloadUrl, true)
        xhr.responseType = 'blob'
        
        let startTime = Date.now()
        let lastLoaded = 0

        xhr.onprogress = (event) => {
          if (event.lengthComputable) {
            const progress = (event.loaded / event.total) * 100
            const currentTime = Date.now()
            const timeDiff = (currentTime - startTime) / 1000
            const speed = timeDiff > 0 ? (event.loaded - lastLoaded) / timeDiff : 0
            
            this.updateProgress(downloadId, progress, event.loaded, speed)
            
            lastLoaded = event.loaded
            startTime = currentTime
          }
        }

        xhr.onload = async () => {
          this.xhrMap.delete(downloadId) // 清理XHR引用
          
          if (xhr.status === 200 || xhr.status === 206) {
            // 触发浏览器下载
            const blob = xhr.response
            const url = window.URL.createObjectURL(blob)
            const link = document.createElement('a')
            link.href = url
            link.download = `${appName}-${versionNumber}.zip`
            document.body.appendChild(link)
            link.click()
            document.body.removeChild(link)
            window.URL.revokeObjectURL(url)
            
            // 调用后端确认接口记录下载
            try {
              await confirmDownload(versionId)
            } catch (e) {
              console.warn('确认下载记录失败:', e)
            }
            
            // 标记为完成并记录到前端历史
            this.setStatus(downloadId, 'completed')
            
            resolve({ success: true, downloadId })
          } else {
            this.setStatus(downloadId, 'error', `下载失败: ${xhr.status}`)
            reject(new Error(`下载失败: ${xhr.status}`))
          }
        }

        xhr.onerror = () => {
          this.xhrMap.delete(downloadId)
          this.setStatus(downloadId, 'error', '网络错误')
          reject(new Error('网络错误'))
        }

        xhr.onabort = () => {
          this.xhrMap.delete(downloadId)
          // 取消时状态已在 cancelDownload 中设置，这里不需要再设置
          // 不记录到历史，直接 reject
          reject(new Error('下载已取消'))
        }

        // 添加 token 到请求头
        const token = localStorage.getItem('token')
        if (token) {
          xhr.setRequestHeader('Authorization', `Bearer ${token}`)
        }

        xhr.send()
      })
    }
  },

  persist: {
    key: 'download-history',
    paths: ['history']
  }
})
