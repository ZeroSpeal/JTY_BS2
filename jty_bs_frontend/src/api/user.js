/**
 * User API — login, register, profile, password.
 */
import request from './index'

/** Register a new account */
export function register(data) {
  return request.post('/api/user/register', data)
}

/** Login — returns { token, user } */
export function login(data) {
  return request.post('/api/user/login', data)
}

/** Get current user profile */
export function getProfile() {
  return request.get('/api/user/profile')
}

/** Update profile (nickname, email, phone, avatar) */
export function updateProfile(data) {
  return request.put('/api/user/profile', data)
}

/** Change password */
export function changePassword(data) {
  return request.put('/api/user/password', data)
}
