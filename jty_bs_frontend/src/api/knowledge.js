/**
 * Knowledge Base API — upload, list, detail, delete.
 */
import request from './index'

/** Upload a document (multipart/form-data) */
export function uploadDoc(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/knowledge/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}

/** List documents (paginated) */
export function getDocList(page = 1, size = 20) {
  return request.get('/api/knowledge/list', { params: { page, size } })
}

/** Get document detail (includes content) */
export function getDocDetail(id) {
  return request.get(`/api/knowledge/${id}`)
}

/** Delete a document */
export function deleteDoc(id) {
  return request.delete(`/api/knowledge/${id}`)
}
