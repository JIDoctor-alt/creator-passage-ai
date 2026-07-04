import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/LoginView.vue'),
      meta: { guest: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/RegisterView.vue'),
      meta: { guest: true },
    },
    {
      path: '/',
      component: () => import('../layouts/BasicLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'home',
          component: () => import('../views/HomeView.vue'),
        },
        {
          path: 'create',
          name: 'create',
          component: () => import('../views/CreateView.vue'),
        },
        {
          path: 'articles',
          name: 'articles',
          component: () => import('../views/ArticleListView.vue'),
        },
        {
          path: 'articles/:id',
          name: 'article-detail',
          component: () => import('../views/ArticleDetailView.vue'),
        },
        {
          path: 'vip',
          name: 'vip',
          component: () => import('../views/VipView.vue'),
        },
        {
          path: 'statistics',
          name: 'statistics',
          component: () => import('../views/StatisticsView.vue'),
        },
      ],
    },
  ],
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth) {
    if (!userStore.currentUser) {
      try {
        await userStore.fetchCurrentUser()
      } catch {
        return {
          path: '/login',
          query: { redirect: to.fullPath },
        }
      }
    }
    return true
  }

  if (to.meta.guest && userStore.currentUser) {
    return '/'
  }

  return true
})

export default router
