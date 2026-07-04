<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { LockOutlined, MailOutlined, UserOutlined } from '@ant-design/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  checkPassword: '',
  email: '',
})

async function onFinish() {
  if (form.password !== form.checkPassword) {
    message.error('两次密码不一致')
    return
  }
  loading.value = true
  try {
    await userStore.register({
      username: form.username,
      password: form.password,
      checkPassword: form.checkPassword,
      email: form.email || undefined,
    })
    message.success('注册成功，请登录')
    router.push('/login')
  } catch (e) {
    message.error(e instanceof Error ? e.message : '注册失败')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <a-card class="auth-card" title="注册" :bordered="false">
      <a-form :model="form" layout="vertical" @finish="onFinish">
        <a-form-item
          label="用户名"
          name="username"
          :rules="[
            { required: true, message: '请输入用户名' },
            { min: 4, max: 32, message: '用户名长度为 4-32 位' },
          ]"
        >
          <a-input
            v-model:value="form.username"
            placeholder="4-32 位用户名"
            size="large"
          >
            <template #prefix><UserOutlined /></template>
          </a-input>
        </a-form-item>
        <a-form-item
          label="邮箱"
          name="email"
          :rules="[{ type: 'email', message: '邮箱格式不正确' }]"
        >
          <a-input
            v-model:value="form.email"
            placeholder="选填"
            size="large"
          >
            <template #prefix><MailOutlined /></template>
          </a-input>
        </a-form-item>
        <a-form-item
          label="密码"
          name="password"
          :rules="[
            { required: true, message: '请输入密码' },
            { min: 6, max: 32, message: '密码长度为 6-32 位' },
          ]"
        >
          <a-input-password
            v-model:value="form.password"
            placeholder="6-32 位密码"
            size="large"
          >
            <template #prefix><LockOutlined /></template>
          </a-input-password>
        </a-form-item>
        <a-form-item
          label="确认密码"
          name="checkPassword"
          :rules="[{ required: true, message: '请再次输入密码' }]"
        >
          <a-input-password
            v-model:value="form.checkPassword"
            placeholder="再次输入密码"
            size="large"
          >
            <template #prefix><LockOutlined /></template>
          </a-input-password>
        </a-form-item>
        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            block
            size="large"
            :loading="loading"
          >
            注册
          </a-button>
        </a-form-item>
        <div class="auth-footer">
          已有账号？
          <router-link to="/login">去登录</router-link>
        </div>
      </a-form>
    </a-card>
  </div>
</template>

<style scoped>
.auth-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.auth-card {
  width: 100%;
  max-width: 420px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.12);
}

.auth-footer {
  text-align: center;
  color: rgba(0, 0, 0, 0.65);
}
</style>
