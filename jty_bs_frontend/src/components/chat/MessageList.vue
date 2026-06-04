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
      @bookmark="(recordId) => $emit('bookmark', recordId)"
    />

    <!-- Loading indicator -->
    <div v-if="loading" class="loading-indicator">
      <div class="typing-dots">
        <span></span><span></span><span></span>
      </div>
      <span style="font-size:13px;color:var(--color-text-secondary);margin-left:8px;">AI正在思考...</span>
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
  align-items: center;
  padding: 12px 24px;
}
.typing-dots {
  display: flex;
  gap: 4px;
}
.typing-dots span {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-text-secondary);
  animation: typing 1.4s infinite ease-in-out both;
}
.typing-dots span:nth-child(1) { animation-delay: -0.32s; }
.typing-dots span:nth-child(2) { animation-delay: -0.16s; }
.typing-dots span:nth-child(3) { animation-delay: 0s; }
@keyframes typing {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}
.fade-enter-active, .fade-leave-active { transition: opacity 0.2s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }
</style>
