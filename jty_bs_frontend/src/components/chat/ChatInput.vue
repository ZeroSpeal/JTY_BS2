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
            <el-dropdown-item command="default">🤖 通用助手</el-dropdown-item>
            <el-dropdown-item command="programming">💻 编程专家</el-dropdown-item>
            <el-dropdown-item command="study">📖 学习助手</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
      <el-switch
        :model-value="knowledgeMode"
        @update:model-value="$emit('toggleKnowledge', $event)"
        size="small"
        active-text="知识库"
        inactive-text="普通"
      />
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
  border-top: 1px solid var(--color-border);
  background: var(--color-white);
  padding: 12px 24px;
}
.input-toolbar {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 8px;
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
.send-btn {
  height: 40px;
  flex-shrink: 0;
}
</style>
