/**
 * Settings API — API configuration management.
 */
import request from './index'

/** Get current API config (key is masked) */
export function getApiConfig() {
  return request.get('/api/settings/api-config')
}

/** Update API config */
export function updateApiConfig(data) {
  return request.put('/api/settings/api-config', data)
}
