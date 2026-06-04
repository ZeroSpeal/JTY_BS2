/**
 * Global App Store — sidebar, theme, and loading state.
 */
import { defineStore } from 'pinia'
import { ref, watch } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarCollapsed = ref(false)
  const globalLoading = ref(false)

  // ---- Dark mode ----
  const stored = localStorage.getItem('theme')
  const darkMode = ref(stored === 'dark')

  function applyTheme() {
    document.documentElement.setAttribute('data-theme', darkMode.value ? 'dark' : 'light')
  }

  // Apply on init
  applyTheme()

  // Persist and re-apply on change
  watch(darkMode, (val) => {
    localStorage.setItem('theme', val ? 'dark' : 'light')
    applyTheme()
  })

  function toggleDark() {
    darkMode.value = !darkMode.value
  }

  function toggleSidebar() {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }

  function setLoading(val) {
    globalLoading.value = val
  }

  return { sidebarCollapsed, globalLoading, darkMode, toggleDark, toggleSidebar, setLoading }
})
