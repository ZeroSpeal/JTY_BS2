/**
 * Chat API — sessions, messages, and Q&A.
 */
import request from './index'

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

/** Ask a question — core Q&A */
export function askQuestion(data) {
  return request.post('/api/chat/ask', data)
}

/** Load history records for a session */
export function getRecords(sessionId) {
  return request.get(`/api/chat/records/${sessionId}`)
}
