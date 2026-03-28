<template>
  <div class="app-detail-page">
    <!-- 返回导航 -->
    <nav class="page-nav">
      <div class="page-nav__content">
        <button class="page-nav__back" @click="goBack">
          <IconArrowLeft :size="20" />
          <span>返回列表</span>
        </button>
        <div class="page-nav__user" v-if="userStore.isLoggedIn">
          <span>{{ userStore.nickname }}</span>
          <el-button size="small" @click="userStore.logout()">退出</el-button>
        </div>
        <el-button v-else type="primary" size="small" @click="userStore.openLoginDialog()">
          登录
        </el-button>
      </div>
    </nav>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="skeleton-detail">
        <div class="skeleton-detail__header">
          <div class="skeleton skeleton--large-icon"></div>
          <div class="skeleton-detail__info">
            <div class="skeleton skeleton--title"></div>
            <div class="skeleton skeleton--subtitle"></div>
          </div>
        </div>
        <div class="skeleton skeleton--block"></div>
        <div class="skeleton skeleton--block skeleton--short"></div>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <IconError :size="64" />
      <h3>加载失败</h3>
      <p>{{ error }}</p>
      <div class="error-actions">
        <button class="btn btn--secondary" @click="goBack">返回列表</button>
        <button class="btn btn--primary" @click="fetchData">重新加载</button>
      </div>
    </div>

    <!-- 详情内容 -->
    <main v-else-if="app" class="page-main">
      <!-- 应用头部 -->
      <header class="app-header">
        <div class="app-header__content">
          <div class="app-header__icon">
            <LazyImage 
              :src="appIcon" 
              :alt="app.name" 
              fallback="/images/default-icon.svg"
            />
          </div>
          <div class="app-header__info">
            <h1 class="app-header__name">{{ app.name }}</h1>
            <div class="app-header__meta">
              <span class="app-header__category">{{ app.category }}</span>
              <span class="app-header__developer">{{ app.developer }}</span>
            </div>
            <div class="app-header__stats">
              <div class="app-header__stat">
                <IconVersion :size="16" />
                <span>{{ app.latestVersion || '1.0.0' }}</span>
              </div>
              <div class="app-header__stat">
                <IconDownload :size="16" />
                <span>{{ formatDownloads(app.downloads) }} 次下载</span>
              </div>
            </div>
          </div>
          <div class="app-header__action">
            <button class="btn btn--primary btn--lg" @click="handleDownload">
              <IconDownload :size="20" />
              <span>立即下载</span>
            </button>
          </div>
        </div>
      </header>

      <!-- 主内容区 -->
      <div class="page-container">
        <div class="content-grid">
          <!-- 左侧主内容 -->
          <div class="content-main">
            <!-- 应用介绍 -->
            <section class="content-section">
              <h2 class="section-title">应用介绍</h2>
              <div class="app-description">
                <p>{{ app.description }}</p>
              </div>
            </section>

            <!-- 应用截图 -->
            <section class="content-section" v-if="screenshots.length > 0">
              <h2 class="section-title">应用截图</h2>
              <div class="screenshots-grid">
                <div 
                  v-for="(screenshot, index) in screenshots" 
                  :key="index"
                  class="screenshot-item"
                  @click="previewImage(index)"
                >
                  <LazyImage 
                    :src="screenshot" 
                    :alt="`截图 ${index + 1}`"
                    root-margin="100px"
                    fallback="/images/default-screenshot.svg"
                  />
                </div>
              </div>
            </section>

            <!-- 系统要求 -->
            <section class="content-section" v-if="app.systemRequirements">
              <h2 class="section-title">系统要求</h2>
              <div class="system-requirements">
                <p>{{ app.systemRequirements }}</p>
              </div>
            </section>

            <!-- 版本更新记录 -->
            <section class="content-section" v-if="app.versions && app.versions.length > 0">
              <h2 class="section-title">更新记录</h2>
              <div class="changelog-list">
                <div 
                  v-for="version in app.versions.slice(0, showAllVersions ? undefined : 3)" 
                  :key="version.id"
                  class="changelog-item"
                >
                  <div class="changelog-item__header">
                    <span class="changelog-item__version">v{{ version.versionNumber }}</span>
                    <span class="changelog-item__date">{{ formatDate(version.releaseDate) }}</span>
                  </div>
                  <pre class="changelog-item__content">{{ version.changelog }}</pre>
                </div>
                <button 
                  v-if="app.versions.length > 3 && !showAllVersions"
                  class="btn btn--text"
                  @click="showAllVersions = true"
                >
                  查看全部 {{ app.versions.length }} 个版本
                  <IconArrowRight :size="16" />
                </button>
              </div>
            </section>
          </div>

          <!-- 右侧边栏 -->
          <aside class="content-sidebar">
            <!-- 版本选择器 -->
            <div class="sidebar-card">
              <VersionSelector :versions="app.versions || []" :app-name="app.name" />
            </div>

            <!-- 快速链接 -->
            <div class="sidebar-card" v-if="app.quickLinks && app.quickLinks.length > 0">
              <QuickLinks :links="app.quickLinks" />
            </div>
          </aside>
        </div>
      </div>
    </main>

    <!-- 图片预览 -->
    <el-image-viewer
      v-if="showImageViewer"
      :url-list="screenshots"
      :initial-index="previewIndex"
      @close="showImageViewer = false"
    />
    
    <!-- 登录弹窗 -->
    <LoginDialog />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAppStore } from '@/stores/app'
