<template>
  <div class="message-list" ref="listRef" @scroll="onScroll">
    <!-- Welcome / Empty state -->
    <div v-if="messages.length === 0" class="empty-state">
      <el-empty description="开始和AI对话吧" :image-size="120">
        <template #image>
          <span style="font-size: 64px;">🤖</span>
        </template>
      </el-empty>
    </div>

    <!-- Message bubbles -->
    <ChatBubble
      v-for="msg in messages"
      :key="msg.id"
      :role="msg.role"
      :content="msg.content"
      :create-time="msg.createTime"
      :record-id="msg.role === 'assistant' ? msg.id : null"
      :is-error="msg.isError"
      :streaming="msg.streaming || false"
      @bookmark="(recordId) => $emit('bookmark', recordId)"
    />

    <!-- AI typing indicator -->
    <div v-if="loading" class="loading-indicator">
      <el-avatar :size="36" src="https://img.alicdn.com/imgextra/i1/O1CN01WvHpst1kZxVmNnHnu_!!6000000004697-2-tps-200-200.png" />
      <div class="typing-bubble">
        <div class="typing-dots">
          <span></span><span></span><span></span>
        </div>
      </div>
    </div>

    <!-- Scroll-to-bottom FAB -->
    <transition name="fade">
      <button v-if="showScrollBtn" class="scroll-bottom-btn" @click="scrollToBottom" title="滚动到底部">
        ↓
      </button>
    </transition>
  </div>
</template>

<script setup>
import { ref, watch, nextTick } from 'vue'
import ChatBubble from './ChatBubble.vue'

const props = defineProps({
  messages: { type: Array, default: () => [] },
  loading: { type: Boolean, default: false }
})

defineEmits(['bookmark'])

const listRef = ref(null)
const showScrollBtn = ref(false)

function isNearBottom() {
  if (!listRef.value) return true
  const { scrollTop, scrollHeight, clientHeight } = listRef.value
  return scrollHeight - scrollTop - clientHeight < 80
}

function scrollToBottom() {
  if (listRef.value) {
    listRef.value.scrollTop = listRef.value.scrollHeight
  }
}

function onScroll() {
  showScrollBtn.value = !isNearBottom()
}

// Auto-scroll to bottom when new messages arrive (only if user is near bottom)
watch(() => props.messages.length, () => {
  nextTick(() => {
    if (isNearBottom()) scrollToBottom()
  })
})

watch(() => props.loading, (val) => {
  if (val) {
    nextTick(() => scrollToBottom())
  }
})
</script>

<style scoped>
.message-list {
  flex: 1;
  overflow-y: auto;
  padding: 16px 0;
  background: var(--color-bg);
  display: flex;
  flex-direction: column;
  position: relative;
}
.empty-state {
  margin: auto;
}
.loading-indicator {
  display: flex;
  align-items: flex-end;
  gap: 12px;
  padding: 16px 24px;
}
.typing-bubble {
  background: var(--color-white);
  border-radius: 4px 18px 18px 18px;
  border: 1px solid var(--color-border);
  padding: 14px 18px;
  box-shadow: 0 2px 8px var(--color-shadow);
}
[data-theme='dark'] .typing-bubble {
  background: rgba(120, 110, 200, 0.06);
  border: 1px solid rgba(130, 110, 220, 0.2);
  box-shadow: 0 2px 12px rgba(100, 80, 200, 0.1);
}
.typing-dots {
  display: flex;
  gap: 5px;
  align-items: center;
}
.typing-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-primary);
  animation: typing 1.4s infinite ease-in-out both;
}
[data-theme='dark'] .typing-dots span {
  background: #7c8cf8;
}
.typing-dots span:nth-child(1) { animation-delay: -0.32s; }
.typing-dots span:nth-child(2) { animation-delay: -0.16s; }
.typing-dots span:nth-child(3) { animation-delay: 0s; }
@keyframes typing {
  0%, 80%, 100% { transform: scale(0.4); opacity: 0.3; }
  40% { transform: scale(1); opacity: 1; }
}
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
