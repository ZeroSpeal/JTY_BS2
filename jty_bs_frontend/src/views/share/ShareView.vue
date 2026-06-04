<template>
  <div class="share-page">
    <div class="share-container">
      <!-- Header -->
      <div class="share-header">
        <h1>🤖 智能知识库问答系统</h1>
        <p v-if="title" class="share-title">📋 {{ title }}</p>
      </div>

      <!-- Error state -->
      <el-result v-if="error" status="error" :title="error" sub-title="该链接可能已过期或原对话已被删除">
        <template #extra>
          <el-button type="primary" @click="$router.push('/login')">返回登录</el-button>
        </template>
      </el-result>

      <!-- Loading -->
      <div v-else-if="loading" class="share-loading">
        <el-skeleton :rows="4" animated />
      </div>

      <!-- Conversation -->
      <div v-else class="share-messages">
        <div v-if="records.length === 0" class="share-empty">
          <el-empty description="该对话暂无内容" />
        </div>
        <div v-for="(msg, idx) in records" :key="idx" class="share-message">
          <div class="share-msg-header">
            {{ msg.question ? '❓ Question' : '💬 Answer' }}
          </div>
          <div class="share-msg-body" v-html="renderMarkdown(msg.question || msg.answer)"></div>
        </div>
      </div>

      <!-- Footer -->
      <div v-if="!error" class="share-footer">
        <el-button type="primary" @click="$router.push('/login')">💬 开始你的对话</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { getSharedConversation } from '@/api/chat'

marked.setOptions({
  breaks: true,
  gfm: true,
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try { return hljs.highlight(code, { language: lang }).value } catch { /* */ }
    }
    try { return hljs.highlightAuto(code).value } catch { return code }
  }
})

const route = useRoute()
const loading = ref(true)
const error = ref('')
const title = ref('')
const records = ref([])

function renderMarkdown(text) {
  if (!text) return ''
  return marked.parse(text)
}

onMounted(async () => {
  try {
    const token = route.params.token
    const res = await getSharedConversation(token)
    if (res.code === 200 && res.data) {
      title.value = res.data.title || ''
      records.value = res.data.records || []
    } else {
      error.value = res.message || '无法加载分享内容'
    }
  } catch {
    error.value = '无法加载分享内容'
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.share-page {
  min-height: 100vh;
  background: var(--color-bg);
  padding: 40px 16px;
}
.share-container {
  max-width: 800px;
  margin: 0 auto;
  background: var(--color-white);
  border-radius: var(--radius-lg);
  box-shadow: 0 2px 12px var(--color-shadow);
  padding: 32px;
}
.share-header {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--color-border);
}
.share-header h1 {
  font-size: 22px;
  color: var(--color-text);
  margin: 0 0 8px 0;
}
.share-title {
  font-size: 14px;
  color: var(--color-text-secondary);
}
.share-loading {
  padding: 24px 0;
}
.share-messages {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.share-message {
  border: 1px solid var(--color-border);
  border-radius: var(--radius-md);
  overflow: hidden;
}
.share-msg-header {
  background: var(--color-bg-light);
  padding: 8px 16px;
  font-size: 12px;
  font-weight: 600;
  color: var(--color-text-secondary);
  border-bottom: 1px solid var(--color-border);
}
.share-msg-body {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--color-text);
  word-break: break-word;
}
.share-msg-body :deep(pre) {
  background: var(--color-bg);
  border-radius: 4px;
  padding: 12px;
  overflow-x: auto;
}
.share-msg-body :deep(code) {
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  background: var(--color-code-bg);
  padding: 2px 6px;
  border-radius: 3px;
}
.share-footer {
  margin-top: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border);
  text-align: center;
}
.share-empty {
  padding: 40px 0;
}
</style>
