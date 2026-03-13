import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'
import LoginView from '../views/login/LoginView.vue'
import AppLayout from '../layout/AppLayout.vue'
import RecommendView from '../views/recommend/RecommendView.vue'
import RecordView from '../views/record/RecordView.vue'
import FavoriteView from '../views/favorite/FavoriteView.vue'
import PromptConfigView from '../views/prompt-config/PromptConfigView.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
  },
  {
    path: '/',
    component: AppLayout,
    redirect: '/recommend',
    children: [
      {
        path: 'recommend',
        name: 'recommend',
        component: RecommendView,
        meta: { requiresAuth: true, title: '智能推荐' },
      },
      {
        path: 'record',
        name: 'record',
        component: RecordView,
        meta: { requiresAuth: true, title: '历史记录' },
      },
      {
        path: 'favorite',
        name: 'favorite',
        component: FavoriteView,
        meta: { requiresAuth: true, title: '我的收藏' },
      },
      {
        path: 'prompt-config',
        name: 'prompt-config',
        component: PromptConfigView,
        meta: { requiresAuth: true, title: 'Prompt 配置' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const userStore = useUserStore()
  if (!userStore.authChecked) {
    try {
      await userStore.fetchProfile()
    } catch (error) {
      userStore.clearAuth()
    }
  }
  if (to.meta.requiresAuth && !userStore.user) {
    return '/login'
  }
  if (to.path === '/login' && userStore.user) {
    return '/recommend'
  }
  return true
})

export default router
