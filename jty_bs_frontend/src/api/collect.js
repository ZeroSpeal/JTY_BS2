/**
 * Collect/Bookmark API — add, remove, list.
 */
import request from './index'

/** Bookmark a chat record */
export function addCollect(recordId) {
  return request.post(`/api/collect/${recordId}`)
}

/** Remove a bookmark */
export function removeCollect(id) {
  return request.delete(`/api/collect/${id}`)
}

/** List bookmarks (paginated) */
export function getCollectList(page = 1, size = 20) {
  return request.get('/api/collect/list', { params: { page, size } })
}
