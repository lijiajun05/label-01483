import { defineStore } from 'pinia'
import { login, register } from '@/api/app'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    token: localStorage.getItem('token') || null,
    showLoginDialog: false
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    username: (state) => state.user?.username || '',
    nickname: (state) => state.user?.nickname || state.user?.username || ''
  },

  actions: {
    async login(credentials) {
      const res = await login(credentials)
      if (res.code === 200) {
        this.user = {
          id: res.data.userId,
          username: res.data.username,
          nickname: res.data.nickname
        }
        this.token = res.data.token
        localStorage.setItem('user', JSON.stringify(this.user))
        localStorage.setItem('token', this.token)
        this.showLoginDialog = false
        return true
      }
      throw new Error(res.message || '登录失败')
    },

    async register(data) {
      const res = await register(data)
      if (res.code === 200) {
        this.user = {
          id: res.data.userId,
          username: res.data.username,
          nickname: res.data.nickname
        }
        this.token = res.data.token
        localStorage.setItem('user', JSON.stringify(this.user))
        localStorage.setItem('token', this.token)
        this.showLoginDialog = false
        return true
      }
      throw new Error(res.message || '注册失败')
    },

    logout() {
      this.user = null
      this.token = null
      localStorage.removeItem('user')
      localStorage.removeItem('token')
    },

    openLoginDialog() {
      this.showLoginDialog = true
    },

    closeLoginDialog() {
      this.showLoginDialog = false
    }
  }
})
