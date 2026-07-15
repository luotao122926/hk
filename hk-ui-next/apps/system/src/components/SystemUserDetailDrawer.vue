<script setup lang="ts">
import type { UserFormPayload } from '@hk/core'

defineProps<{
  open: boolean
  user: UserFormPayload | null
}>()

const emit = defineEmits<{
  close: []
}>()
</script>

<template>
  <div v-if="open" class="drawer-mask" @click.self="emit('close')">
    <aside class="drawer-panel">
      <div class="drawer-header">
        <div>
          <p class="drawer-eyebrow">System User</p>
          <h2 class="drawer-title">用户详情</h2>
        </div>
        <button class="drawer-close" @click="emit('close')">关闭</button>
      </div>

      <div v-if="user" class="drawer-grid">
        <div class="drawer-item">
          <span>用户编号</span>
          <strong>{{ user.userId || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>用户名</span>
          <strong>{{ user.userName || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>昵称</span>
          <strong>{{ user.nickName || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>手机号</span>
          <strong>{{ user.phonenumber || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>邮箱</span>
          <strong>{{ user.email || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>状态</span>
          <strong>{{ user.status === '0' ? '启用' : '停用' }}</strong>
        </div>
        <div class="drawer-item">
          <span>角色</span>
          <strong>{{ user.roleIds?.join('、') || '-' }}</strong>
        </div>
        <div class="drawer-item">
          <span>岗位</span>
          <strong>{{ user.postIds?.join('、') || '-' }}</strong>
        </div>
        <div class="drawer-item drawer-item--full">
          <span>备注</span>
          <strong>{{ user.remark || '-' }}</strong>
        </div>
      </div>
    </aside>
  </div>
</template>

<style scoped>
.drawer-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: flex;
  justify-content: flex-end;
  z-index: 50;
}

.drawer-panel {
  width: min(100%, 460px);
  height: 100%;
  background: white;
  padding: 28px;
  box-shadow: -16px 0 40px rgba(15, 23, 42, 0.12);
  overflow-y: auto;
}

.drawer-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.drawer-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #64748b;
}

.drawer-title {
  margin: 0;
  font-size: 28px;
}

.drawer-close {
  border: none;
  border-radius: 12px;
  padding: 10px 14px;
  background: #e2e8f0;
  cursor: pointer;
}

.drawer-grid {
  margin-top: 28px;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 16px;
}

.drawer-item {
  display: grid;
  gap: 8px;
  padding: 14px;
  border-radius: 16px;
  background: #f8fafc;
}

.drawer-item span {
  font-size: 12px;
  color: #64748b;
  text-transform: uppercase;
  letter-spacing: 0.08em;
}

.drawer-item strong {
  font-size: 15px;
  color: #0f172a;
  word-break: break-word;
}

.drawer-item--full {
  grid-column: 1 / -1;
}
</style>
