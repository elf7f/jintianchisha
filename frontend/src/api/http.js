import axios from 'axios'

const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080',
  timeout: 30000,
  withCredentials: true,
})

http.interceptors.response.use(
  (response) => {
    const payload = response.data
    if (payload.code !== 200) {
      return Promise.reject(new Error(payload.message || '请求失败'))
    }
    return payload.data
  },
  (error) => {
    if (axios.isAxiosError(error)) {
      if (error.code === 'ECONNABORTED' || error.message?.toLowerCase().includes('timeout')) {
        return Promise.reject(new Error('请求处理时间已超过 30 秒，请稍后重试。'))
      }
      if (error.response?.data?.message) {
        return Promise.reject(new Error(error.response.data.message))
      }
      if (error.request) {
        return Promise.reject(new Error('当前无法连接到服务，请确认后端已启动后再试。'))
      }
    }
    return Promise.reject(new Error(error.message || '请求失败，请稍后重试'))
  },
)

export default http
