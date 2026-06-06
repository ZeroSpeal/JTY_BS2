<template>
  <div class="chat-view">
    <!-- Session Sidebar (left) -->
    <SessionSidebar
      :sessions="chatStore.sessions"
      :active-id="chatStore.activeSessionId"
      :loading="sessionsLoading"
      @select="handleSelectSession"
      @new="handleNewSession"
      @updated="handleSessionsUpdated"
      @export="handleExport"
      @share="handleShare"
    />

    <!-- Chat Area (right) -->
    <div class="chat-area">
      <!-- Empty prompt when no session active -->
      <div v-if="!chatStore.activeSessionId" class="no-session">
        <div class="welcome-screen">
          <div class="welcome-icon">🤖</div>
          <h2>智能知识库问答系统</h2>
          <p class="welcome-desc">基于 DeepSeek 大模型，上传知识库文档后即可获得精准回答</p>
          <div class="quick-actions">
            <el-button type="primary" size="large" :icon="Plus" @click="handleNewSession('New Chat')">
              开始新对话
            </el-button>
            <el-button size="large" @click="$router.push('/knowledge')">
              上传知识库
            </el-button>
          </div>
          <div class="quick-prompts">
            <p class="prompt-label">💡 试试这些问题：</p>
            <div class="prompt-chips">
              <el-tag
                v-for="q in sampleQuestions"
                :key="q"
                class="prompt-chip"
                :disable-transitions="false"
                @click="handleSend(q)"
              >
                {{ q }}
              </el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- Active chat -->
      <template v-else>
        <!-- Messages -->
        <MessageList
          :messages="chatStore.messages"
          :loading="chatStore.loading"
          @bookmark="handleBookmark"
        />

        <!-- Input -->
        <ChatInput
          :disabled="chatStore.loading"
          :knowledge-mode="knowledgeMode"
          :role-type="roleType"
          @send="handleSend"
          @stop="handleStop"
          @toggle-knowledge="knowledgeMode = $event"
          @role-change="roleType = $event"
        />
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useChatStore } from '@/stores/chat'
import { useAppStore } from '@/stores/app'
import { addCollect } from '@/api/collect'
import { shareSession } from '@/api/chat'
import { useShortcuts } from '@/composables/useShortcuts'
import SessionSidebar from '@/components/chat/SessionSidebar.vue'
import MessageList from '@/components/chat/MessageList.vue'
import ChatInput from '@/components/chat/ChatInput.vue'

const chatStore = useChatStore()
const appStore = useAppStore()
const sessionsLoading = ref(false)
const knowledgeMode = ref(false)
const roleType = ref('default')

const sampleQuestions = [
  '什么是机器学习？',
  '用Python写一个快速排序',
  '如何优化数据库查询性能？',
  '请解释RESTful API设计原则'
]

onMounted(async () => {
  await handleSessionsUpdated()
  // Auto-select first session if any
  if (chatStore.sessions.length > 0) {
    await handleSelectSession(chatStore.sessions[0].id)
  }
})

async function handleSessionsUpdated() {
  sessionsLoading.value = true
  try {
    await chatStore.fetchSessions()
  } finally {
    sessionsLoading.value = false
  }
}

async function handleSelectSession(sessionId) {
  await chatStore.selectSession(sessionId)
}

async function handleNewSession(title) {
  await chatStore.newSession(title)
}

async function handleSend(question) {
  // Auto-create session if none active
  if (!chatStore.activeSessionId) {
    await chatStore.newSession(question.length > 30 ? question.substring(0, 30) + '...' : question)
  }
  await chatStore.sendMessage(question, knowledgeMode.value)
}

function handleStop() {
  chatStore.stopGeneration()
}

function handleRegenerate() {
  chatStore.regenerate()
}

async function handleExport(sessionId) {
  try {
    const token = localStorage.getItem('token') || ''
    const baseURL = import.meta.env.VITE_API_BASE || ''
    const response = await fetch(`${baseURL}/api/chat/sessions/${sessionId}/export`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    if (!response.ok) throw new Error('Export failed')
    const blob = await response.blob()
    const url = URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `conversation_${sessionId}.md`
    document.body.appendChild(a)
    a.click()
    document.body.removeChild(a)
    URL.revokeObjectURL(url)
    ElMessage.success('导出成功')
  } catch {
    ElMessage.error('导出失败')
  }
}

// Keyboard shortcuts
useShortcuts({
  onNewChat: () => handleNewSession('New Chat'),
  onToggleDark: () => appStore.toggleDark(),
  onEscape: () => { if (chatStore.loading) chatStore.stopGeneration() }
})

async function handleBookmark(recordId) {
  if (!recordId) return
  try {
    await addCollect(recordId)
    ElMessage.success('已收藏')
  } catch {
    ElMessage.error('收藏失败')
  }
}

async function handleShare(sessionId) {
  try {
    const res = await shareSession(sessionId)
    const fullUrl = window.location.origin + res.data.shareUrl
    await navigator.clipboard.writeText(fullUrl)
    ElMessage.success('分享链接已复制到剪贴板')
  } catch {
    ElMessage.error('分享失败')
  }
}
</script>

<style scoped>
.chat-view {
  display: flex;
  height: 100%;
}
.chat-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}
.no-session {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
}
.welcome-screen {
  text-align: center;
  padding: 40px 24px;
  max-width: 520px;
}
.welcome-icon {
  font-size: 72px;
  margin-bottom: 16px;
  animation: float 3s ease-in-out infinite;
}
@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-8px); }
}
.welcome-screen h2 {
  font-size: 22px;
  color: var(--color-text);
  margin: 0 0 8px 0;
}
.welcome-desc {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0 0 24px 0;
  line-height: 1.6;
}
.quick-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 32px;
}
.quick-prompts {
  text-align: left;
}
.prompt-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 12px;
}
.prompt-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.prompt-chip {
  cursor: pointer;
  transition: all var(--transition-fast);
  background: var(--color-bg-light);
  border-color: var(--color-border);
  color: var(--color-text);
}
.prompt-chip:hover {
  background: var(--color-bg-hover);
  color: var(--color-primary);
  border-color: var(--color-primary);
}
</style>
