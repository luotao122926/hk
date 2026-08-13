<script lang="ts" setup>
import {computed} from 'vue'
import {RouterLink} from 'vue-router'
import type {RoleRow, TreeNode} from '@hk/core'
import SystemMoreActions from './SystemMoreActions.vue'
import SystemRoleResourceTree from './SystemRoleResourceTree.vue'
import {collectRoleResourceKeys} from '../utils/roleResourceSelection'

const props = defineProps<{
  role: RoleRow | null
  nodes: TreeNode[]
  selectedKeys: string[]
  loading: boolean
  saving: boolean
  errorMessage: string
  statusMessage: string
}>()

const emit = defineEmits<{
  toggle: [node: TreeNode, checked: boolean]
  toggleAll: [checked: boolean]
  reset: []
  save: []
  edit: [roleId: string | number]
  dataScope: [roleId: string | number]
  tenantScope: [roleId: string | number]
}>()

const selectableKeys = computed(() => collectRoleResourceKeys(props.nodes))
const selectedKeySet = computed(() => new Set(props.selectedKeys))
const allSelected = computed(() => (
    selectableKeys.value.length > 0
    && selectableKeys.value.every((key) => selectedKeySet.value.has(key))
))

function segmentCount(segment: string) {
  return new Set(props.selectedKeys.flatMap((key) => {
    const match = key.match(new RegExp(`(?:^|/)${segment}:(\\d+)(?:/|$)`))
    return match ? [match[1]] : []
  })).size
}

const permissionSummary = computed(() => ({
  systems: segmentCount('system'),
  menus: segmentCount('menu'),
  pages: segmentCount('page'),
  buttons: segmentCount('btn'),
  columns: segmentCount('column')
}))
</script>

<template>
  <section class="hk-panel role-permission-panel">
    <header class="role-permission-header">
      <div>
        <h2>系统菜单权限</h2>
        <p>当前角色：<strong>{{ role?.roleName || '请选择角色' }}</strong></p>
      </div>
      <SystemMoreActions v-if="role?.roleId">
        <button data-button-name="编辑角色" type="button" @click="emit('edit', role.roleId)">编辑角色</button>
        <button data-button-name="数据权限" type="button" @click="emit('dataScope', role.roleId)">数据权限</button>
        <button data-button-name="租户权限" type="button" @click="emit('tenantScope', role.roleId)">租户权限</button>
        <RouterLink :to="`/roles/${role.roleId}/users`" data-button-name="分配用户">分配用户</RouterLink>
      </SystemMoreActions>
    </header>

    <div v-if="role" class="role-permission-summary">
      <div>
        <strong>已选择 {{ selectedKeys.length }} 项权限</strong>
        <p>
          {{ permissionSummary.systems }} 个系统 · {{ permissionSummary.menus }} 个菜单 ·
          {{ permissionSummary.pages }} 个页面 · {{ permissionSummary.buttons }} 项按钮权限 ·
          {{ permissionSummary.columns }} 项列展示权限
        </p>
      </div>
      <label class="role-permission-all">
        <input
            :checked="allSelected"
            :disabled="loading || !selectableKeys.length"
            type="checkbox"
            @change="emit('toggleAll', ($event.target as HTMLInputElement).checked)"
        />
        <span>全选</span>
      </label>
    </div>

    <p v-if="errorMessage" class="role-permission-message is-error">{{ errorMessage }}</p>
    <p v-else-if="statusMessage" class="role-permission-message is-success">{{ statusMessage }}</p>

    <div v-if="loading" class="role-permission-empty">权限数据加载中...</div>
    <div v-else-if="!role" class="role-permission-empty">请先选择一个角色</div>
    <div v-else-if="nodes.length" class="role-permission-tree">
      <SystemRoleResourceTree
          :nodes="nodes"
          :selected-keys="selectedKeys"
          @toggle="(node, checked) => emit('toggle', node, checked)"
      />
    </div>
    <div v-else class="role-permission-empty">暂无可配置的系统菜单权限</div>

    <footer class="role-permission-footer">
      <span>权限修改仅对当前选中角色生效</span>
      <div class="role-permission-actions">
        <button :disabled="loading || saving || !role" data-button-name="重置" type="button" @click="emit('reset')">重置</button>
        <button
            :disabled="loading || saving || !role"
            class="role-permission-save"
            data-button-name="保存权限"
            type="button"
            @click="emit('save')"
        >
          {{ saving ? '保存中...' : '保存权限' }}
        </button>
      </div>
    </footer>
  </section>
