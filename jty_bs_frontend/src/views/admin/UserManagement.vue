<template>
  <div class="user-management page-card">
    <div class="page-header">
      <h2>👥 用户管理</h2>
      <p>管理平台注册用户，包括状态启用/禁用</p>
    </div>
    <div class="page-toolbar">
      <h3>用户列表</h3>
      <el-input v-model="keyword" placeholder="搜索用户名/昵称" style="width:240px" clearable @clear="fetchList" @keyup.enter="fetchList">
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
    </div>

    <div class="table-responsive">
      <el-table :data="users" stripe v-loading="loading">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="nickname" label="昵称" width="130" />
      <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
      <el-table-column prop="role" label="角色" width="90">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">{{ row.role }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-switch
            :model-value="row.status === 1"
            active-text="启用"
            inactive-text="禁用"
            @change="(val) => handleToggle(row.id, val)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间" width="170" />
    </el-table>
    </div>

    <el-empty v-if="!loading && users.length === 0" description="暂无用户数据" />

    <el-pagination
      v-if="total > 0"
      class="pagination-bar"
      v-model:current-page="page"
      :page-size="size"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getAdminUsers, updateUserStatus } from '@/api/admin'

const users = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const result = await getAdminUsers({ page: page.value, size: size.value, keyword: keyword.value })
    users.value = result.records || []
    total.value = result.total || 0
  } finally {
    loading.value = false
  }
}

async function handleToggle(id, val) {
  try {
    await updateUserStatus(id, val ? 1 : 0)
    ElMessage.success('状态已更新')
    await fetchList()
  } catch { /* error handled by interceptor */ }
}
</script>

<style scoped>
.user-management { }
</style>
