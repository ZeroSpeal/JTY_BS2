<template>
  <div class="collect-view">
    <div class="page-header">
      <h2>⭐ 我的收藏</h2>
      <p>已收藏的AI回复列表</p>
    </div>

    <div class="table-responsive">
    <el-table :data="collects" stripe v-loading="loading" style="width:100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="问题" min-width="200" show-overflow-tooltip>
        <template #default="{ row }">{{ row.question }}</template>
      </el-table-column>
      <el-table-column label="回答" min-width="300" show-overflow-tooltip>
        <template #default="{ row }">{{ row.answer }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="收藏时间" width="170" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-popconfirm title="确定取消收藏？" @confirm="handleRemove(row.id)">
            <template #reference>
              <el-button link type="danger" size="small">取消收藏</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <el-empty v-if="!loading && collects.length === 0" description="暂无收藏" />

    <el-pagination
      v-if="total > 0"
      class="pagination-bar"
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getCollectList, removeCollect } from '@/api/collect'

const collects = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const result = await getCollectList(currentPage.value, pageSize.value)
    collects.value = result.records || []
    total.value = result.total || 0
  } finally {
    loading.value = false
  }
}

async function handleRemove(id) {
  try {
    await removeCollect(id)
    ElMessage.success('已取消收藏')
    await fetchList()
  } catch { /* error handled by interceptor */ }
}
</script>

<style scoped>
.collect-view { padding: var(--spacing-lg); height: 100%; overflow-y: auto; }
</style>
