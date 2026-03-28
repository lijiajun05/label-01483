import { defineStore } from 'pinia'
import { getAppList, getAppDetail, getCategories } from '@/api/app'

export const useAppStore = defineStore('app', {
  state: () => ({
    appList: [],
    currentApp: null,
    categories: [],
    loading: false,
    error: null,
    pagination: {
      page: 1,
      size: 12,
      total: 0
    },
    filters: {
      keyword: '',
      category: '',
      sortBy: 'updateTime',
      sortOrder: 'desc'
    }
  }),

  getters: {
    hasMore: (state) => {
      return state.appList.length < state.pagination.total
    },
    totalPages: (state) => {
      return Math.ceil(state.pagination.total / state.pagination.size)
    }
  },

  actions: {
    async fetchAppList(reset = false) {
      if (reset) {
        this.pagination.page = 1
        this.appList = []
      }

      this.loading = true
      this.error = null

      try {
        const { page, size } = this.pagination
        const { keyword, category, sortBy, sortOrder } = this.filters
        
        const res = await getAppList({ page, size, keyword, category, sortBy, sortOrder })
        
        if (res.code === 200) {
          if (reset) {
            this.appList = res.data.list
          } else {
            this.appList = [...this.appList, ...res.data.list]
          }
          this.pagination.total = res.data.total
        } else {
          this.error = res.message
        }
      } catch (err) {
        this.error = err.message || '加载失败'
      } finally {
        this.loading = false
      }
    },

    async fetchAppDetail(id) {
      this.loading = true
      this.error = null
      this.currentApp = null

      try {
        const res = await getAppDetail(id)
        if (res.code === 200) {
          this.currentApp = res.data
        } else {
          this.error = res.message
        }
      } catch (err) {
        this.error = err.message || '加载失败'
      } finally {
        this.loading = false
      }
    },

    async fetchCategories() {
      try {
        const res = await getCategories()
        if (res.code === 200) {
          this.categories = res.data
        }
      } catch (err) {
        console.error('获取分类失败', err)
      }
    },

    setFilters(filters) {
      this.filters = { ...this.filters, ...filters }
    },

    nextPage() {
      if (this.hasMore) {
        this.pagination.page++
      }
    },

    resetState() {
      this.appList = []
      this.currentApp = null
      this.pagination.page = 1
      this.pagination.total = 0
      this.error = null
    }
  }
})
