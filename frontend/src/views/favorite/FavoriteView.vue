<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getFavoritePage, getRecordDetail, removeFavorite } from '../../api'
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
    const page = await getFavoritePage(query.value)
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

const handleRemove = async (row) => {
  await removeFavorite(row.id)
  ElMessage.success('已取消收藏')
  loadPage()
}

onMounted(() => {
  loadPage()
})
</script>

<template>
  <section class="glass-card panel-card">
    <div class="brand-chip">我的收藏</div>
    <h3 class="section-title">把真正会复用的推荐留下来</h3>
    <el-table :data="records" v-loading="loading">
      <el-table-column prop="mealType" label="用餐类型" width="120" />
      <el-table-column prop="budgetAmount" label="预算" width="120" />
      <el-table-column prop="healthGoal" label="目标" width="140" />
      <el-table-column label="推荐方案" min-width="320">
        <template #default="{ row }">
          <div class="table-plan">
            {{ row.structuredResult?.recommendation || row.aiResult }}
          </div>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openDetail(row)">详情</el-button>
          <el-button link type="danger" @click="handleRemove(row)">取消收藏</el-button>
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

  <el-drawer v-model="drawerVisible" title="收藏详情" size="42%">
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
