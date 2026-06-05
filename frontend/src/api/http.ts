import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8081',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use((response) => {
  const payload = response.data
  if (payload && payload.success) {
    return payload.data
  }
  return Promise.reject(new Error(payload?.message || '请求失败'))
}, (error) => Promise.reject(error))

export function get<T>(url: string, config?: any): Promise<T> {
  return http.get(url, config) as unknown as Promise<T>
}

export function post<T>(url: string, data?: any, config?: any): Promise<T> {
  return http.post(url, data, config) as unknown as Promise<T>
}

export default http
