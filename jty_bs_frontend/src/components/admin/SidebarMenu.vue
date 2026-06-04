<template>
  <el-menu
    :default-active="activeMenu"
    :collapse="collapsed"
    background-color="var(--color-sidebar)"
    text-color="var(--color-sidebar-text)"
    active-text-color="var(--color-primary)"
    router
  >
    <el-menu-item index="/admin/dashboard">
      <el-icon><DataAnalysis /></el-icon>
      <template #title>数据看板</template>
    </el-menu-item>
    <el-menu-item index="/admin/users">
      <el-icon><User /></el-icon>
      <template #title>用户管理</template>
    </el-menu-item>
    <el-menu-item index="/admin/chat-records">
      <el-icon><ChatDotRound /></el-icon>
      <template #title>聊天记录</template>
    </el-menu-item>
    <el-menu-item index="/admin/knowledge-docs">
      <el-icon><Document /></el-icon>
      <template #title>知识库文档</template>
    </el-menu-item>
  </el-menu>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

defineProps({
  collapsed: { type: Boolean, default: false }
})

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>
