import { defineStore } from 'pinia'
import { getProfile, login } from '@/api/auth'

export interface AuthProfile {
  userId: number
  username: string
  displayName: string
  role: string
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    profile: null as AuthProfile | null
  }),
  actions: {
    async login(username: string, password: string) {
      const response = await login(username, password)
      this.token = response.token
      this.profile = {
        userId: response.userId,
        username: response.username,
        displayName: response.displayName,
        role: response.role
      }
      localStorage.setItem('token', response.token)
    },
    async fetchProfile() {
      const response = await getProfile()
      this.profile = {
        userId: response.userId,
        username: response.username,
        displayName: response.displayName,
        role: response.role
      }
    },
    logout() {
      this.token = ''
      this.profile = null
      localStorage.removeItem('token')
    }
  }
})
