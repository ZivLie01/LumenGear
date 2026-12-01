import { defineStore } from 'pinia'

const KEY = 'lumengear.auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: '',
    user: null
  }),
  getters: {
    role: (state) => state.user?.role || ''
  },
  actions: {
    hydrate() {
      try {
        const saved = JSON.parse(localStorage.getItem(KEY) || 'null')
        if (saved?.token && saved.user) {
          this.token = saved.token
          this.user = saved.user
        }
      } catch {
        localStorage.removeItem(KEY)
      }
    },
    setSession(token, user) {
      this.token = token
      this.user = user
      localStorage.setItem(KEY, JSON.stringify({ token, user }))
    },
    clear() {
      this.token = ''
      this.user = null
      localStorage.removeItem(KEY)
    }
  }
})

export function homePath(role) {
  if (role === 'STAFF') return '/approvals'
  if (role === 'ADMIN') return '/admin/stats'
  return '/gear'
}
