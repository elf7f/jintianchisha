<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getPromptTemplatePage, savePromptTemplate } from '../../api'

const prompts = ref([])
const promptDialogVisible = ref(false)
const promptLoading = ref(false)

const promptForm = reactive({
  id: null,
  templateName: '',
  templateType: 'GENERAL',
  templateContent: '',
  status: 1,
})

const loadPrompts = async () => {
  const promptPage = await getPromptTemplatePage({ current: 1, size: 20 })
  prompts.value = promptPage.records
}

const openPromptDialog = (row) => {
  Object.assign(promptForm, row || {
    id: null,
    templateName: '',
    templateType: 'GENERAL',
    templateContent: '',
    status: 1,
  })
  promptDialogVisible.value = true
}

const handleSavePrompt = async () => {
  promptLoading.value = true
  try {
    await savePromptTemplate(promptForm)
    ElMessage.success('Prompt 模板已保存')
    promptDialogVisible.value = false
    await loadPrompts()
  } finally {
    promptLoading.value = false
  }
}

onMounted(() => {
  loadPrompts().catch(() => {})
})
</script>

<template>
  <section class="glass-card panel-card">
    <div class="panel-head">
      <div>
        <div class="brand-chip">Prompt 配置</div>
        <h3 class="section-title">模板维护</h3>
        <p class="section-copy">这里只保留推荐模板配置，用来调整不同饮食场景下的提示词策略。</p>
      </div>
      <el-button type="primary" @click="openPromptDialog()">新增模板</el-button>
    </div>
    <el-table :data="prompts">
      <el-table-column prop="templateName" label="名称" width="180" />
      <el-table-column prop="templateType" label="类型" width="120" />
      <el-table-column prop="status" label="状态" width="100" />
      <el-table-column prop="templateContent" label="内容" min-width="420" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button link type="primary" @click="openPromptDialog(row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
  </section>

  <el-dialog v-model="promptDialogVisible" title="Prompt 模板" width="680px">
    <el-form :model="promptForm" label-position="top">
      <div class="grid-2">
        <el-form-item label="模板名称">
          <el-input v-model="promptForm.templateName" />
        </el-form-item>
        <el-form-item label="模板类型">
          <el-select v-model="promptForm.templateType">
            <el-option label="GENERAL" value="GENERAL" />
            <el-option label="GROUP" value="GROUP" />
            <el-option label="SLIM" value="SLIM" />
            <el-option label="HOME" value="HOME" />
          </el-select>
        </el-form-item>
      </div>
      <el-form-item label="模板内容">
        <el-input v-model="promptForm.templateContent" type="textarea" :rows="6" />
      </el-form-item>
      <el-form-item label="状态">
        <el-radio-group v-model="promptForm.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">禁用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="promptDialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="promptLoading" @click="handleSavePrompt">保存</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.panel-card {
  padding: 24px;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.grid-2 {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.section-copy {
  margin: 10px 0 0;
  color: var(--muted);
  line-height: 1.7;
}
</style>
