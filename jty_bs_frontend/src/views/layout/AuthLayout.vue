<template>
  <div class="auth-layout">
    <div class="auth-card">
      <div class="auth-header">
        <h1>智能知识库问答系统</h1>
        <p>基于DeepSeek大模型的智能问答平台</p>
      </div>
      <router-view />
    </div>
  </div>
</template>

<script setup>
// Simple auth layout — centered card for login/register forms
</script>

<style scoped>
.auth-layout {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-auth-gradient-start) 0%, var(--color-auth-gradient-end) 100%);
}
.auth-card {
  width: 440px;
  max-width: calc(100vw - 32px);
  background: var(--color-white);
  border-radius: var(--radius-lg);
  padding: 40px;
  box-shadow: 0 20px 60px var(--color-shadow);
}
@media (max-width: 480px) {
  .auth-card { padding: 24px; }
}
.auth-header {
  text-align: center;
  margin-bottom: 30px;
}
.auth-header h1 {
  font-size: 22px;
  color: var(--color-text);
  margin: 0 0 8px 0;
}
.auth-header p {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin: 0;
}
</style>
