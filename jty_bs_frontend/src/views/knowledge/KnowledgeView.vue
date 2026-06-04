<template>
  <div class="knowledge-view">
    <div class="page-header">
      <h2>📚 知识库管理</h2>
      <p>上传PDF、Word、TXT文档，AI将基于文档内容回答问题</p>
    </div>

    <!-- Toolbar -->
    <div class="toolbar">
      <el-upload
        :before-upload="beforeUpload"
        :http-request="handleUpload"
        :show-file-list="false"
        accept=".pdf,.txt,.doc,.docx"
      >
        <el-button type="primary" :icon="Upload" :loading="uploading">上传文档</el-button>
      </el-upload>
      <span class="hint">支持 PDF / TXT / DOC / DOCX 格式，最大20MB</span>
    </div>

    <!-- Document Table -->
    <div class="table-responsive">
    <el-table :data="docs" stripe v-loading="loading" style="width:100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="fileName" label="文件名" min-width="200" show-overflow-tooltip />
      <el-table-column prop="fileType" label="类型" width="80">
        <template #default="{ row }">
          <el-tag size="small">{{ row.fileType?.toUpperCase() }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="大小" width="110">
        <template #default="{ row }">{{ formatFileSize(row.fileSize) }}</template>
      </el-table-column>
      <el-table-column prop="createTime" label="上传时间" width="170" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
          <el-popconfirm title="确定删除此文档？" @confirm="handleDelete(row.id)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <!-- Empty state -->
    <el-empty v-if="!loading && docs.length === 0" description="暂无上传文档" />

    <!-- Pagination -->
    <el-pagination
      v-if="total > 0"
      class="pagination-bar"
      v-model:current-page="currentPage"
      :page-size="pageSize"
      :total="total"
      layout="total, prev, pager, next"
      @current-change="fetchList"
    />

    <!-- Detail Dialog -->
    <el-dialog v-model="dialogVisible" :title="detailDoc?.fileName" width="700px" top="5vh">
      <div class="doc-content" v-text="detailDoc?.content"></div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDocList, uploadDoc, deleteDoc, getDocDetail } from '@/api/knowledge'
import { formatFileSize } from '@/utils/format'

const docs = ref([])
const loading = ref(false)
const uploading = ref(false)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const dialogVisible = ref(false)
const detailDoc = ref(null)

onMounted(() => fetchList())

async function fetchList() {
  loading.value = true
  try {
    const result = await getDocList(currentPage.value, pageSize.value)
    docs.value = result.records || []
    total.value = result.total || 0
  } finally {
    loading.value = false
  }
}

function beforeUpload(file) {
  const allowed = ['pdf', 'txt', 'doc', 'docx']
  const ext = file.name.split('.').pop()?.toLowerCase()
  if (!allowed.includes(ext)) {
    ElMessage.error('不支持的文件格式，仅支持 PDF/TXT/DOC/DOCX')
    return false
  }
  if (file.size > 20 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过20MB')
    return false
  }
  return true
}

async function handleUpload({ file }) {
  uploading.value = true
  try {
    await uploadDoc(file)
    ElMessage.success('上传成功')
    currentPage.value = 1
    await fetchList()
  } finally {
    uploading.value = false
  }
}

async function handleView(row) {
  try {
    detailDoc.value = await getDocDetail(row.id)
    dialogVisible.value = true
  } catch { /* error handled by interceptor */ }
}

async function handleDelete(id) {
  try {
    await deleteDoc(id)
    ElMessage.success('删除成功')
    await fetchList()
  } catch { /* error handled by interceptor */ }
}
</script>

<style scoped>
.knowledge-view { padding: var(--spacing-lg); height: 100%; overflow-y: auto; }
.toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: var(--spacing-md); }
.toolbar .hint { font-size: 12px; color: var(--color-text-secondary); }
.doc-content { white-space: pre-wrap; font-size: 14px; line-height: 1.8; max-height: 60vh; overflow-y: auto; }
</style>
