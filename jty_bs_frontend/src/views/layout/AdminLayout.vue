<template>
  <el-container class="admin-layout">
    <!-- Sidebar -->
    <el-aside :width="sidebarCollapsed ? '64px' : '220px'" class="admin-sidebar">
      <div class="sidebar-header">
        <span v-if="!sidebarCollapsed">🔧 管理后台</span>
        <span v-else>🔧</span>
      </div>
      <SidebarMenu :collapsed="sidebarCollapsed" />
    </el-aside>

    <!-- Right Content -->
    <el-container>
      <el-header class="admin-header">
        <el-button :icon="Fold" @click="toggleSidebar" text />
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/admin' }">管理后台</el-breadcrumb-item>
          <el-breadcrumb-item>{{ currentTitle }}</el-breadcrumb-item>
        </el-breadcrumb>
        <div class="header-actions">
          <el-button @click="backToChat">返回前台</el-button>
          <el-dropdown @command="handleCommand">
            <span class="admin-user">{{ userStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-item command="theme">
                {{ appStore.darkMode ? '☀️ 切换亮色' : '🌙 切换暗色' }}
              </el-dropdown-item>
              <el-dropdown-item command="settings">⚙️ API设置</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>

    <!-- API Settings Dialog -->
    <ApiSettingsDialog ref="settingsDialogRef" />
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Fold } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useAppStore } from '@/stores/app'
import { useChatStore } from '@/stores/chat'
import { logout } from '@/utils/auth'
import SidebarMenu from '@/components/admin/SidebarMenu.vue'
import ApiSettingsDialog from '@/components/common/ApiSettingsDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()
const chatStore = useChatStore()
const settingsDialogRef = ref(null)

const sidebarCollapsed = computed(() => appStore.sidebarCollapsed)
const toggleSidebar = () => appStore.toggleSidebar()

const currentTitle = computed(() => route.meta.title || '')

function handleCommand(cmd) {
  if (cmd === 'theme') {
    appStore.toggleDark()
  } else if (cmd === 'settings') {
    settingsDialogRef.value.show()
  } else if (cmd === 'logout') {
    handleLogout()
  }
}

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '确认退出', { type: 'warning' })
  } catch {
    return
  }
  logout()
  userStore.logout()
  chatStore.reset()
  router.push('/login')
}

function backToChat() {
  router.push('/chat')
}
</script>

<style scoped>
.admin-layout { min-height: 100vh; }
.admin-sidebar {
  background: var(--color-sidebar);
  transition: width var(--transition-normal);
  overflow: hidden;
}
.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-white);
  font-size: 16px;
  font-weight: 600;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.admin-header {
  display: flex;
  align-items: center;
  gap: 16px;
  background: var(--color-white);
  border-bottom: 1px solid var(--color-border);
  height: 60px;
}
.header-actions {
  margin-left: auto;
  display: flex;
  align-items: center;
  gap: 12px;
}
.admin-user { cursor: pointer; color: var(--color-primary); }
.admin-main { background: var(--color-bg); padding: 20px; min-height: calc(100vh - 60px); }
</style>
