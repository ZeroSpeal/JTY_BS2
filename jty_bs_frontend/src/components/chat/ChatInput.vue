<template>
  <div class="chat-input-area">
    <!-- Role selector + Knowledge toggle -->
    <div class="input-toolbar">
      <el-dropdown @command="$emit('roleChange', $event)">
        <el-button size="small" link>
          <el-icon><Setting /></el-icon> {{ roleLabel }}
          <el-icon><ArrowDown /></el-icon>
        </el-button>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="default">通用助手</el-dropdown-item>
            <el-dropdown-item command="programming">编程专家</el-dropdown-item>
            <el-dropdown-item command="study">学习助手</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <div
        class="knowledge-toggle"
        :class="{ active: knowledgeMode }"
        @click="$emit('toggleKnowledge', !knowledgeMode)"
        :title="knowledgeMode ? '知识库模式' : '普通模式'"
      >
        <span class="toggle-knob"></span>
      </div>
    </div>
    <!-- Input field -->
    <div class="input-row">
      <el-input
        ref="inputRef"
        v-model="localMessage"
        type="textarea"
        :rows="2"
        placeholder="输入问题，Enter 发送，Shift+Enter 换行，Ctrl+Enter 也发送"
        resize="none"
        :disabled="disabled"
        :maxlength="4000"
        show-word-limit
        @keydown.enter.exact="send"
        @keydown.ctrl.enter="send"
      />
      <el-button
        v-if="disabled"
        type="danger"
        :icon="Promotion"
        @click="$emit('stop')"
        class="send-btn"
      >
        停止
      </el-button>
      <el-button
        v-else
        type="primary"
        :icon="Promotion"
        :disabled="!localMessage.trim()"
        @click="send"
        class="send-btn"
      >
        发送
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, nextTick } from 'vue'
import { Promotion } from '@element-plus/icons-vue'

const props = defineProps({
  disabled: { type: Boolean, default: false },
  knowledgeMode: { type: Boolean, default: false },
  roleType: { type: String, default: 'default' }
})

const emit = defineEmits(['send', 'stop', 'toggleKnowledge', 'roleChange'])

const localMessage = ref('')
const inputRef = ref(null)

const roleLabels = { default: '通用助手', programming: '编程专家', study: '学习助手' }
const roleLabel = computed(() => roleLabels[props.roleType] || '通用助手')

function send() {
  const msg = localMessage.value.trim()
  if (!msg || props.disabled) return
  emit('send', msg)
  localMessage.value = ''
  // Refocus the textarea
  nextTick(() => inputRef.value?.focus())
}
</script>

<style scoped>
.chat-input-area {
  background: rgba(255, 255, 255, 0.72);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid var(--color-border);
  border-radius: 16px 16px 0 0;
  margin: 0 16px 12px 16px;
  padding: 12px 20px;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.04);
}
[data-theme='dark'] .chat-input-area {
  background: rgba(26, 26, 53, 0.78);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  border: 1px solid rgba(100, 80, 200, 0.18);
  box-shadow: 0 -4px 24px rgba(80, 60, 160, 0.15);
}
.input-toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
}
/* ---- Capsule Toggle Switch ---- */
.knowledge-toggle {
  position: relative;
  width: 50px;
  height: 28px;
  background: var(--color-border);
  border-radius: 14px;
  cursor: pointer;
  transition: background var(--transition-fast);
  flex-shrink: 0;
}
.knowledge-toggle.active {
  background: linear-gradient(135deg, #4f7cff, #6c5ce7);
}
.knowledge-toggle .toggle-knob {
  position: absolute;
  top: 3px;
  left: 3px;
  width: 22px;
  height: 22px;
  background: #fff;
  border-radius: 50%;
  transition: transform 0.25s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.15);
}
.knowledge-toggle.active .toggle-knob {
  transform: translateX(22px);
  box-shadow: 0 1px 4px rgba(79, 124, 255, 0.3);
}
.input-row {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}
.input-row :deep(.el-textarea__inner) {
  font-size: 14px;
  line-height: 1.6;
}
.input-row :deep(.el-input__count) {
  bottom: 2px;
  right: 8px;
}
/* ---- Send button with hover float + click ripple ---- */
.send-btn {
  height: 40px;
  flex-shrink: 0;
  transition: all 0.2s ease !important;
  position: relative;
  overflow: hidden;
}
.send-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(79, 124, 255, 0.35) !important;
}
.send-btn:active {
  transform: translateY(0) scale(0.96);
}
.send-btn::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.5s, height 0.5s;
}
.send-btn:active::after {
  width: 200%;
  height: 200%;
}
</style>
