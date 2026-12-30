import { defineStore } from 'pinia'

import { fetchMe, login as apiLogin, logout as apiLogout } from '@/api/auth'
import type { UserInfo } from '@/types/models'

interface AuthState {
  user: UserInfo | null
  loaded: boolean
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    user: null,
    loaded: false
  }),
  getters: {
    isLoggedIn: (state) => !!state.user,
    role: (state) => state.user?.primaryRole ?? ''
  },
  actions: {
    async login(username: string, password: string) {
      this.user = await apiLogin(username, password)
      this.loaded = true
    },
    async fetchMe() {
      try {
        this.user = await fetchMe()
      } catch {
        this.user = null
      } finally {
        this.loaded = true
      }
    },
    async logout() {
      try {
        await apiLogout()
      } catch {
        // 即使后端登出失败也清空本地状态
      }
      this.user = null
    }
  }
})
