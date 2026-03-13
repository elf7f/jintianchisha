import { defineStore } from 'pinia'
import { getAuthInfo } from '../api'

export const useUserStore = defineStore('user', {
  state: () => ({
    user: null,
    authChecked: false,
  }),
  actions: {
    setAuth(user) {
      this.user = user
      this.authChecked = true
    },
    clearAuth() {
      this.user = null
      this.authChecked = true
    },
    async fetchProfile() {
      try {
        const user = await getAuthInfo()
        this.user = user
        return user
      } catch (error) {
        this.user = null
        throw error
      } finally {
        this.authChecked = true
      }
    },
  },
})
