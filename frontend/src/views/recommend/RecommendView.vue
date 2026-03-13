<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { addFavorite, getAiStatus, recommendDiet, regenerateDiet } from '../../api'
import DietResultCard from '../../components/DietResultCard.vue'

const loading = ref(false)
const favoriteLoading = ref(false)
const result = ref(null)
const aiStatus = ref(null)

const form = reactive({
  mealType: '晚餐',
  peopleCount: 1,
  budgetAmount: 30,
  tastePreference: '',
  tabooInfo: '',
  ingredientInfo: '鸡蛋、西红柿、土豆',
  diningMode: '都可以',
  healthGoal: '清淡',
})

const aiAvailable = computed(() => aiStatus.value?.configured !== false)
const submitButtonText = computed(() => (loading.value ? 'AI 正在生成建议...' : '生成饮食建议'))
const resultEmptyDescription = computed(() => (
  loading.value
    ? 'AI 正在结合人数、预算和食材生成建议，通常会在 30 秒内返回结果。'
    : '提交条件后，这里会出现结构化推荐结果'
))

const loadAiStatus = async () => {
  try {
    aiStatus.value = await getAiStatus()
  } catch (error) {
    aiStatus.value = null
  }
}

const submitRecommend = async () => {
  loading.value = true
  try {
    result.value = await recommendDiet(form)
    ElMessage.success('推荐已生成')
  } catch (error) {
    ElMessage.error(error.message || '推荐生成失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

const handleFavorite = async () => {
  if (!result.value?.recordId) return
  favoriteLoading.value = true
  try {
    await addFavorite(result.value.recordId)
    ElMessage.success('已加入收藏')
  } finally {
    favoriteLoading.value = false
  }
}

const handleRegenerate = async () => {
  if (!result.value?.recordId) return
  loading.value = true
  try {
    result.value = await regenerateDiet(result.value.recordId)
    ElMessage.success('已重新生成推荐')
  } catch (error) {
    ElMessage.error(error.message || '重新生成失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadAiStatus()
})
</script>

<template>
  <div class="recommend-grid">
    <section class="glass-card panel-card">
      <div class="brand-chip">本次条件</div>
      <h3 class="section-title">先告诉系统，你现在是什么局面</h3>
      <el-alert
        v-if="aiStatus && !aiStatus.configured"
        :title="aiStatus.message"
        type="warning"
        :closable="false"
        show-icon
        class="status-alert"
      />
      <el-alert
        v-if="loading"
        title="AI 正在生成饮食建议，请先不要重复点击或离开当前页面。"
        type="info"
        :closable="false"
        show-icon
        class="status-alert"
      />
      <el-form :model="form" label-position="top" class="recommend-form">
        <div class="grid-2">
          <el-form-item label="用餐类型">
            <el-select v-model="form.mealType">
              <el-option label="早餐" value="早餐" />
              <el-option label="午餐" value="午餐" />
              <el-option label="晚餐" value="晚餐" />
              <el-option label="夜宵" value="夜宵" />
            </el-select>
          </el-form-item>
          <el-form-item label="用餐人数">
            <el-input-number v-model="form.peopleCount" :min="1" :max="10" class="full-width" />
          </el-form-item>
        </div>

        <div class="grid-2">
          <el-form-item label="预算（元）">
            <el-input-number v-model="form.budgetAmount" :min="1" :step="5" class="full-width" />
          </el-form-item>
          <el-form-item label="用餐方式">
            <el-select v-model="form.diningMode">
              <el-option label="外卖" value="外卖" />
              <el-option label="自己做" value="自己做" />
              <el-option label="都可以" value="都可以" />
            </el-select>
          </el-form-item>
        </div>

        <el-form-item label="口味偏好">
          <el-input v-model="form.tastePreference" placeholder="例如：微辣、想吃米饭" />
        </el-form-item>
        <el-form-item label="忌口信息">
          <el-input v-model="form.tabooInfo" placeholder="例如：不吃香菜、乳糖不耐受" />
        </el-form-item>
        <el-form-item label="当前食材">
          <el-input v-model="form.ingredientInfo" placeholder="例如：鸡蛋、西红柿、土豆" />
        </el-form-item>
        <el-form-item label="饮食目标">
          <el-input v-model="form.healthGoal" placeholder="例如：减脂、清淡、高蛋白" />
        </el-form-item>

        <el-button type="primary" size="large" :loading="loading" :disabled="!aiAvailable" @click="submitRecommend">
          {{ submitButtonText }}
        </el-button>
      </el-form>
    </section>

    <section class="glass-card panel-card result-panel">
      <div class="brand-chip">推荐结果</div>
      <h3 class="section-title">系统不会只说“随便吃点”</h3>
      <div v-if="result" class="result-content">
        <div class="result-meta">
          <span>模板：{{ result.templateName || '通用' }}</span>
          <span>记录 ID：{{ result.recordId }}</span>
        </div>
        <DietResultCard :result="result.structuredResult" :raw-content="result.recommendContent" />
      </div>
      <el-empty v-else :description="resultEmptyDescription" />

      <div class="action-row">
        <el-button :disabled="!result" :loading="favoriteLoading" @click="handleFavorite">收藏结果</el-button>
        <el-button type="primary" plain :disabled="!result || !aiAvailable" :loading="loading" @click="handleRegenerate">
          重新生成
        </el-button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.recommend-grid {
  display: grid;
  grid-template-columns: minmax(340px, 440px) minmax(0, 1fr);
  gap: 20px;
}

.panel-card {
  padding: 24px;
}

.status-alert {
  margin-bottom: 18px;
}

.recommend-form :deep(.el-select),
.recommend-form :deep(.el-input),
.full-width {
  width: 100%;
}

.grid-2 {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.result-panel {
  display: grid;
  gap: 14px;
}

.result-meta {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  color: var(--muted);
}

.action-row {
  display: flex;
  gap: 12px;
  margin-top: auto;
}

@media (max-width: 1080px) {
  .recommend-grid {
    grid-template-columns: 1fr;
  }
}
</style>
