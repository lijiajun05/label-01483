<template>
  <div class="app-list-page">
    <!-- 顶部区域 -->
    <header class="page-header">
      <div class="page-header__content">
        <div class="page-header__brand">
          <div class="page-header__logo">
            <IconApp :size="24" />
          </div>
          <h1 class="page-header__title">应用商店</h1>
        </div>
        
        <div class="page-header__search">
          <SearchBar
            v-model="filters.keyword"
            :loading="loading"
            @search="handleSearch"
          />
        </div>
        
        <div class="page-header__actions">
          <router-link to="/history" class="header-link" title="下载历史">
            <IconDownload :size="20" />
          </router-link>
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

    <!-- 主内容区 -->
    <main class="page-main">
      <div class="page-container">
        <!-- 筛选面板 -->
        <aside class="page-sidebar">
          <FilterPanel
            :categories="categories"
            v-model:category="filters.category"
            v-model:sortBy="filters.sortBy"
            v-model:sortOrder="filters.sortOrder"
            @change="handleFilterChange"
          />
        </aside>

        <!-- 应用列表 -->
        <section class="page-content">
          <!-- 加载状态 -->
          <div v-if="loading && appList.length === 0" class="loading-state">
            <div class="loading-grid">
              <div v-for="i in 6" :key="i" class="skeleton-card">
                <div class="skeleton skeleton--icon"></div>
                <div class="skeleton skeleton--title"></div>
                <div class="skeleton skeleton--text"></div>
                <div class="skeleton skeleton--text skeleton--short"></div>
              </div>
            </div>
          </div>

          <!-- 空状态 -->
          <div v-else-if="!loading && appList.length === 0" class="empty-state">
            <IconEmpty :size="64" />
            <h3>暂无应用</h3>
            <p>没有找到符合条件的应用，请尝试其他搜索条件</p>
            <button class="btn btn--primary" @click="resetFilters">
              重置筛选
            </button>
          </div>

          <!-- 错误状态 -->
          <div v-else-if="error" class="error-state">
            <IconError :size="64" />
            <h3>加载失败</h3>
            <p>{{ error }}</p>
            <button class="btn btn--primary" @click="fetchData">
              重新加载
            </button>
          </div>

          <!-- 应用网格 -->
          <div v-else class="app-grid">
            <AppCard
              v-for="app in appList"
              :key="app.id"
              :app="app"
            />
          </div>

          <!-- 分页 -->
          <div v-if="appList.length > 0" class="pagination-wrapper">
            <!-- PC端分页 -->
            <el-pagination
              class="pagination-pc"
              v-model:current-page="pagination.page"
              :page-size="pagination.size"
              :total="pagination.total"
              :page-sizes="[12, 24, 36, 48]"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="handlePageChange"
              @size-change="handleSizeChange"
            />
            <!-- 移动端分页 -->
            <el-pagination
              class="pagination-mobile"
              v-model:current-page="pagination.page"
              :page-size="pagination.size"
              :total="pagination.total"
              :pager-count="5"
              layout="prev, pager, next"
              small
              @current-change="handlePageChange"
            />
          </div>

          <!-- 加载更多指示器 -->
          <div v-if="loading && appList.length > 0" class="loading-more">
            <IconLoading :size="24" />
            <span>加载中...</span>
          </div>
        </section>
      </div>
    </main>

    <!-- 页脚 -->
    <footer class="page-footer">
      <p>© 2024 App Store. All rights reserved.</p>
    </footer>
    
    <!-- 登录弹窗 -->
    <LoginDialog />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useAppStore } from '@/stores/app'
import { useUserStore } from '@/stores/user'
import { storeToRefs } from 'pinia'
import SearchBar from '@/components/SearchBar.vue'
import FilterPanel from '@/components/FilterPanel.vue'
import AppCard from '@/components/AppCard.vue'
import LoginDialog from '@/components/LoginDialog.vue'
import { IconApp, IconClose, IconEmpty, IconError, IconLoading, IconDownload } from '@/components/icons'

const appStore = useAppStore()
const userStore = useUserStore()
const { appList, loading, error, pagination, categories } = storeToRefs(appStore)

const filters = reactive({
  keyword: '',
  category: '',
  sortBy: 'updateTime',
  sortOrder: 'desc'
})

