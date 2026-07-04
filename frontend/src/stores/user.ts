import { defineStore } from 'pinia'
import { ref } from 'vue'
import * as userApi from '../api/user'
import type {
  LoginRequest,
  RegisterRequest,
  UserQuotaVO,
  UserVO,
} from '../types/user'

export const useUserStore = defineStore('user', () => {
  const currentUser = ref<UserVO | null>(null)
  const quota = ref<UserQuotaVO | null>(null)

  async function login(data: LoginRequest) {
    const { data: res } = await userApi.login(data)
    currentUser.value = res.data
    await fetchQuota()
  }

  async function register(data: RegisterRequest) {
    await userApi.register(data)
  }

  async function logout() {
    await userApi.logout()
    currentUser.value = null
    quota.value = null
  }

  async function fetchCurrentUser() {
    const { data: res } = await userApi.getCurrentUser()
    currentUser.value = res.data
  }

  async function fetchQuota() {
    const { data: res } = await userApi.getQuota()
    quota.value = res.data
  }

  return {
    currentUser,
    quota,
    login,
    register,
    logout,
    fetchCurrentUser,
    fetchQuota,
  }
})