import { useDownloadStore } from '@/stores/download'
import { useUserStore } from '@/stores/user'
import { storeToRefs } from 'pinia'
import VersionSelector from '@/components/VersionSelector.vue'
import QuickLinks from '@/components/QuickLinks.vue'
import LazyImage from '@/components/LazyImage.vue'
import LoginDialog from '@/components/LoginDialog.vue'
import { 
  IconArrowLeft, IconArrowRight, IconVersion, IconDownload, IconError 
} from '@/components/icons'
import { downloadFile } from '@/api/app'

const route = useRoute()
const router = useRouter()
const appStore = useAppStore()
const downloadStore = useDownloadStore()
const userStore = useUserStore()
const { currentApp: app, loading, error } = storeToRefs(appStore)

const showAllVersions = ref(false)
const showImageViewer = ref(false)
const previewIndex = ref(0)

const defaultIcon = '/images/default-icon.svg'

// 使用后端返回的icon字段
const appIcon = computed(() => {
  if (!app.value?.icon) return defaultIcon
  if (app.value.icon.startsWith('http')) return app.value.icon
  // 相对路径直接使用，nginx会代理/images/到后端
  return app.value.icon
})

// 使用后端返回的screenshots字段
const screenshots = computed(() => {
  if (!app.value?.screenshots) return []
  try {
    // screenshots可能是JSON字符串或数组
    let screenshotList = app.value.screenshots
    if (typeof screenshotList === 'string') {
      screenshotList = JSON.parse(screenshotList)
    }
    if (!Array.isArray(screenshotList)) return []
    
    return screenshotList.map(s => {
      if (s.startsWith('http')) return s
      // 相对路径直接使用，nginx会代理/images/到后端
      return s
    })
  } catch {
    return []
  }
})

// 监听登录事件
const handleShowLogin = () => {
  userStore.openLoginDialog()
}

onMounted(() => {
  fetchData()
  window.addEventListener('show-login', handleShowLogin)
})

onUnmounted(() => {
  window.removeEventListener('show-login', handleShowLogin)
})

const fetchData = async () => {
  const id = route.params.id
  if (id) {
    await appStore.fetchAppDetail(id)
  }
}

