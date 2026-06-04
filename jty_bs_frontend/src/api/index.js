/**
 * Axios HTTP client instance with:
 * - Automatic Authorization header injection
 * - Unified response unwrapping (callers receive data directly)
 * - Global 401 handling (redirect to login)
 */

import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, logout } from '@/utils/auth'
import router from '@/router'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE || '',
  timeout: 60000
})

// ---- Request Interceptor: inject JWT token ----
service.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

// ---- Response Interceptor: unwrap Result<T> and handle errors ----
service.interceptors.response.use(
  response => {
    const res = response.data
    // Non-200 business code → show error
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // 401 → force logout and redirect
      if (res.code === 401) {
        logout()
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    // Return data payload directly — callers don't need to unwrap
    return res.data
  },
  error => {
    const msg = error.response?.data?.message || error.message || '网络错误'
    ElMessage.error(msg)
    return Promise.reject(error)
  }
)

export default service
