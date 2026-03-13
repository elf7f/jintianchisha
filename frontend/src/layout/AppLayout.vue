<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { logout } from '../api'
import { useUserStore } from '../store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const baseMenuItems = [
  { label: '智能推荐', path: '/recommend' },
  { label: '历史记录', path: '/record' },
  { label: '我的收藏', path: '/favorite' },
  { label: 'Prompt 配置', path: '/prompt-config' },
]

const menuItems = computed(() => baseMenuItems)
const pageTitle = computed(() => route.meta.title || '今天吃啥')

const handleLogout = async () => {
  try {
    await logout()
  } catch (error) {
    // 忽略退出接口异常，直接清理本地状态。
  }
  userStore.clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<template>
  <div class="page-shell layout-shell">
    <aside class="layout-aside glass-card">
      <div class="brand-chip">今天吃啥</div>
      <div class="brand-copy">
        <h1>把“晚点再想”变成“现在就吃”</h1>
        <p>围绕预算、人数、食材和口味，快速拿到一份像样的饮食建议。</p>
      </div>
      <nav class="nav-list">
        <router-link
          v-for="item in menuItems"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          {{ item.label }}
        </router-link>
      </nav>
      <div class="user-panel">
        <div>
          <div class="user-name">{{ userStore.user?.nickname || '未登录用户' }}</div>
          <div class="user-meta">{{ userStore.user?.username || '-' }}</div>
        </div>
        <el-button type="primary" plain @click="handleLogout">退出</el-button>
      </div>
    </aside>

    <main class="layout-main">
      <header class="layout-header glass-card">
        <div>
          <div class="brand-chip">AI 饮食推荐助手</div>
          <h2>{{ pageTitle }}</h2>
        </div>
      </header>
      <section class="layout-content">
        <router-view />
      </section>
    </main>
  </div>
</template>

<style scoped>
.layout-shell {
  display: grid;
  grid-template-columns: 320px minmax(0, 1fr);
  gap: 20px;
}

.layout-aside {
  display: flex;
  flex-direction: column;
  gap: 22px;
  padding: 24px;
}

.brand-copy h1 {
  margin: 0 0 10px;
  font-size: 30px;
  line-height: 1.15;
}

.brand-copy p {
  margin: 0;
  color: var(--muted);
  line-height: 1.7;
}

.nav-list {
  display: grid;
  gap: 10px;
}

.nav-item {
  padding: 14px 16px;
  border-radius: 16px;
  color: var(--muted);
  background: rgba(255, 255, 255, 0.5);
  border: 1px solid transparent;
  transition: all 0.2s ease;
}

.nav-item.active,
.nav-item:hover {
  color: var(--primary-deep);
  background: rgba(181, 92, 55, 0.08);
  border-color: rgba(181, 92, 55, 0.16);
}

.user-panel {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-top: auto;
  padding-top: 18px;
  border-top: 1px solid var(--line);
}

.user-name {
  font-weight: 700;
}

.user-meta {
  color: var(--muted);
  font-size: 12px;
}

.layout-main {
  display: grid;
  gap: 20px;
}

.layout-header {
  padding: 20px 24px;
}

.layout-header h2 {
  margin: 10px 0 0;
  font-size: 28px;
}

.layout-content {
  display: grid;
  gap: 20px;
}

@media (max-width: 960px) {
  .layout-shell {
    grid-template-columns: 1fr;
  }
}
</style>
