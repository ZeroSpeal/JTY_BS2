<template>
  <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
    <el-form-item label="用户名" prop="username">
      <el-input v-model="form.username" placeholder="请输入用户名" prefix-icon="User" size="large" aria-label="用户名" />
    </el-form-item>
    <el-form-item label="密码" prop="password">
      <el-input v-model="form.password" type="password" placeholder="请输入密码" prefix-icon="Lock" size="large" show-password aria-label="密码" @keyup.enter="handleLogin" />
    </el-form-item>
    <el-form-item>
      <el-button type="primary" size="large" class="w-full" :loading="loading" @click="handleLogin">
        登 录
      </el-button>
    </el-form-item>
    <div class="form-footer">
      还没有账号？<router-link to="/register">立即注册</router-link>
    </div>
  </el-form>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    await userStore.login(form)
    ElMessage.success('登录成功')
    // Redirect to intended page or default
    const redirect = route.query.redirect || '/chat'
    router.push(redirect)
  } catch {
    // Error already shown by Axios interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* Uses global .form-footer */
</style>
