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
        <el-empty description="请选择或新建一个对话" :image-size="160">
          <template #image><span style="font-size:80px;">💬</span></template>
        </el-empty>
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
</style>
