import request from './request'
import type { ApiResult } from '../types/user'

export interface VipPlanVO {
  name: string
  amount: number
  currency: string
  priceDisplay: string
  durationDays: number
  dailyQuota: number
  normalDailyQuota: number
  benefits: string[]
  currentVip: boolean
  vipExpireTime?: string
}

export interface PaymentVO {
  id: number
  amount: number
  currency: string
  status: string
  planType: string
  createTime?: string
}

export interface CheckoutResponse {
  checkoutUrl: string
  sessionId: string
}

export function getVipPlan() {
  return request.get<ApiResult<VipPlanVO>>('/payment/vip-plan')
}

export function createCheckout() {
  return request.post<ApiResult<CheckoutResponse>>('/payment/create-checkout')
}

export function listPayments() {
  return request.get<ApiResult<PaymentVO[]>>('/payment/list')
}
