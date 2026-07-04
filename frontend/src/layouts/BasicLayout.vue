<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  HomeOutlined,
  EditOutlined,
  FileTextOutlined,
  BarChartOutlined,
  CrownOutlined,
  LogoutOutlined,
  UserOutlined,
} from '@ant-design/icons-vue'
import { useUserStore } from '../stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const username = computed(() => userStore.currentUser?.username ?? '')
const roleLabel = computed(() => {
  const role = userStore.currentUser?.role
  if (role === 'vip') return 'VIP'
  if (role === 'admin') return '管理员'
  return '普通用户'
})

const selectedKeys = computed(() => {
  if (route.path.startsWith('/create')) return ['create']
  if (route.path.startsWith('/articles')) return ['articles']
  if (route.path.startsWith('/vip')) return ['vip']
  if (route.path.startsWith('/statistics')) return ['statistics']
  return ['home']
})

onMounted(async () => {
  try {
    await userStore.fetchQuota()
  } catch {
    // quota may fail silently on layout mount
  }
})

async function handleLogout() {
  try {
    await userStore.logout()
    message.success('已退出登录')
    router.push('/login')
  } catch (e) {
    message.error(e instanceof Error ? e.message : '退出失败')
  }
}

function handleMenuClick({ key }: { key: string }) {
  const map: Record<string, string> = {
    home: '/',
    create: '/create',
    articles: '/articles',
    vip: '/vip',
    statistics: '/statistics',
  }
  router.push(map[key] ?? '/')
}
</script>

<template>
  <a-layout class="layout">
    <a-layout-header class="header">
      <div class="header-left">
        <div class="logo">AI 爆款文章创作器</div>
        <a-menu
          :selected-keys="selectedKeys"
          theme="dark"
          mode="horizontal"
          class="nav-menu"
          @click="handleMenuClick"
        >
          <a-menu-item key="home">
            <HomeOutlined />
            首页
          </a-menu-item>
          <a-menu-item key="create">
            <EditOutlined />
            创作
          </a-menu-item>
          <a-menu-item key="articles">
            <FileTextOutlined />
            我的文章
          </a-menu-item>
          <a-menu-item key="vip">
            <CrownOutlined />
            VIP 会员
          </a-menu-item>
          <a-menu-item key="statistics">
            <BarChartOutlined />
            数据分析
          </a-menu-item>
        </a-menu>
      </div>
      <div class="header-right">
        <a-space :size="16">
          <a-tag v-if="userStore.quota" color="blue">
            今日剩余 {{ userStore.quota.remaining }} / {{ userStore.quota.dailyLimit }} 次
          </a-tag>
          <a-dropdown>
            <a-space class="user-trigger">
              <a-avatar size="small">
                <template #icon><UserOutlined /></template>
              </a-avatar>
              <span>{{ username }}</span>
              <a-tag>{{ roleLabel }}</a-tag>
            </a-space>
            <template #overlay>
              <a-menu>
                <a-menu-item key="logout" @click="handleLogout">
                  <LogoutOutlined />
                  退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </a-space>
      </div>
    </a-layout-header>
    <a-layout-content class="content">
      <router-view />
    </a-layout-content>
  </a-layout>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  background: #001529;
}

.header-left {
  display: flex;
  flex: 1;
  gap: 24px;
  align-items: center;
}

.logo {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
}

.nav-menu {
  flex: 1;
  min-width: 0;
  background: transparent;
  border-bottom: none;
}

.header-right {
  color: #fff;
}

.user-trigger {
  color: #fff;
  cursor: pointer;
}

.content {
  min-height: calc(100vh - 64px);
  padding: 24px;
  background: #f5f5f5;
}
</style>
