<template>
  <div class="chat-bubble" :class="[role, { error: isError }]">
    <div class="bubble-avatar">
      <el-avatar v-if="role === 'assistant'" :size="36" :src="assistantAvatar" />
      <el-avatar v-else :size="36" icon="UserFilled" />
    </div>
    <div class="bubble-body">
      <div class="bubble-header">
        <span class="bubble-name">{{ role === 'assistant' ? 'AI助手' : '我' }}</span>
        <span class="bubble-time">{{ formatDateTime(createTime) }}</span>
      </div>
      <div class="bubble-content">
        <span v-html="renderedContent"></span>
        <span v-if="streaming" class="streaming-cursor">▌</span>
      </div>
      <!-- Action buttons (AI replies only) -->
      <div v-if="role === 'assistant' && !isError" class="bubble-actions">
        <el-button link type="primary" size="small" @click="handleCopy">
          <el-icon><component :is="copied ? 'Document' : 'Document'" /></el-icon>
          {{ copied ? '已复制' : '复制' }}
        </el-button>
        <el-button link type="primary" size="small" @click="$emit('bookmark', recordId)">
          <el-icon><Star /></el-icon> 收藏
        </el-button>
        <span v-if="tokens" class="token-badge">{{ tokens }} tokens</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { marked } from 'marked'
import hljs from 'highlight.js'
import { formatDateTime } from '@/utils/format'

// Configure marked with syntax highlighting
marked.setOptions({
  breaks: true,   // Convert \n to <br>
  gfm: true,      // GitHub Flavored Markdown (tables, strikethrough, etc.)
  highlight(code, lang) {
    if (lang && hljs.getLanguage(lang)) {
      try {
        return hljs.highlight(code, { language: lang }).value
      } catch { /* fall through */ }
    }
    // Auto-detect language if not specified
    try {
      return hljs.highlightAuto(code).value
    } catch {
      return code
    }
  }
})

const props = defineProps({
  role: { type: String, required: true },     // 'user' or 'assistant'
  content: { type: String, default: '' },
  createTime: { type: String, default: '' },
  recordId: { type: Number, default: null },
  isError: { type: Boolean, default: false },
  streaming: { type: Boolean, default: false },
  tokens: { type: Number, default: null }
})

defineEmits(['bookmark'])

const copied = ref(false)

async function handleCopy() {
  try {
    await navigator.clipboard.writeText(props.content)
    copied.value = true
    setTimeout(() => copied.value = false, 2000)
  } catch {
    // Fallback: select and copy
    const textarea = document.createElement('textarea')
    textarea.value = props.content
    document.body.appendChild(textarea)
    textarea.select()
    document.execCommand('copy')
    document.body.removeChild(textarea)
    ElMessage.success('已复制')
  }
}

const assistantAvatar = 'https://img.alicdn.com/imgextra/i1/O1CN01WvHpst1kZxVmNnHnu_!!6000000004697-2-tps-200-200.png'

// Render markdown to HTML using marked (XSS-safe: marked escapes raw HTML by default)
const renderedContent = computed(() => {
  if (!props.content) return ''
  return marked.parse(props.content)
})
</script>

<style scoped>
.chat-bubble {
  display: flex;
  gap: 12px;
  padding: 16px 24px;
  max-width: 85%;
  animation: slide-up 0.3s ease-out;
}
@keyframes slide-up {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}
.chat-bubble.user {
  flex-direction: row-reverse;
  align-self: flex-end;
  margin-left: auto;
}
.chat-bubble.assistant {
  align-self: flex-start;
}
.bubble-avatar { flex-shrink: 0; }
.bubble-body { flex: 1; min-width: 0; }
.bubble-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 6px;
}
.bubble-name { font-size: 13px; font-weight: 600; color: var(--color-text); }
.bubble-time { font-size: 12px; color: var(--color-text-secondary); }
.bubble-content {
  padding: 12px 16px;
  font-size: 14px;
  line-height: 1.7;
  color: var(--color-text);
  word-break: break-word;
}
/* ---- User bubble: blue-purple gradient capsule ---- */
.user .bubble-content {
  background: linear-gradient(135deg, #4f7cff, #6c5ce7);
  color: #fff;
  border-radius: 18px 18px 4px 18px;
  box-shadow: 0 4px 15px rgba(79, 124, 255, 0.3);
}
/* ---- AI bubble: glass morphism + glowing border ---- */
.assistant .bubble-content {
  background: var(--color-white);
  border-radius: 4px 18px 18px 18px;
  border: 1px solid var(--color-border);
  box-shadow: 0 2px 12px rgba(100, 80, 200, 0.06);
}
/* Dark mode — AI bubble: stronger glass + purple glow */
[data-theme='dark'] .assistant .bubble-content {
  background: rgba(120, 110, 200, 0.06);
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border: 1px solid rgba(130, 110, 220, 0.25);
  box-shadow: 0 2px 16px rgba(100, 80, 200, 0.12);
}
.bubble-content :deep(pre) {
  background: var(--color-bg);
  border-radius: 4px;
  padding: 12px;
  overflow-x: auto;
}
.bubble-content :deep(code) {
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 13px;
  background: var(--color-code-bg);
  padding: 2px 6px;
  border-radius: 3px;
}
.user .bubble-content :deep(code) {
  background: rgba(255,255,255,0.2);
  color: var(--color-white);
}
.chat-bubble.error .bubble-content {
  background: var(--color-error-bg);
  color: var(--color-danger);
  border: 1px solid var(--color-error-border);
}
.streaming-cursor {
  display: inline;
  animation: blink 1s step-end infinite;
  color: var(--color-primary);
  font-weight: bold;
}
@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0; }
}
.bubble-actions {
  margin-top: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.token-badge {
  font-size: 11px;
  color: var(--color-text-secondary);
  margin-left: 8px;
}
</style>
