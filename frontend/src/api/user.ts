import request from './request'
import type {
  ApiResult,
  LoginRequest,
  RegisterRequest,
  UserQuotaVO,
  UserVO,
} from '../types/user'

export function login(data: LoginRequest) {
  return request.post<ApiResult<UserVO>>('/user/login', data)
}

export function register(data: RegisterRequest) {
  return request.post<ApiResult<number>>('/user/register', data)
}

export function logout() {
  return request.post<ApiResult<void>>('/user/logout')
}

export function getCurrentUser() {
  return request.get<ApiResult<UserVO>>('/user/current')
}

export function getQuota() {
  return request.get<ApiResult<UserQuotaVO>>('/user/quota')
}
