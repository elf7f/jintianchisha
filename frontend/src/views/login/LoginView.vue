<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAiStatus, login } from '../../api'
import { useUserStore } from '../../store/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const aiStatus = ref(null)

const loginForm = reactive({
  username: 'test01',
  password: '123456',
})

const handleLogin = async () => {
  loading.value = true
  try {
    const result = await login(loginForm)
    userStore.setAuth(result)
    ElMessage.success('登录成功')
    router.push('/recommend')
  } finally {
    loading.value = false
  }
}

const loadAiStatus = async () => {
  try {
    aiStatus.value = await getAiStatus()
  } catch (error) {
    aiStatus.value = null
  }
}

onMounted(() => {
  loadAiStatus()
})
</script>

<template>
  <div class="page-shell login-shell">
    <section class="login-intro glass-card">
      <div class="brand-chip">今天吃啥</div>
      <h1>别再刷半小时外卖。</h1>
      <p>
        输入几条条件，系统就给你一份结构化建议：吃什么、为什么、预算怎么控、还有替换方案。
      </p>
      <ul class="intro-points">
        <li>适合一个人纠结、多人聚餐、减脂轻食、宿舍做饭</li>
        <li>保留历史记录和收藏结果，方便复用常见方案</li>
        <li>后端已对齐推荐、历史、收藏、后台接口</li>
      </ul>
    </section>

    <section class="login-panel glass-card">
      <el-alert
        v-if="aiStatus && !aiStatus.configured"
        :title="aiStatus.message"
        type="warning"
        :closable="false"
        show-icon
        class="status-alert"
      />
      <div class="brand-chip">登录入口</div>
      <h2 class="login-title">先进入系统，再开始生成建议</h2>
      <el-form :model="loginForm" label-position="top">
        <el-form-item label="用户名">
          <el-input v-model="loginForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="loginForm.password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="submit-btn" @click="handleLogin">
          进入系统
        </el-button>
      </el-form>
      <p class="tips">内置演示账号：`test01 / 123456`。</p>
    </section>
  </div>
</template>

<style scoped>
.login-shell {
  display: grid;
  grid-template-columns: 1.1fr 0.9fr;
  gap: 20px;
  align-items: stretch;
}

.login-intro,
.login-panel {
  padding: 32px;
}

.login-intro h1 {
  margin: 22px 0 14px;
  font-size: 52px;
  line-height: 1;
}

.login-intro p {
  margin: 0;
  color: var(--muted);
  line-height: 1.8;
  font-size: 16px;
}

.intro-points {
  margin: 28px 0 0;
  padding-left: 18px;
  line-height: 2;
  color: var(--text);
}

.submit-btn {
  width: 100%;
  margin-top: 12px;
}

.login-title {
  margin: 14px 0 18px;
  font-size: 28px;
}

.tips {
  margin: 18px 0 0;
  color: var(--muted);
}

.status-alert {
  margin-bottom: 18px;
}

@media (max-width: 960px) {
  .login-shell {
    grid-template-columns: 1fr;
  }

  .login-intro h1 {
    font-size: 40px;
  }
}
</style>
