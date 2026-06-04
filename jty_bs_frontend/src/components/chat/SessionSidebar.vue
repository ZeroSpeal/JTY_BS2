<template>
  <div class="session-sidebar">
    <!-- New Chat + Search -->
    <div class="sidebar-header">
      <el-button type="primary" :icon="Plus" size="small" block @click="handleNewSession">
        新建对话
      </el-button>
      <el-input
        v-if="sessions.length > 0"
        v-model="search"
        placeholder="搜索会话..."
        size="small"
        clearable
        class="session-search"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <!-- Session list -->
    <div class="session-list" v-loading="loading" role="listbox" aria-label="会话列表">
      <div
        v-for="session in filteredSessions"
        :key="session.id"
        class="session-item"
        :class="{ active: session.id === activeId }"
        role="option"
        :aria-selected="session.id === activeId"
        @click="$emit('select', session.id)"
      >
        <div class="session-title">{{ session.title }}</div>
        <el-dropdown trigger="click" @command="(cmd) => handleCommand(cmd, session)">
          <el-button link size="small" class="session-more" @click.stop>
            <el-icon><MoreFilled /></el-icon>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="rename">重命名</el-dropdown-item>
              <el-dropdown-item command="share">🔗 分享</el-dropdown-item>
              <el-dropdown-item command="export">📥 导出</el-dropdown-item>
              <el-dropdown-item command="delete" divided>删除</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
      <el-empty v-if="!loading && sessions.length === 0" description="暂无会话" :image-size="80" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessageBox } from 'element-plus'
import { deleteSession, renameSession } from '@/api/chat'

const props = defineProps({
  sessions: { type: Array, default: () => [] },
  activeId: { type: Number, default: null },
  loading: { type: Boolean, default: false }
})

const emit = defineEmits(['select', 'new', 'updated', 'export', 'share'])

const search = ref('')

const filteredSessions = computed(() => {
  if (!search.value) return props.sessions
  const q = search.value.toLowerCase()
  return props.sessions.filter(s => s.title.toLowerCase().includes(q))
})

async function handleNewSession() {
  try {
    const { value } = await ElMessageBox.prompt('请输入会话标题（可选）', '新建对话', {
      inputPlaceholder: '留空则自动生成标题'
    })
    emit('new', value || 'New Chat')
  } catch { /* cancelled */ }
}

async function handleCommand(cmd, session) {
  if (cmd === 'rename') {
    try {
      const { value } = await ElMessageBox.prompt('请输入新标题', '重命名会话', {
        inputValue: session.title
      })
      if (value) {
        await renameSession(session.id, { title: value })
        emit('updated')
      }
    } catch { /* cancelled */ }
  } else if (cmd === 'delete') {
    try {
      await ElMessageBox.confirm('确定删除此会话及所有聊天记录？', '确认删除', {
        type: 'warning'
      })
      await deleteSession(session.id)
      emit('updated')
    } catch { /* cancelled */ }
  } else if (cmd === 'export') {
    emit('export', session.id)
  } else if (cmd === 'share') {
    emit('share', session.id)
  }
}
</script>

<style scoped>
.session-sidebar {
  width: var(--sidebar-width);
  height: 100%;
  background: var(--color-bg-light);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
}
.sidebar-header { padding: 12px; display: flex; flex-direction: column; gap: 8px; }
.session-search { margin-top: 0; }
.session-list { flex: 1; overflow-y: auto; padding: 0 8px; }
.session-item {
  display: flex;
  align-items: center;
  padding: 10px 12px;
  border-radius: var(--radius-md);
  cursor: pointer;
  margin-bottom: 2px;
  transition: background var(--transition-fast);
  border-left: 3px solid transparent;
}
.session-item:hover { background: var(--color-bg-hover); }
.session-item.active { background: var(--color-bg-active); border-left-color: var(--color-primary); }
.session-title {
  flex: 1;
  font-size: 13px;
  color: var(--color-text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.session-more { opacity: 0; transition: opacity 0.15s; }
.session-item:hover .session-more { opacity: 1; }
</style>
