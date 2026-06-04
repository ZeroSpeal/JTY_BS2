/**
 * Chat Pinia Store — manages sessions and current messages.
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSessions, getRecords, createSession, askQuestion } from '@/api/chat'

export const useChatStore = defineStore('chat', () => {
  // ---- State ----
  const sessions = ref([])
  const activeSessionId = ref(null)
  const messages = ref([])
  const loading = ref(false)

  // ---- Actions ----

  /** Load all sessions for the current user */
  async function fetchSessions() {
    const data = await getSessions()
    sessions.value = data || []
  }

  /** Switch to a session and load its history */
  async function selectSession(sessionId) {
    activeSessionId.value = sessionId
    const data = await getRecords(sessionId)
    messages.value = data || []
  }

  /** Create a new session */
  async function newSession(title) {
    const session = await createSession({ title: title || 'New Chat' })
    sessions.value.unshift(session)
    activeSessionId.value = session.id
    messages.value = []
    return session
  }

  /** Send a question and receive AI answer */
  async function sendMessage(question, useKnowledge = false) {
    loading.value = true
    // Optimistically add user message
    messages.value.push({
      id: Date.now(),
      role: 'user',
      content: question,
      createTime: new Date().toISOString()
    })

    try {
      const reply = await askQuestion({
        sessionId: activeSessionId.value,
        question,
        useKnowledge
      })
      // Add AI reply
      messages.value.push({
        id: reply.recordId,
        role: 'assistant',
        content: reply.answer,
        createTime: new Date().toISOString()
      })

      // Update session list if title changed
      if (reply.sessionTitle) {
        const s = sessions.value.find(s => s.id === activeSessionId.value)
        if (s) s.title = reply.sessionTitle
      }
    } catch {
      // Error already shown by Axios interceptor
      messages.value.push({
        id: Date.now(),
        role: 'assistant',
        content: '[AI服务暂时不可用，请稍后重试]',
        createTime: new Date().toISOString(),
        isError: true
      })
    } finally {
      loading.value = false
    }
  }

  function reset() {
    sessions.value = []
    activeSessionId.value = null
    messages.value = []
    loading.value = false
  }

  return { sessions, activeSessionId, messages, loading, fetchSessions, selectSession, newSession, sendMessage, reset }
})
