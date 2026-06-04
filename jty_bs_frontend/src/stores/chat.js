/**
 * Chat Pinia Store — manages sessions and current messages.
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getSessions, getRecords, createSession, askQuestion, askQuestionStream } from '@/api/chat'

export const useChatStore = defineStore('chat', () => {
  // ---- State ----
  const sessions = ref([])
  const activeSessionId = ref(null)
  const messages = ref([])
  const loading = ref(false)
  let streamController = null  // For aborting active stream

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
    // Convert DB records to message format
    messages.value = (data || []).flatMap(r => [
      { id: r.id + '_q', role: 'user', content: r.question, createTime: r.createTime },
      { id: r.id, role: 'assistant', content: r.answer, createTime: r.createTime }
    ])
  }

  /** Create a new session */
  async function newSession(title) {
    const session = await createSession({ title: title || 'New Chat' })
    sessions.value.unshift(session)
    activeSessionId.value = session.id
    messages.value = []
    return session
  }

  /** Send a question and receive AI answer via SSE streaming */
  async function sendMessage(question, useKnowledge = false) {
    loading.value = true
    // Optimistically add user message
    messages.value.push({
      id: Date.now(),
      role: 'user',
      content: question,
      createTime: new Date().toISOString()
    })

    // Add an empty AI message placeholder that we'll fill in as chunks arrive
    const aiMsgId = Date.now() + 1
    messages.value.push({
      id: aiMsgId,
      role: 'assistant',
      content: '',
      createTime: new Date().toISOString(),
      streaming: true
    })

    try {
      const { abort, promise } = askQuestionStream(
        { sessionId: activeSessionId.value, question, useKnowledge },
        (chunk) => {
          // Append chunk to the streaming message
          const msg = messages.value.find(m => m.id === aiMsgId)
          if (msg) {
            msg.content += chunk
          }
        }
      )
      streamController = abort

      const result = await promise

      // Mark streaming complete
      const msg = messages.value.find(m => m.id === aiMsgId)
      if (msg) {
        msg.streaming = false
        if (result.recordId) msg.id = result.recordId
      }

      // Update session list if this was a new session
      if (!activeSessionId.value || activeSessionId.value === 0) {
        await fetchSessions()
        const last = sessions.value[0]
        if (last) activeSessionId.value = last.id
      }
    } catch (e) {
      if (e.name === 'AbortError') {
        // User stopped generation — keep partial content
        const msg = messages.value.find(m => m.id === aiMsgId)
        if (msg) {
          msg.streaming = false
          if (!msg.content) msg.content = '[已停止生成]'
        }
      } else {
        // Real error — replace with error message
        const msg = messages.value.find(m => m.id === aiMsgId)
        if (msg) {
          msg.content = '[AI服务暂时不可用，请稍后重试]'
          msg.isError = true
          msg.streaming = false
        }
      }
    } finally {
      loading.value = false
      streamController = null
    }
  }

  /** Stop the current streaming generation */
  function stopGeneration() {
    if (streamController) {
      streamController()
      streamController = null
    }
  }

  /** Regenerate the last assistant response */
  async function regenerate() {
    // Remove last assistant message
    const last = messages.value[messages.value.length - 1]
    if (last && last.role === 'assistant') {
      messages.value.pop()
      // Re-send the last user question
      const userMsg = messages.value[messages.value.length - 1]
      if (userMsg && userMsg.role === 'user') {
        await sendMessage(userMsg.content)
      }
    }
  }

  function reset() {
    sessions.value = []
    activeSessionId.value = null
    messages.value = []
    loading.value = false
    streamController = null
  }

  return {
    sessions, activeSessionId, messages, loading,
    fetchSessions, selectSession, newSession, sendMessage,
    stopGeneration, regenerate, reset
  }
})