onMounted(() => {
  appStore.fetchCategories()
  fetchData()
})

const fetchData = async () => {
  appStore.setFilters(filters)
  await appStore.fetchAppList(true)
}

const handleSearch = (keyword) => {
  filters.keyword = keyword
  fetchData()
}

const handleFilterChange = (newFilters) => {
  Object.assign(filters, newFilters)
  fetchData()
}

const handlePageChange = (page) => {
  pagination.value.page = page
  appStore.setFilters(filters)
  appStore.fetchAppList(true)
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

const handleSizeChange = (size) => {
  pagination.value.size = size
  pagination.value.page = 1
  appStore.setFilters(filters)
  appStore.fetchAppList(true)
}

const clearKeyword = () => {
  filters.keyword = ''
  fetchData()
}

const resetFilters = () => {
  filters.keyword = ''
  filters.category = ''
  filters.sortBy = 'updateTime'
  filters.sortOrder = 'desc'
  fetchData()
}
</script>

<style lang="scss" scoped>
.app-list-page {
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

  &__search {
    flex: 1;
    max-width: 480px;
    display: flex;
    justify-content: flex-end;
  }
  
  &__actions {
    display: flex;
    align-items: center;
    gap: 12px;
    flex-shrink: 0;
  }
}

.page-main {
  flex: 1;
  padding-top: 24px;
}

.header-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 8px;
  color: white;
  background: rgba(255, 255, 255, 0.2);
  transition: all 0.2s ease;
  
  &:hover {
    background: rgba(255, 255, 255, 0.3);
  }
}

.header-user {
  color: white;
  font-size: 14px;
}

.page-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 24px 48px;
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 24px;
}

.page-sidebar {
  position: sticky;
  top: 24px;
  height: fit-content;
}

.page-content {
  min-width: 0;
}

.app-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.loading-state,
.empty-state,
.error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding:10px 24px;
  text-align: center;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
  min-height: 350px;

  h3 {
    font-size: 20px;
    color: #1e293b;
    margin: 20px 0 8px;
  }

  p {
    font-size: 14px;
    color: #64748b;
    margin: 0 0 24px;
  }
}

.loading-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
  width: 100%;
}

.skeleton-card {
  padding: 20px;
  background: #f8fafc;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton {
  background: linear-gradient(90deg, #e2e8f0 25%, #f1f5f9 50%, #e2e8f0 75%);
  background-size: 200% 100%;
  animation: skeleton-loading 1.5s infinite;
  border-radius: 8px;

  &--icon {
    width: 64px;
    height: 64px;
    border-radius: 14px;
  }

  &--title {
    height: 20px;
    width: 60%;
  }

  &--text {
    height: 14px;
    width: 100%;
  }

  &--short {
    width: 40%;
  }
}

@keyframes skeleton-loading {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.empty-state,
.error-state {
  color: #94a3b8;

  svg {
    opacity: 0.5;
  }
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 32px;
  padding: 16px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

  .pagination-pc {
    display: flex;
  }

  .pagination-mobile {
    display: none;
  }
}

.loading-more {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 24px;
  color: #6366f1;
  font-size: 14px;
}

.page-footer {
  padding: 24px;
  text-align: center;
  color: #94a3b8;
  font-size: 13px;
  background: white;
  border-top: 1px solid #e2e8f0;

  p {
    margin: 0;
  }
}

@media (max-width: 1024px) {
  .page-container {
    grid-template-columns: 1fr;
  }

  .page-sidebar {
    position: static;
  }
}

@media (max-width: 768px) {
  .page-header {
    height: 56px;
    padding: 0 12px;

    &__content {
      padding: 0;
      gap: 12px;
    }

    &__brand {
      gap: 8px;
      flex-shrink: 0;
    }

    &__logo {
      width: 32px;
      height: 32px;
      border-radius: 8px;
    }

    &__title {
      font-size: 15px;
    }

    &__search {
      flex: 1;
      min-width: 0;
      max-width: none;
    }
  }

  .page-container {
    padding: 0 12px 32px;
  }

  .page-main {
    padding-top: 16px;
  }

  .app-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .pagination-wrapper {
    padding: 12px 8px;
    margin-top: 16px;

    .pagination-pc {
      display: none;
    }

    .pagination-mobile {
      display: flex;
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
