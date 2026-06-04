<template>
  <el-card shadow="hover" class="stats-card">
    <div class="stats-body">
      <div class="stats-icon" :style="{ background: color }">
        <el-icon :size="28" color="#fff"><component :is="icon" /></el-icon>
      </div>
      <div class="stats-info">
        <div class="stats-label">{{ label }}</div>
        <div class="stats-value">{{ value }}</div>
      </div>
    </div>
  </el-card>
</template>

<script setup>
defineProps({
  icon: { type: Object, required: true },
  label: { type: String, required: true },
  value: { type: [Number, String], default: 0 },
  color: { type: String, default: 'var(--color-primary)' }
})
</script>

<style scoped>
.stats-card { margin-bottom: 0; transition: transform var(--transition-fast), box-shadow var(--transition-fast); }
.stats-card:hover { transform: translateY(-3px); box-shadow: 0 6px 20px var(--color-shadow); }
.stats-body { display: flex; align-items: center; gap: 16px; }
.stats-icon {
  width: 56px; height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
.stats-label { font-size: 13px; color: var(--color-text-secondary); margin-bottom: 4px; }
.stats-value { font-size: 28px; font-weight: 600; color: var(--color-text); }
</style>
