<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { addFavorite, deleteRecord, getRecordDetail, getRecordPage, regenerateDiet } from '../../api'
import DietResultCard from '../../components/DietResultCard.vue'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const drawerVisible = ref(false)
const selectedRecord = ref(null)
const query = ref({
  current: 1,
  size: 10,
})

const loadPage = async () => {
  loading.value = true
  try {
    const page = await getRecordPage(query.value)
    records.value = page.records
    total.value = page.total
  } finally {
    loading.value = false
  }
}

const openDetail = async (row) => {
  selectedRecord.value = await getRecordDetail(row.id)
  drawerVisible.value = true
}

const handleFavorite = async (row) => {
  await addFavorite(row.id)
  row.favorite = true
  ElMessage.success('已加入收藏')
}

const handleDelete = async (row) => {
  await ElMessageBox.confirm('删除后将从历史记录中移除，是否继续？', '提示', {
    type: 'warning',
  })
  await deleteRecord(row.id)
  ElMessage.success('记录已删除')
  loadPage()
}

const handleRegenerate = async (row) => {
  try {
    await regenerateDiet(row.id)
    ElMessage.success('已基于历史条件重新生成')
    loadPage()
  } catch (error) {
    ElMessage.error(error.message || '重新生成失败，请稍后重试')
  }
}

onMounted(() => {
  loadPage()
})
</script>

<template>
  <section class="glass-card panel-card">
    <div class="brand-chip">历史沉淀</div>
    <h3 class="section-title">推荐不是一次性聊天，而是可复用的数据</h3>
    <el-table :data="records" v-loading="loading">
      <el-table-column prop="mealType" label="用餐类型" width="120" />
      <el-table-column prop="peopleCount" label="人数" width="80" />
      <el-table-column prop="budgetAmount" label="预算" width="120" />
      <el-table-column prop="diningMode" label="方式" width="120" />
      <el-table-column prop="healthGoal" label="目标" width="140" />
      <el-table-column label="推荐方案" min-width="260">
        <template #default="{ row }">
          <div class="table-plan">
            {{ row.structuredResult?.recommendation || row.aiResult }}
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" min-width="180" />
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="warning" :disabled="row.favorite" @click="handleFavorite(row)">
            {{ row.favorite ? '已收藏' : '收藏' }}
          </el-button>
          <el-button link type="primary" @click="handleRegenerate(row)">重生成</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination
      class="pager"
      layout="total, prev, pager, next"
      :current-page="query.current"
      :page-size="query.size"
      :total="total"
      @current-change="(page) => { query.current = page; loadPage() }"
    />
  </section>

  <el-drawer v-model="drawerVisible" title="推荐详情" size="42%">
    <DietResultCard
      v-if="selectedRecord"
      :result="selectedRecord.structuredResult"
      :raw-content="selectedRecord.aiResult"
    />
  </el-drawer>
</template>

<style scoped>
.panel-card {
  padding: 24px;
}

.table-plan {
  color: var(--text);
  line-height: 1.6;
}

.pager {
  margin-top: 18px;
  justify-content: flex-end;
}
</style>
