<template>
  <el-container class="main-layout">
    <!-- Top Navigation -->
    <el-header class="main-header">
      <div class="header-left">
        <el-button class="mobile-menu-btn" text aria-label="打开菜单" @click="mobileMenuOpen = !mobileMenuOpen">
          <el-icon :size="22"><component :is="mobileMenuOpen ? 'Close' : 'Menu'" /></el-icon>
        </el-button>
        <span class="logo">🤖 智能知识库问答系统</span>
      </div>
      <div class="header-right" :class="{ 'mobile-open': mobileMenuOpen }">
        <el-menu mode="horizontal" :default-active="activeMenu" router :ellipsis="false" @select="mobileMenuOpen = false">
          <el-menu-item index="/chat">💬 AI对话</el-menu-item>
          <el-menu-item index="/knowledge">📚 知识库</el-menu-item>
          <el-menu-item index="/collect">⭐ 我的收藏</el-menu-item>
        </el-menu>

        <el-dropdown @command="handleCommand" class="user-dropdown">
          <span class="user-info">
            <el-avatar :size="32" :src="userStore.userInfo?.avatar" />
            <span class="nickname">{{ userStore.userInfo?.nickname || userStore.userInfo?.username }}</span>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="theme">
                {{ appStore.darkMode ? '☀️ 切换亮色' : '🌙 切换暗色' }}
              </el-dropdown-item>
              <el-dropdown-item command="settings">⚙️ API设置</el-dropdown-item>
              <el-dropdown-item command="profile">个人信息</el-dropdown-item>
              <el-dropdown-item v-if="userStore.isAdmin" command="admin" divided>管理后台</el-dropdown-item>
              <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <!-- Main Content -->
    <el-main class="main-content">
      <router-view />
    </el-main>

    <!-- API Settings Dialog -->
    <ApiSettingsDialog ref="settingsDialogRef" />
  </el-container>
</template>

<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useChatStore } from '@/stores/chat'
import { useAppStore } from '@/stores/app'
import { logout } from '@/utils/auth'
import ApiSettingsDialog from '@/components/common/ApiSettingsDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const chatStore = useChatStore()
const appStore = useAppStore()

const mobileMenuOpen = ref(false)
const settingsDialogRef = ref(null)

const activeMenu = computed(() => {
  if (route.path.startsWith('/collect')) return '/collect'
  if (route.path.startsWith('/knowledge')) return '/knowledge'
  return '/chat'
})

function handleCommand(cmd) {
  switch (cmd) {
    case 'theme':
      appStore.toggleDark()
      break
    case 'settings':
      settingsDialogRef.value.show()
      break
    case 'profile':
      router.push('/profile')
      break
    case 'admin':
      router.push('/admin')
      break
    case 'logout':
      handleLogout()
      break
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
</script>

<style scoped>
.main-layout { min-height: 100vh; background: var(--color-bg); }
.main-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-white);
  border-bottom: 1px solid var(--color-border);
  padding: 0 24px;
  height: 60px;
}
.header-left { display: flex; align-items: center; gap: 12px; }
.header-left .logo { font-size: 18px; font-weight: 600; color: var(--color-text); }
.mobile-menu-btn { display: none; }
.header-right { display: flex; align-items: center; gap: var(--spacing-md); }
.header-right .el-menu { border-bottom: none; }
.user-dropdown { cursor: pointer; }
.user-info { display: flex; align-items: center; gap: var(--spacing-sm); }
.nickname { font-size: 14px; color: var(--color-text-muted); }
.main-content { padding: 0; height: calc(100vh - 60px); overflow: hidden; }

@media (max-width: 768px) {
  .mobile-menu-btn { display: flex; }
  .header-left .logo { font-size: 15px; }
  .header-right .el-menu {
    display: none;
    position: absolute;
    top: 60px;
    left: 0;
    right: 0;
    background: var(--color-white);
    flex-direction: column;
    border-bottom: 1px solid var(--color-border);
    box-shadow: 0 4px 12px var(--color-shadow);
    z-index: 100;
  }
  .header-right.mobile-open .el-menu { display: flex; }
  .header-right { position: relative; }
}
</style>
