<template>
  <div class="download-history-page">
    <!-- 顶部导航 - 和首页保持一致 -->
    <header class="page-header">
      <div class="page-header__content">
        <div class="page-header__brand">
          <button class="page-header__back" @click="goBack">
            <IconArrowLeft :size="20" />
          </button>
          <div class="page-header__logo">
            <IconDownload :size="24" />
          </div>
          <h1 class="page-header__title">下载历史</h1>
        </div>
        
        <div class="page-header__actions">
          <template v-if="userStore.isLoggedIn">
            <span class="header-user">{{ userStore.nickname }}</span>
            <el-button size="small" @click="userStore.logout()">退出</el-button>
          </template>
          <el-button v-else type="primary" size="small" @click="userStore.openLoginDialog()">
            登录
          </el-button>
        </div>
      </div>
    </header>

    <main class="page-main">
      <div class="page-container">
        <!-- 未登录提示 -->
        <div v-if="!userStore.isLoggedIn" class="state-card">
          <div class="state-card__icon state-card__icon--login">
            <IconDownload :size="48" />
          </div>
          <h3 class="state-card__title">请先登录</h3>
          <p class="state-card__desc">登录后可查看您的下载历史记录</p>
          <el-button type="primary" size="large" @click="userStore.openLoginDialog()">
            <IconArrowRight :size="16" />
            立即登录
          </el-button>
        </div>

        <!-- 加载中 -->
        <div v-else-if="loading" class="loading-container">
          <div class="skeleton-list">
            <div v-for="i in 5" :key="i" class="skeleton-item">
              <div class="skeleton skeleton--icon"></div>
              <div class="skeleton-item__content">
                <div class="skeleton skeleton--title"></div>
                <div class="skeleton skeleton--text"></div>
              </div>
              <div class="skeleton skeleton--badge"></div>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else-if="history.length === 0" class="state-card">
          <div class="state-card__icon state-card__icon--empty">
            <IconEmpty :size="48" />
          </div>
          <h3 class="state-card__title">暂无下载记录</h3>
          <p class="state-card__desc">您还没有下载过任何应用，快去探索吧</p>
          <el-button type="primary" size="large" @click="goBack">
            <IconArrowLeft :size="16" />
            浏览应用
          </el-button>
        </div>

        <!-- 历史列表 -->
        <div v-else class="history-section">
          <div class="section-header">
            <h2 class="section-title">全部记录</h2>
            <span class="section-count">共 {{ history.length }} 条</span>
          </div>
          
          <div class="history-list">
            <div 
              v-for="record in history" 
              :key="record.id"
              class="history-item"
              @click="goToApp(record)"
            >
              <div class="history-item__icon">
                <LazyImage 
                  :src="getAppIcon(record.appIcon)" 
                  :alt="record.appName"
                  fallback="/images/default-icon.svg"
                />
              </div>
              <div class="history-item__info">
                <h3 class="history-item__name">{{ record.appName }}</h3>
                <p class="history-item__version">
                  <IconVersion :size="12" />
                  v{{ record.version?.versionNumber || '-' }}
                </p>
              </div>
              <div class="history-item__meta">
                <span class="history-item__time">
                  <IconCalendar :size="12" />
                  {{ formatTime(record.downloadTime) }}
                </span>
                <span class="history-item__status" :class="{ success: record.status === 1 }">
                  <IconCheck v-if="record.status === 1" :size="12" />
                  <IconError v-else :size="12" />
                  {{ record.status === 1 ? '成功' : '失败' }}
                </span>
              </div>
              <div class="history-item__action">
                <IconArrowRight :size="16" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
    
    <LoginDialog />
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getDownloadHistory } from '@/api/app'
import LazyImage from '@/components/LazyImage.vue'
import LoginDialog from '@/components/LoginDialog.vue'
import { IconArrowLeft, IconArrowRight, IconDownload, IconEmpty, IconVersion, IconCalendar, IconCheck, IconError } from '@/components/icons'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const history = ref([])

const fetchHistory = async () => {
  if (!userStore.isLoggedIn) return
  
  loading.value = true
  try {
    const res = await getDownloadHistory({ page: 1, size: 50 })
    if (res.code === 200) {
      history.value = res.data || []
    }
  } catch (err) {
    console.error('获取下载历史失败', err)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchHistory()
})

watch(() => userStore.isLoggedIn, (val) => {
  if (val) fetchHistory()
})

const goBack = () => {
  router.push('/')
}

const goToApp = (record) => {
  if (record.version?.appId) {
    router.push(`/app/${record.version.appId}`)
  }
}

const getAppIcon = (icon) => {
  if (!icon) return '/images/default-icon.svg'
  if (icon.startsWith('http')) return icon
  return icon
}

