<template>
  <el-dialog v-model="visible" title="⚙️ 设置" width="600px" top="6vh" :close-on-click-modal="false" @open="handleOpen">
    <el-tabs v-model="activeTab">
      <!-- Tab 1: API Config -->
      <el-tab-pane label="API配置" name="api">
        <el-form :model="form" label-position="top">
          <el-form-item label="API地址">
            <el-input v-model="form.apiUrl" placeholder="https://api.deepseek.com/v1/chat/completions" />
            <div class="form-hint">支持任意兼容 OpenAI 接口格式的 API 地址</div>
          </el-form-item>
          <el-form-item label="API Key">
            <el-input v-model="form.apiKey" placeholder="sk-..." show-password />
            <div class="form-hint">留空或保持 **** 开头则不修改</div>
          </el-form-item>
          <el-form-item label="模型名称">
            <el-input v-model="form.model" placeholder="deepseek-chat" />
            <div class="form-hint">例如：deepseek-chat / gpt-4o / claude-3-opus 等</div>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <!-- Tab 2: Custom Prompts -->
      <el-tab-pane label="角色Prompt" name="prompts">
        <div class="prompt-section">
          <label class="prompt-label">🤖 通用助手</label>
          <el-input v-model="prompts.default" type="textarea" :rows="4" />
        </div>
        <div class="prompt-section">
          <label class="prompt-label">💻 编程专家</label>
          <el-input v-model="prompts.programming" type="textarea" :rows="4" />
        </div>
        <div class="prompt-section">
          <label class="prompt-label">📖 学习助手</label>
          <el-input v-model="prompts.study" type="textarea" :rows="4" />
        </div>
      </el-tab-pane>
    </el-tabs>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保存并生效</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getApiConfig, updateApiConfig, getPrompts, updatePrompts } from '@/api/settings'

const visible = ref(false)
const saving = ref(false)
const activeTab = ref('api')
const form = reactive({ apiUrl: '', apiKey: '', model: '' })
const prompts = reactive({ default: '', programming: '', study: '' })

async function handleOpen() {
  try {
    const config = await getApiConfig()
    form.apiUrl = config.apiUrl || ''
    form.apiKey = config.apiKey || ''
    form.model = config.model || ''
  } catch { /* handled */ }

  try {
    const data = await getPrompts()
    prompts.default = data.default || ''
    prompts.programming = data.programming || ''
    prompts.study = data.study || ''
  } catch { /* handled */ }
}

async function handleSave() {
  saving.value = true
  try {
    await updateApiConfig({
      apiUrl: form.apiUrl,
      apiKey: form.apiKey,
      model: form.model
    })
    await updatePrompts({
      default: prompts.default,
      programming: prompts.programming,
      study: prompts.study
    })
    ElMessage.success('设置已更新，立即生效')
    visible.value = false
  } catch {
    // Error handled by interceptor
  } finally {
    saving.value = false
  }
}

function show() {
  visible.value = true
}

defineExpose({ show })
</script>

<style scoped>
.form-hint {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}
.prompt-section {
  margin-bottom: var(--spacing-md);
}
.prompt-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
  margin-bottom: 6px;
}
.prompt-section :deep(.el-textarea__inner) {
  font-size: 13px;
  line-height: 1.6;
}
</style>
