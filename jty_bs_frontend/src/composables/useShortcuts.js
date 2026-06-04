/**
 * Keyboard shortcuts composable.
 * Registers global hotkeys that work when focused anywhere in the chat view.
 */
import { onMounted, onUnmounted } from 'vue'

export function useShortcuts(handlers) {
  function onKeydown(e) {
    // Don't fire when typing in input/textarea (Ctrl+Enter is handled by ChatInput)
    const tag = e.target.tagName
    const isInput = tag === 'INPUT' || tag === 'TEXTAREA' || e.target.isContentEditable

    const mod = e.ctrlKey || e.metaKey

    // Ctrl+N — new chat (only when not in input)
    if (mod && e.key === 'n' && handlers.onNewChat) {
      e.preventDefault()
      handlers.onNewChat()
      return
    }

    // Ctrl+D — toggle dark mode
    if (mod && e.key === 'd' && handlers.onToggleDark) {
      e.preventDefault()
      handlers.onToggleDark()
      return
    }

    // Escape — stop generation or blur
    if (e.key === 'Escape' && handlers.onEscape) {
      if (isInput) {
        e.target.blur()
      } else {
        handlers.onEscape()
      }
      return
    }
  }

  onMounted(() => window.addEventListener('keydown', onKeydown))
  onUnmounted(() => window.removeEventListener('keydown', onKeydown))
}
