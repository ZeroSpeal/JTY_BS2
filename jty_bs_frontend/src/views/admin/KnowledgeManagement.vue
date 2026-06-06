<template>
  <div class="knowledge-admin page-card">
    <div class="page-header">
      <h2>📚 知识库文档管理</h2>
      <p>管理用户上传的知识库文档，支持批量删除</p>
    </div>
    <div class="page-toolbar">
      <h3>文档列表</h3>
      <div style="display:flex;gap:12px;">
        <el-input v-model="keyword" placeholder="搜索文档标题" style="width:200px" clearable @clear="fetchList" @keyup.enter="fetchList">
          <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
        <el-button @click="fetchList">查询</el-button>
      </div>
    </div>

    <div class="table-responsive">
      <el-table :data="docs" stripe v-loading="loading" @selection-change="(rows) => selected = rows.map(r => r.id)">
      <el-table-column type="selection" width="50" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="userId" label="上传者ID" width="90" />
      <el-table-column prop="title" label="文档标题" min-width="180" show-overflow-tooltip />
      <el-table-column prop="fileType" label="类型" width="80" />
      <el-table-column label="大小" width="100">
        <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="上传时间" width="170" />
    </el-table>
    </div>

    <div class="batch-actions" v-if="selected.length > 0">
      <el-button type="danger" @click="handleBatchDelete">批量删除 ({{ selected.length }})</el-button>
    </div>

    <el-empty v-if="!loading && docs.length === 0" description="暂无知识库文档" />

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
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminKnowledgeDocs, batchDelete } from '@/api/admin'
import { formatFileSize } from '@/utils/format'

const docs = ref([])
const loading = ref(false)
const page = ref(1)
const size = ref(20)
const total = ref(0)
const keyword = ref('')
const selected = ref([])

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const result = await getAdminKnowledgeDocs({ page: page.value, size: size.value, keyword: keyword.value })
    docs.value = result.records || []
    total.value = result.total || 0
  } finally {
    loading.value = false
  }
}

async function handleBatchDelete() {
  try {
    await ElMessageBox.confirm(`确定删除选中的 ${selected.value.length} 个文档？`, '确认批量删除', { type: 'warning' })
    await batchDelete({ type: 'docs', ids: selected.value })
    ElMessage.success('批量删除成功')
    selected.value = []
    await fetchList()
  } catch { /* cancelled or error */ }
}
</script>

<style scoped>
.knowledge-admin { }
</style>