</template>

<style scoped>
.role-permission-panel {
  height: 100%;
  min-width: 0;
  min-height: 0;
  padding: 0 !important;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  border: 1px solid rgba(148, 163, 184, 0.28);
  border-radius: 8px !important;
  box-shadow: none !important;
}

.role-permission-header,
.role-permission-summary,
.role-permission-footer,
.role-permission-actions,
.role-permission-all {
  display: flex;
  align-items: center;
}

.role-permission-header {
  min-height: 82px;
  padding: 16px 18px;
  justify-content: space-between;
  gap: 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.22);
}

.role-permission-header h2,
.role-permission-header p,
.role-permission-summary p {
  margin: 0;
}

.role-permission-header h2 {
  color: #0f172a;
  font-size: 18px;
}

.role-permission-header p {
  margin-top: 5px;
  color: #64748b;
  font-size: 12px;
}

.role-permission-header p strong {
  color: #0f172a;
}

.role-permission-summary {
  min-height: 72px;
  padding: 12px 18px;
  justify-content: space-between;
  gap: 12px;
  background: #f8fafc;
  border-bottom: 1px solid rgba(148, 163, 184, 0.18);
}

.role-permission-summary strong {
  color: #1e293b;
  font-size: 13px;
}

.role-permission-summary p {
  margin-top: 5px;
  color: #64748b;
  font-size: 12px;
  line-height: 1.5;
}

.role-permission-all {
  flex: 0 0 auto;
  gap: 7px;
  color: #334155;
  font-size: 13px;
  cursor: pointer;
}

.role-permission-all input {
  width: 16px;
  height: 16px;
  accent-color: #2563eb;
}

.role-permission-message {
  margin: 12px 18px 0;
  padding: 9px 11px;
  border-radius: 6px;
  font-size: 12px;
}

.role-permission-message.is-error {
  background: #fef2f2;
  color: #b91c1c;
}

.role-permission-message.is-success {
  background: #f0fdf4;
  color: #166534;
}

.role-permission-tree {
  flex: 1;
  min-height: 0;
  padding: 14px 18px 18px;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  scrollbar-width: thin;
}

.role-permission-empty {
  flex: 1;
  min-height: 0;
  display: grid;
  place-items: center;
  color: #64748b;
  font-size: 13px;
}

.role-permission-footer {
  min-height: 62px;
  margin-top: auto;
  padding: 12px 18px;
  justify-content: space-between;
  gap: 12px;
  border-top: 1px solid rgba(148, 163, 184, 0.22);
  background: #fff;
  color: #64748b;
  font-size: 12px;
}

.role-permission-actions {
  gap: 8px;
}

.role-permission-actions button {
  border: 1px solid rgba(148, 163, 184, 0.4);
  background: #fff;
  color: #334155;
  cursor: pointer;
}

.role-permission-actions button.role-permission-save {
  border-color: #2563eb;
  background: #2563eb;
  color: #fff;
}

.role-permission-actions button:disabled {
  opacity: 0.58;
  cursor: not-allowed;
}

@media (max-width: 760px) {
  .role-permission-header,
  .role-permission-summary,
  .role-permission-footer {
    align-items: flex-start;
    flex-direction: column;
  }

  .role-permission-actions {
    width: 100%;
    justify-content: flex-end;
  }
}
</style>
