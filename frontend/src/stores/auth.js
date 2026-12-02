import { defineStore } from 'pinia'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('smartdine_token') || '',
    role: localStorage.getItem('smartdine_role') || '',
    user: JSON.parse(localStorage.getItem('smartdine_user') || 'null')
  }),
  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.role === 'admin'
  },
  actions: {
    saveSession(payload, role) {
      this.token = payload.token
      this.role = role
      this.user = role === 'admin'
        ? { id: payload.adminId, username: payload.username }
        : { id: payload.userId, nickname: payload.nickname }
      localStorage.setItem('smartdine_token', this.token)
      localStorage.setItem('smartdine_role', role)
      localStorage.setItem('smartdine_user', JSON.stringify(this.user))
    },
    async login(data) {
      const payload = await authApi.login(data)
      this.saveSession(payload, 'member')
      return payload
    },
    async register(data) {
      return authApi.register(data)
    },
    async adminLogin(data) {
      const payload = await authApi.adminLogin(data)
      this.saveSession(payload, 'admin')
      return payload
    },
    logout() {
      this.token = ''
      this.role = ''
      this.user = null
      localStorage.removeItem('smartdine_token')
      localStorage.removeItem('smartdine_role')
      localStorage.removeItem('smartdine_user')
    }
  }
})
