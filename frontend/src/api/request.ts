import axios from 'axios'
import type { ApiResult } from '../types/user'

const request = axios.create({
  baseURL: '/api',
  withCredentials: true,
  timeout: 60000,
})

request.interceptors.response.use(
  (response) => {
    const data = response.data as ApiResult
    if (data.code !== 0) {
      return Promise.reject(new Error(data.message || '请求失败'))
    }
    return response
  },
  (error) => {
    const message =
      error.response?.data?.message || error.message || '网络错误'
    return Promise.reject(new Error(message))
  },
)

export default request
