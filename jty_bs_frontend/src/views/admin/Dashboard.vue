<template>
  <div class="admin-dashboard">
    <h3>数据概览</h3>

    <!-- Stats Cards Row -->
    <div class="stats-row" v-if="!loading">
      <StatsCard :icon="UserFilled" label="注册用户总数" :value="totalUsers" color="var(--color-primary)" />
      <StatsCard :icon="ChatDotRound" label="总对话数" :value="totalChats" color="var(--color-success)" />
      <StatsCard :icon="Document" label="知识库文档" :value="totalDocs" color="var(--color-warning)" />
    </div>
    <!-- Stats skeleton -->
    <div class="stats-row" v-else>
      <el-skeleton v-for="i in 3" :key="i" animated>
        <template #template>
          <el-skeleton-item variant="rect" style="height:96px;border-radius:8px;" />
        </template>
      </el-skeleton>
    </div>

    <!-- Charts -->
    <div v-if="!loading">
      <ChartsPanel :user-data="userStats" :chat-data="chatStats" />
    </div>
    <div v-else class="charts-skeleton">
      <el-skeleton animated>
        <template #template>
          <el-skeleton-item variant="rect" style="height:300px;border-radius:8px;width:100%;" />
        </template>
      </el-skeleton>
      <el-skeleton animated>
        <template #template>
          <el-skeleton-item variant="rect" style="height:300px;border-radius:8px;width:100%;" />
        </template>
      </el-skeleton>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { UserFilled, ChatDotRound, Document } from '@element-plus/icons-vue'
import { getUserStats, getChatStats, getAdminUsers, getAdminChatRecords, getAdminKnowledgeDocs } from '@/api/admin'
import StatsCard from '@/components/admin/StatsCard.vue'
import ChartsPanel from '@/components/admin/ChartsPanel.vue'

const totalUsers = ref(0)
const totalChats = ref(0)
const totalDocs = ref(0)
const userStats = ref([])
const chatStats = ref([])
const loading = ref(true)

onMounted(async () => {
  try {
    const [users, chats, docs, uStats, cStats] = await Promise.all([
      getAdminUsers({ page: 1, size: 1 }),
      getAdminChatRecords({ page: 1, size: 1 }),
      getAdminKnowledgeDocs({ page: 1, size: 1 }),
      getUserStats(30),
      getChatStats(30)
    ])
    totalUsers.value = users.total || 0
    totalChats.value = chats.total || 0
    totalDocs.value = docs.total || 0
    userStats.value = uStats || []
    chatStats.value = cStats || []
  } catch { /* error handled by interceptor */ }
  finally { loading.value = false }
})
</script>

<style scoped>
.admin-dashboard h3 { margin: 0 0 16px 0; }
.stats-row { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-bottom: 0; }
.charts-skeleton { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; margin-top: 20px; }
@media (max-width: 900px) { .stats-row { grid-template-columns: 1fr; } .charts-skeleton { grid-template-columns: 1fr; } }
</style>