const formatTime = (timeStr) => {
  if (!timeStr) return '-'
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)} 分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)} 小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)} 天前`
  
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}
</script>

<style lang="scss" scoped>
.download-history-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: linear-gradient(180deg, #f0f4ff 0%, #f8fafc 100%);
}

.page-header {
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  height: 60px;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.3);

  &__content {
    max-width: 1200px;
    height: 100%;
    margin: 0 auto;
    padding: 0 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 24px;
  }

  &__brand {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
  }

  &__back {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 36px;
    height: 36px;
    border-radius: 8px;
    color: white;
    background: rgba(255, 255, 255, 0.2);
    border: none;
    cursor: pointer;
    transition: all 0.2s ease;
    
    &:hover {
      background: rgba(255, 255, 255, 0.3);
    }
  }

  &__logo {
    width: 36px;
    height: 36px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 10px;
    color: white;
    backdrop-filter: blur(10px);
  }

  &__title {
    font-size: 18px;
    font-weight: 600;
    margin: 0;
    color: white;
    white-space: nowrap;
  }

  &__actions {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
  }
}

.header-user {
  color: white;
  font-size: 14px;
}

.page-main {
  flex: 1;
  padding: 24px;
}

.page-container {
  max-width: 900px;
  margin: 0 auto;
}

.state-card {
  text-align: center;
  padding: 64px 24px;
  background: white;
  border-radius: 20px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);

  &__icon {
    width: 100px;
    height: 100px;
    margin: 0 auto 24px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    
    &--login {
      background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
      color: white;
    }
    
    &--empty {
      background: #f1f5f9;
      color: #94a3b8;
    }
  }

  &__title {
    font-size: 22px;
    font-weight: 600;
    color: #1e293b;
    margin: 0 0 8px;
  }

  &__desc {
    font-size: 15px;
    color: #64748b;
    margin: 0 0 28px;
  }

  .el-button {
    padding: 12px 32px;
    font-size: 15px;
    border-radius: 12px;
    
    svg {
      margin-right: 6px;
    }
  }
}

.loading-container {
  background: white;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.skeleton-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.skeleton-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;

  &__content {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
}

.skeleton {
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 6px;

  &--icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    flex-shrink: 0;
  }

  &--title {
    height: 18px;
    width: 140px;
  }

  &--text {
    height: 14px;
    width: 100px;
  }

  &--badge {
    width: 60px;
    height: 24px;
    border-radius: 12px;
  }
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.history-section {
  background: white;
  border-radius: 20px;
  padding: 24px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid #f1f5f9;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.section-count {
  font-size: 13px;
  color: #94a3b8;
  background: #f1f5f9;
  padding: 4px 12px;
  border-radius: 20px;
}

.history-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  cursor: pointer;
  transition: all 0.2s ease;

  &:hover {
    background: white;
    border-color: #6366f1;
    transform: translateX(4px);
    box-shadow: 0 4px 12px rgba(99, 102, 241, 0.15);

    .history-item__action {
      color: #6366f1;
      opacity: 1;
    }
  }

  &__icon {
    width: 52px;
    height: 52px;
    border-radius: 14px;
    overflow: hidden;
    flex-shrink: 0;
    background: white;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  &__info {
    flex: 1;
    min-width: 0;
  }

  &__name {
    font-size: 16px;
    font-weight: 600;
    color: #1e293b;
    margin: 0 0 6px;
  }

  &__version {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: #64748b;
    margin: 0;
  }

  &__meta {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 6px;
  }

  &__time {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    color: #94a3b8;
  }

  &__status {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 12px;
    padding: 3px 10px;
    border-radius: 20px;
    background: #fef2f2;
    color: #ef4444;

    &.success {
      background: #f0fdf4;
      color: #22c55e;
    }
  }

  &__action {
    color: #cbd5e1;
    opacity: 0;
    transition: all 0.2s ease;
  }
}

@media (max-width: 768px) {
  .page-header {
    height: 56px;

    &__content {
      padding: 0 12px;
      gap: 12px;
    }

    &__brand {
      gap: 8px;
    }

    &__back,
    &__logo {
      width: 32px;
      height: 32px;
      border-radius: 8px;
    }

    &__title {
      font-size: 15px;
    }
  }

  .page-main {
    padding: 16px;
  }

  .history-item {
    flex-wrap: wrap;
    
    &__meta {
      width: 100%;
      flex-direction: row;
      justify-content: space-between;
      margin-top: 8px;
      padding-top: 12px;
      border-top: 1px solid #e2e8f0;
    }

    &__action {
      display: none;
    }
  }
}

@media (max-width: 480px) {
  .page-header {
    &__title {
      display: none;
    }

    &__logo {
      width: 36px;
      height: 36px;
    }
  }
}
</style>
