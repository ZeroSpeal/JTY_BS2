<template>
  <el-dialog v-model="visible" title="⚙️ API设置" width="520px" top="8vh" :close-on-click-modal="false" @open="handleOpen">
    <el-form :model="form" label-position="top" ref="formRef">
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

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSave">保存并生效</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { getApiConfig, updateApiConfig } from '@/api/settings'

const visible = ref(false)
const saving = ref(false)
const formRef = ref(null)
const form = reactive({ apiUrl: '', apiKey: '', model: '' })

async function handleOpen() {
  try {
    const config = await getApiConfig()
    form.apiUrl = config.apiUrl || ''
    form.apiKey = config.apiKey || ''
    form.model = config.model || ''
  } catch {
    // Error handled by interceptor
  }
}

async function handleSave() {
  saving.value = true
  try {
    await updateApiConfig({
      apiUrl: form.apiUrl,
      apiKey: form.apiKey,
      model: form.model
    })
    ElMessage.success('API配置已更新，立即生效')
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
</style>
