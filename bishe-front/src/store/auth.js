import { defineStore } from 'pinia'
import { getInfo, login, logout } from '@/api/auth'
import { getToken, removeToken, setToken } from '@/utils/auth'
import { resolveFileUrl } from '@/utils/format'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: getToken(),
    user: null,
    roles: [],
    permissions: [],
    loaded: false
  }),
  getters: {
    avatar: (state) => resolveFileUrl(state.user?.avatar || ''),
    displayName: (state) => state.user?.nickName || state.user?.userName || '员工'
  },
  actions: {
    async login(payload) {
      const res = await login(payload)
      setToken(res.token)
      this.token = res.token
      return this.fetchInfo()
    },
    async fetchInfo() {
      const res = await getInfo()
      this.user = res.user
      this.roles = res.roles || []
      this.permissions = res.permissions || []
      this.loaded = true
      return res
    },
    async logout() {
      if (this.token) {
        try {
          await logout()
        } catch (error) {
          // Ignore logout errors and clear local state.
        }
      }
      this.reset()
    },
    reset() {
      removeToken()
      this.token = ''
      this.user = null
      this.roles = []
      this.permissions = []
      this.loaded = false
    }
  }
})
