<script setup lang="ts">
import { computed, reactive, watch } from 'vue'
import type { RoleRow, TreeNode } from '@hk/core'

const props = defineProps<{
  open: boolean
  loading: boolean
  modelValue: RoleRow
  deptOptions: TreeNode[]
}>()

const emit = defineEmits<{
  close: []
  submit: [payload: RoleRow]
}>()

const form = reactive<RoleRow>({
  roleId: undefined,
  roleName: '',
  roleKey: '',
  dataScope: '1',
  deptIds: []
})

watch(
  () => props.modelValue,
  value => {
    form.roleId = value.roleId
    form.roleName = value.roleName || ''
    form.roleKey = value.roleKey || ''
    form.dataScope = value.dataScope || '1'
    form.deptIds = Array.isArray(value.deptIds) ? [...value.deptIds] : []
  },
  { immediate: true, deep: true }
)

const flattenedDeptOptions = computed(() => {
  const items: Array<{ id: string | number; label: string }> = []
  function walk(nodes: TreeNode[], prefix = '') {
    nodes.forEach(node => {
      const label = prefix ? `${prefix} / ${node.label}` : node.label
      items.push({ id: node.id, label })
      if (node.children?.length) {
        walk(node.children, label)
      }
    })
  }
  walk(props.deptOptions)
  return items
})

function handleSubmit() {
  emit('submit', {
    ...form,
    deptIds: Array.isArray(form.deptIds) ? [...form.deptIds] : []
  })
}
</script>

<template>
  <div v-if="open" class="dialog-mask" @click.self="emit('close')">
    <section class="dialog-panel dialog-panel--compact">
      <div class="dialog-header">
        <div>
          <p class="dialog-eyebrow">System Role</p>
          <h2 class="dialog-title">数据权限</h2>
        </div>
        <button class="dialog-close" @click="emit('close')">关闭</button>
      </div>

      <div class="dialog-grid dialog-grid--single">
        <label class="dialog-field">
          <span>角色名称</span>
          <input :value="form.roleName" type="text" disabled />
        </label>

        <label class="dialog-field">
          <span>权限字符</span>
          <input :value="form.roleKey" type="text" disabled />
        </label>

        <label class="dialog-field">
          <span>权限范围</span>
          <select v-model="form.dataScope">
            <option value="1">全部数据权限</option>
            <option value="2">自定数据权限</option>
            <option value="3">本部门数据权限</option>
            <option value="4">本部门及以下数据权限</option>
            <option value="5">仅本人数据权限</option>
          </select>
        </label>

        <label v-if="form.dataScope === '2'" class="dialog-field">
          <span>部门权限</span>
          <select v-model="form.deptIds" multiple size="10">
            <option v-for="dept in flattenedDeptOptions" :key="dept.id" :value="dept.id">
              {{ dept.label }}
            </option>
          </select>
        </label>
      </div>

      <div class="dialog-actions">
        <button class="dialog-submit" :disabled="loading" @click="handleSubmit">
          {{ loading ? '提交中...' : '保存数据权限' }}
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

.dialog-panel--compact {
  width: min(100%, 520px);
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

.dialog-grid {
  margin-top: 24px;
  display: grid;
  gap: 16px;
}

.dialog-field {
  display: grid;
  gap: 8px;
}

.dialog-field span {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.dialog-field input,
.dialog-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.dialog-actions {
  margin-top: 24px;
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
</style>
