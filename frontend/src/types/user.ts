export interface ApiResult<T = unknown> {
  code: number
  message: string
  data: T
}

export interface UserVO {
  id: number
  username: string
  email?: string
  role: string
  vipExpireTime?: string
  avatar?: string
  createTime?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  checkPassword: string
  email?: string
}

export interface UserQuotaVO {
  dailyLimit: number
  used: number
  remaining: number
}
