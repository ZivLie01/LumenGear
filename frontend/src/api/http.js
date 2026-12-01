import axios from 'axios'
import { showMessage } from '../ui/snackbar'

const KEY = 'lumengear.auth'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  try {
    const saved = JSON.parse(localStorage.getItem(KEY) || 'null')
    if (saved?.token) {
      config.headers.Authorization = `Bearer ${saved.token}`
    }
  } catch {
    localStorage.removeItem(KEY)
  }
  return config
})

http.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || '请求失败'
    const url = error.config?.url || ''
    if (status === 401 && !url.includes('/auth/login')) {
      localStorage.removeItem(KEY)
      if (location.pathname !== '/login') {
        location.assign('/login')
      }
    }
    showMessage(message)
    return Promise.reject(error)
  }
)

export default http