const goBack = () => {
  router.push('/')
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const formatDownloads = (count) => {
  if (!count) return '0'
  if (count >= 10000000) {
    return (count / 10000000).toFixed(1) + '千万'
  }
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

const previewImage = (index) => {
  previewIndex.value = index
  showImageViewer.value = true
}

const handleDownload = async () => {
  // 检查是否登录
  if (!userStore.isLoggedIn) {
    ElMessage.warning('请先登录后再下载')
    userStore.openLoginDialog()
    return
  }
  
  if (app.value?.versions && app.value.versions.length > 0) {
    const latestVersion = app.value.versions[0]
    const url = downloadFile(latestVersion.id)
    
    try {
      await downloadStore.startDownload(
        latestVersion.id,
        app.value.name,
        latestVersion.versionNumber,
        url
      )
      ElMessage.success('下载已开始')
    } catch (err) {
      if (err.message?.includes('401') || err.message?.includes('登录')) {
        userStore.openLoginDialog()
      } else {
        ElMessage.error('下载失败，请重试')
      }
    }
  } else {
    ElMessage.warning('暂无可下载版本')
  }
}
</script>

<style lang="scss" scoped>
.app-detail-page {
  min-height: 100vh;
  background: #f8fafc;
}

.page-nav {
  background: white;
  border-bottom: 1px solid #e2e8f0;
  position: sticky;
  top: 0;
  z-index: 100;

  &__content {
    max-width: 1200px;
    margin: 0 auto;
    padding: 12px 24px;
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  &__back {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    font-size: 14px;
    color: #64748b;
    background: transparent;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    transition: all 0.2s ease;

    &:hover {
      color: #6366f1;
      background: rgba(99, 102, 241, 0.1);
    }
  }
  
  &__user {
    display: flex;
    align-items: center;
    gap: 12px;
    font-size: 14px;
    color: #64748b;
  }
}

.loading-container,
.error-container {
  max-width: 800px;
  margin: 48px auto;
  padding: 48px 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.error-container {
  text-align: center;
  color: #94a3b8;

  h3 {
    font-size: 20px;
    color: #1e293b;
    margin: 20px 0 8px;
  }

  p {
    margin: 0 0 24px;
  }
}

.error-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.skeleton-detail {
  &__header {
    display: flex;
    gap: 20px;
    margin-bottom: 32px;
  }

  &__info {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
}

.skeleton {
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8px;

  &--large-icon {
    width: 100px;
    height: 100px;
    border-radius: 20px;
  }

  &--title {
    height: 28px;
    width: 200px;
  }

  &--subtitle {
    height: 20px;
    width: 150px;
  }

  &--block {
    height: 120px;
    width: 100%;
    margin-bottom: 16px;
  }

  &--short {
    width: 60%;
  }
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.app-header {
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  padding: 32px 24px;
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    top: -50%;
    right: -20%;
    width: 60%;
    height: 200%;
    background: radial-gradient(circle, rgba(255,255,255,0.1) 0%, transparent 70%);
  }

  &__content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    gap: 24px;
    position: relative;
    z-index: 1;
  }

  &__icon {
    width: 100px;
    height: 100px;
    border-radius: 24px;
    overflow: hidden;
    background: white;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.2);
    flex-shrink: 0;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }
  }

  &__info {
    flex: 1;
    color: white;
  }

  &__name {
    font-size: 28px;
    font-weight: 700;
    margin: 0 0 8px 0;
  }

  &__meta {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
  }

  &__category {
    padding: 4px 12px;
    font-size: 13px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 20px;
  }

  &__developer {
    font-size: 14px;
    opacity: 0.9;
  }

  &__stats {
    display: flex;
    gap: 20px;
  }

  &__stat {
    display: flex;
    align-items: center;
    gap: 6px;
    font-size: 14px;
    opacity: 0.9;
  }

  &__action {
    .btn {
      padding: 14px 28px;
      font-size: 16px;
      border-radius: 14px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
    }
  }
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 32px 24px;
}

.content-grid {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 24px;
}

.content-main {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.content-section {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0 0 16px 0;
  padding-bottom: 12px;
  border-bottom: 1px solid #f1f5f9;
}

.app-description {
  p {
    font-size: 15px;
    color: #475569;
    line-height: 1.8;
    margin: 0;
  }
}

.screenshots-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.screenshot-item {
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

  &:hover {
    transform: scale(1.02);
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  }

  img {
    width: 100%;
    height: 150px;
    object-fit: cover;
  }
}

.system-requirements {
  p {
    font-size: 14px;
    color: #64748b;
    line-height: 1.6;
    margin: 0;
    padding: 16px;
    background: #f8fafc;
    border-radius: 10px;
  }
}

.changelog-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.changelog-item {
  padding: 16px;
  background: #f8fafc;
  border-radius: 12px;
  border-left: 4px solid #6366f1;

  &__header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 10px;
  }

  &__version {
    font-size: 15px;
    font-weight: 600;
    color: #6366f1;
  }

  &__date {
    font-size: 13px;
    color: #94a3b8;
  }

  &__content {
    font-size: 14px;
    color: #64748b;
    line-height: 1.8;
    margin: 0;
    white-space: pre-wrap;
    font-family: inherit;
  }
}

.content-sidebar {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

@media (max-width: 1024px) {
  .content-grid {
    grid-template-columns: 1fr;
  }

  .content-sidebar {
    order: -1;
  }
}

@media (max-width: 768px) {
  .app-header {
    padding: 24px 16px;

    &__content {
      flex-direction: column;
      text-align: center;
    }

    &__icon {
      width: 80px;
      height: 80px;
    }

    &__name {
      font-size: 22px;
    }

    &__meta {
      justify-content: center;
    }

    &__stats {
      justify-content: center;
    }

    &__action {
      width: 100%;

      .btn {
        width: 100%;
      }
    }
  }

  .page-container {
    padding: 16px;
  }

  .content-section {
    padding: 16px;
  }

  .screenshots-grid {
    grid-template-columns: 1fr 1fr;
  }
}
</style>
