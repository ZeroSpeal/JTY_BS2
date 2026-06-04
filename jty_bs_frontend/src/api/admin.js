/**
 * Admin API — stats, user management, chat records, knowledge docs, batch delete.
 */
import request from './index'

// ---- Statistics ----
export function getUserStats(days = 30) {
  return request.get('/api/admin/stats/users', { params: { days } })
}

export function getChatStats(days = 30) {
  return request.get('/api/admin/stats/chats', { params: { days } })
}

// ---- User Management ----
export function getAdminUsers(params) {
  return request.get('/api/admin/users', { params })
}

export function updateUserStatus(id, status) {
  return request.put(`/api/admin/users/${id}/status`, { status })
}

// ---- Chat Records ----
export function getAdminChatRecords(params) {
  return request.get('/api/admin/chat-records', { params })
}

// ---- Knowledge Docs ----
export function getAdminKnowledgeDocs(params) {
  return request.get('/api/admin/knowledge-docs', { params })
}

// ---- Batch Delete ----
export function batchDelete(data) {
  return request.post('/api/admin/batch-delete', data)
}
