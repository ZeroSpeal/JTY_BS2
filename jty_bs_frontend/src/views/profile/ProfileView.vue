<template>
  <div class="profile-view">
    <div class="page-header">
      <h2>👤 个人信息</h2>
    </div>

    <!-- Loading skeleton -->
    <el-row v-if="pageLoading" :gutter="20">
      <el-col :xs="24" :sm="24" :md="14">
        <el-card>
          <template #header><el-skeleton :rows="1" animated /></template>
          <el-skeleton :rows="6" animated />
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="24" :md="10">
        <el-card>
          <template #header><el-skeleton :rows="1" animated /></template>
          <el-skeleton :rows="3" animated />
        </el-card>
      </el-col>
    </el-row>

    <el-row v-else :gutter="20">
      <!-- Profile Edit -->
      <el-col :xs="24" :sm="24" :md="14">
        <el-card>
          <template #header><span>基本信息</span></template>
          <el-form :model="profileForm" label-width="80px" :rules="rules" ref="formRef">
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag :type="profileForm.role === 'ADMIN' ? 'danger' : 'info'">{{ profileForm.role }}</el-tag>
            </el-form-item>
            <el-form-item label="注册时间">
              <span>{{ profileForm.createTime }}</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- Password Change -->
      <el-col :xs="24" :sm="24" :md="10">
        <el-card>
          <template #header><span>修改密码</span></template>
          <el-form :model="passwordForm" label-width="100px" ref="pwdFormRef">
            <el-form-item label="原密码" prop="oldPassword"
              :rules="[{ required: true, message: '请输入原密码' }]">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword"
              :rules="[{ required: true, min: 6, message: '新密码至少6位' }]">
              <el-input v-model="passwordForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPwd"
              :rules="[{ required: true, validator: validateConfirm }]">
              <el-input v-model="passwordForm.confirmPwd" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" :loading="changing" @click="handleChangePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProfile, updateProfile, changePassword } from '@/api/user'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref(null)
const pwdFormRef = ref(null)
const saving = ref(false)
const changing = ref(false)
const pageLoading = ref(true)

const profileForm = reactive({
  username: '', nickname: '', email: '', phone: '', role: '', createTime: ''
})

const passwordForm = reactive({
  oldPassword: '', newPassword: '', confirmPwd: ''
})

const rules = {
  nickname: [{ max: 100, message: '昵称不能超过100个字符', trigger: 'blur' }],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

function validateConfirm(rule, value, callback) {
  if (value !== passwordForm.newPassword) callback(new Error('两次输入的密码不一致'))
  else callback()
}

onMounted(async () => {
  try {
    const profile = await getProfile()
    Object.assign(profileForm, profile)
  } catch { /* handled by interceptor */ }
  finally { pageLoading.value = false }
})

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  saving.value = true
  try {
    const updated = await updateProfile({
      nickname: profileForm.nickname,
      email: profileForm.email,
      phone: profileForm.phone
    })
    userStore.updateLocalUser({ nickname: updated.nickname })
    ElMessage.success('个人信息已更新')
  } finally {
    saving.value = false
  }
}

async function handleChangePassword() {
  const valid = await pwdFormRef.value.validate().catch(() => false)
  if (!valid) return
  changing.value = true
  try {
    await changePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    userStore.logout()
    setTimeout(() => router.push('/login'), 1500)
  } finally {
    changing.value = false
  }
}
</script>

<style scoped>
.profile-view { padding: var(--spacing-lg); max-width: 1000px; }
</style>
