<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { RoleOption, UserFormPayload } from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  user: UserFormPayload | null
  roles: RoleOption[]
}>()

const emit = defineEmits<{
  close: []
  submit: [roleIds: Array<string | number>]
}>()

const selectedRoleIds = ref<Array<string | number>>([])

watch(
  () => props.open,
  open => {
    if (open) {
      selectedRoleIds.value = props.roles.filter(item => item.flag).map(item => item.roleId)
    }
  },
  { immediate: true }
)

const availableRoles = computed(() => props.roles.filter(role => String(role.status ?? '0') === '0'))

function handleToggle(roleId: string | number) {
  if (selectedRoleIds.value.includes(roleId)) {
    selectedRoleIds.value = selectedRoleIds.value.filter(item => item !== roleId)
  } else {
    selectedRoleIds.value = [...selectedRoleIds.value, roleId]
  }
}

function handleSubmit() {
  emit('submit', selectedRoleIds.value)
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-panel">
      <div class="dialog-header">
        <div>
          <p class="dialog-eyebrow">System User</p>
          <h2 class="dialog-title">分配角色</h2>
        </div>
        <button class="dialog-close" @click="emit('close')">关闭</button>
      </div>

      <p class="dialog-desc">
        当前用户：
        <strong>{{ user?.nickName || user?.userName || '-' }}</strong>
      </p>

      <div class="role-list">
        <label
          v-for="role in availableRoles"
          :key="role.roleId"
          class="role-card"
          :class="{ 'is-selected': selectedRoleIds.includes(role.roleId) }"
        >
          <input
            :checked="selectedRoleIds.includes(role.roleId)"
            type="checkbox"
            @change="handleToggle(role.roleId)"
          />
          <div>
            <strong>{{ role.roleName }}</strong>
            <p>{{ role.roleKey || '无权限标识' }}</p>
          </div>
        </label>
      </div>

      <div class="dialog-actions">
        <button class="dialog-submit" :disabled="loading" @click="handleSubmit">
          {{ loading ? '提交中...' : '保存角色分配' }}
        </button>
        <button class="dialog-cancel" @click="emit('close')">取消</button>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dialog-mask {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.42);
  display: grid;
  place-items: center;
  z-index: 56;
  padding: 24px;
}

.dialog-panel {
  width: min(100%, 860px);
  max-height: calc(100vh - 48px);
  overflow-y: auto;
  background: white;
  border-radius: 28px;
  padding: 28px;
  box-shadow: 0 30px 80px rgba(15, 23, 42, 0.14);
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
}

.dialog-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: #64748b;
}

.dialog-title {
  margin: 0;
  font-size: 28px;
}

.dialog-desc {
  margin: 18px 0 0;
  color: #475569;
  line-height: 1.7;
}

.dialog-close,
.dialog-submit,
.dialog-cancel {
  border: none;
  border-radius: 14px;
  padding: 12px 16px;
  cursor: pointer;
}

.dialog-close,
.dialog-cancel {
  background: #e2e8f0;
  color: #0f172a;
}

.dialog-submit {
  background: #2563eb;
  color: white;
  font-weight: 700;
}

.role-list {
  margin-top: 24px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}

.role-card {
  display: flex;
  gap: 12px;
  align-items: flex-start;
  padding: 16px;
  border-radius: 18px;
  border: 1px solid rgba(148, 163, 184, 0.22);
  background: #f8fafc;
  cursor: pointer;
}

.role-card.is-selected {
  border-color: rgba(37, 99, 235, 0.35);
  background: rgba(37, 99, 235, 0.08);
}

.role-card strong {
  color: #0f172a;
}

.role-card p {
  margin: 6px 0 0;
  color: #64748b;
  font-size: 13px;
}

.dialog-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
