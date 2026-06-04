/**
 * User Pinia Store — manages auth state and user info.
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, getProfile } from '@/api/user'
import { setToken, setUser, removeToken, removeUser, getToken, getUser } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  // ---- State ----
  const token = ref(getToken() || '')
  const userInfo = ref(getUser() || null)

  // ---- Getters ----
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'ADMIN')
  const userId = computed(() => userInfo.value?.id)

  // ---- Actions ----
  async function login(credentials) {
    const result = await loginApi(credentials)
    token.value = result.token
    userInfo.value = result.user
    setToken(result.token)
    setUser(result.user)
    return result
  }

  async function fetchProfile() {
    if (!token.value) return
    try {
      const profile = await getProfile()
      userInfo.value = {
        id: profile.id,
        username: profile.username,
        nickname: profile.nickname,
        avatar: profile.avatar,
        role: profile.role
      }
      setUser(userInfo.value)
    } catch {
      // Token invalid — trigger logout
      logout()
    }
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    removeToken()
    removeUser()
  }

  function updateLocalUser(updates) {
    userInfo.value = { ...userInfo.value, ...updates }
    setUser(userInfo.value)
  }

  return { token, userInfo, isLoggedIn, isAdmin, userId, login, fetchProfile, logout, updateLocalUser }
})
