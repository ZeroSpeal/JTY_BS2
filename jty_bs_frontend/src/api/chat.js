/**
 * Chat API — sessions, messages, and Q&A.
 */
import request from './index'
import { getToken } from '@/utils/auth'

/** List current user's sessions */
export function getSessions() {
  return request.get('/api/chat/sessions')
}

/** Create a new session */
export function createSession(data) {
  return request.post('/api/chat/sessions', data)
}

/** Rename a session */
export function renameSession(id, data) {
  return request.put(`/api/chat/sessions/${id}`, data)
}

/** Delete a session */
export function deleteSession(id) {
  return request.delete(`/api/chat/sessions/${id}`)
}

/** Ask a question — core Q&A (blocking) */
export function askQuestion(data) {
  return request.post('/api/chat/ask', data)
}

/**
 * Ask a question with SSE streaming.
 * Returns an object with { abort, promise } where:
 * - abort() cancels the request
 * - promise resolves with { recordId, sessionTitle } on completion
 *
 * The onChunk callback receives each text delta as it arrives.
 */
export function askQuestionStream(data, onChunk) {
  const controller = new AbortController()
  const baseURL = import.meta.env.VITE_API_BASE || ''
  const token = getToken()

  const promise = fetch(`${baseURL}/api/chat/ask-stream`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token ? `Bearer ${token}` : ''
    },
    body: JSON.stringify(data),
    signal: controller.signal
  }).then(async response => {
    if (!response.ok) {
      const text = await response.text()
      throw new Error(text || '请求失败')
    }

    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    let recordId = null

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })

      // SSE events are separated by double newlines
      const events = buffer.split('\n\n')
      // Keep last incomplete event in buffer
      buffer = events.pop() || ''

      for (const event of events) {
        const eventType = event.match(/event:(\w+)/)?.[1]
        const dataMatch = event.match(/data:(.*)/)
        const data = dataMatch ? dataMatch[1].trim() : ''

        if (eventType === 'chunk' && data) {
          onChunk(data)
        } else if (eventType === 'done') {
          recordId = parseInt(data) || null
        }
        // event:error is silently ignored — error shown by interceptor
      }
    }

    // Process any remaining data in buffer
    if (buffer.trim()) {
      const dataMatch = buffer.match(/data:(.*)/)
      if (dataMatch) {
        recordId = parseInt(dataMatch[1].trim()) || null
      }
    }

    return { recordId }
  })

  return {
    abort: () => controller.abort(),
    promise
  }
}

/** Load history records for a session */
export function getRecords(sessionId) {
  return request.get(`/api/chat/records/${sessionId}`)
}

/** Create a share link for a session */
export function shareSession(sessionId) {
  return request.post(`/api/chat/sessions/${sessionId}/share`)
}

/** Fetch a shared conversation (public, no auth) */
export function getSharedConversation(token) {
  const baseURL = import.meta.env.VITE_API_BASE || ''
  return fetch(`${baseURL}/api/share/${token}`).then(r => r.json())
}
