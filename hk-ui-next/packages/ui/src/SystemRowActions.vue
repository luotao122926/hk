<script lang="ts" setup>
/**
 * 标准列表行操作容器。
 *
 * 操作按钮本身由调用方按权限渲染，容器只负责统一排列、间距和溢出行为。
 */
</script>

<template>
  <div class="system-row-actions">
    <slot/>
  </div>
</template>

<style scoped>
.system-row-actions {
  display: inline-flex;
  align-items: center;
  justify-content: flex-start;
  gap: 10px;
  min-width: 0;
  max-width: 100%;
  flex-wrap: nowrap;
  white-space: nowrap;
}

.system-row-actions :deep(.system-btn) {
  flex: 0 0 auto;
}

@media (max-width: 760px) {
  .system-row-actions {
    gap: 8px;
  }
}
</style>
