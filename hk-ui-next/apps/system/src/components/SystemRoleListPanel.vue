<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {RouterLink} from 'vue-router'
import type {RoleRow} from '@hk/core'
import SystemIcon from './SystemIcon.vue'
import SystemMoreActions from './SystemMoreActions.vue'
import SystemPagination from './SystemPagination.vue'
import type {RoleMemberSummary} from '../composables/useSystemRoles'

const roleName = defineModel<string>('roleName', {required: true})
const roleKey = defineModel<string>('roleKey', {required: true})
const status = defineModel<string>('status', {required: true})
const pageNum = defineModel<number>('pageNum', {required: true})
const pageSize = defineModel<number>('pageSize', {required: true})

const props = defineProps<{
  loading: boolean
  rows: RoleRow[]
  total: number
  selectedRoleId?: string | number
  members: Record<string, RoleMemberSummary>
  errorMessage: string
}>()

const emit = defineEmits<{
  search: []
  reset: []
  create: []
  select: [roleId: string | number]
  toggleStatus: [row: RoleRow]
  edit: [roleId: string | number]
  remove: [row: RoleRow]
  dataScope: [roleId: string | number]
  tenantScope: [roleId: string | number]
  pageChange: []
}>()

function memberSummary(roleId?: string | number) {
  return roleId === undefined ? undefined : props.members[String(roleId)]
}

function isSelected(roleId?: string | number) {
  return roleId !== undefined && String(roleId) === String(props.selectedRoleId)
}

function userInitial(name?: string) {
  const value = name?.trim() || '?'
  return Array.from(value)[0]
}
</script>

<template>
  <section class="hk-panel role-list-panel">
    <header class="role-list-heading">
      <div>
        <h2>角色列表</h2>
        <p>共 {{ total }} 个角色</p>
      </div>
    </header>

    <div class="role-list-toolbar">
      <label class="role-list-field">
        <span>角色名称</span>
        <input v-model="roleName" placeholder="请输入角色名称" type="text" @keyup.enter="emit('search')" />
      </label>
      <label class="role-list-field">
        <span>权限字符</span>
        <input v-model="roleKey" placeholder="请输入权限字符" type="text" @keyup.enter="emit('search')" />
      </label>
      <label class="role-list-field">
        <span>状态</span>
        <SystemSelectField v-model="status" :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]" placeholder="请选择" />
      </label>
      <div class="role-list-actions">
        <button :disabled="loading" class="role-command role-command--primary" data-button-name="查询" type="button" @click="emit('search')">
          {{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="role-command role-command--create" data-button-name="新增角色" type="button" @click="emit('create')">新增角色</button>
        <SystemMoreActions>
          <button class="role-command" data-button-name="重置" type="button" @click="emit('reset')">重置</button>
        </SystemMoreActions>
      </div>
    </div>

    <p v-if="errorMessage" class="role-list-error">{{ errorMessage }}</p>

    <div v-if="rows.length" class="role-list-results">
      <article
          v-for="row in rows"
          :key="row.roleId"
          :class="{'is-selected': isSelected(row.roleId)}"
          class="role-list-item"
      >
        <div class="role-list-item__top">
          <button
              :aria-pressed="isSelected(row.roleId)"
              class="role-list-item__select"
              data-button-access-ignore="true"
              type="button"
              @click="emit('select', row.roleId || '')"
          >
            <SystemIcon class="role-list-item__icon" value="role" />
            <span class="role-list-item__identity">
              <strong>{{ row.roleName }}</strong>
              <small>{{ row.roleKey }} · 顺序 {{ row.roleSort ?? 0 }}</small>
            </span>
          </button>

          <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="role-list-status">
            {{ row.status === '0' ? '启用' : '停用' }}
          </span>

          <div class="role-list-row-actions">
            <button data-button-name="编辑" type="button" @click="emit('edit', row.roleId || '')">编辑</button>
            <button class="is-danger" data-button-name="删除" type="button" @click="emit('remove', row)">删除</button>
            <SystemMoreActions>
              <button data-button-name="启用|停用" type="button" @click="emit('toggleStatus', row)">
                {{ row.status === '0' ? '停用' : '启用' }}
              </button>
              <button data-button-name="数据权限" type="button" @click="emit('dataScope', row.roleId || '')">数据权限</button>
              <button data-button-name="租户权限" type="button" @click="emit('tenantScope', row.roleId || '')">租户权限</button>
              <RouterLink :to="`/roles/${row.roleId}/users`" data-button-name="分配用户">分配用户</RouterLink>
            </SystemMoreActions>
          </div>
        </div>

        <div class="role-list-members">
          <span class="role-list-members__label">角色用户</span>
          <span v-if="memberSummary(row.roleId)?.loading" class="role-list-members__muted">加载中...</span>
          <span v-else-if="memberSummary(row.roleId)?.error" class="role-list-members__error">
            成员加载失败
          </span>
          <template v-else-if="memberSummary(row.roleId)?.rows.length">
            <span
                v-for="user in memberSummary(row.roleId)?.rows"
                :key="user.userId"
                class="role-member"
            >
              <span class="role-member__avatar">{{ userInitial(user.nickName || user.userName) }}</span>
              <span>{{ user.nickName || user.userName }}</span>
            </span>
            <span
                v-if="(memberSummary(row.roleId)?.total || 0) > (memberSummary(row.roleId)?.rows.length || 0)"
                class="role-list-members__muted"
            >
              +{{ (memberSummary(row.roleId)?.total || 0) - (memberSummary(row.roleId)?.rows.length || 0) }} 人
            </span>
          </template>
          <span v-else class="role-list-members__muted">暂无分配用户</span>
        </div>
      </article>
    </div>

    <div v-else-if="!loading" class="role-list-empty">暂无角色数据</div>
    <div v-else class="role-list-empty">角色数据加载中...</div>

    <SystemPagination
        v-model:page-num="pageNum"
        v-model:page-size="pageSize"
        :total="total"
        @change="emit('pageChange')"
    />
  </section>
</template>

<style scoped>
.role-list-panel {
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

.role-list-heading {
  padding: 18px 20px 10px;
}

.role-list-heading h2,
.role-list-heading p {
  margin: 0;
}

.role-list-heading h2 {
  color: #0f172a;
  font-size: 18px;
}

.role-list-heading p {
  margin-top: 5px;
  color: #64748b;
  font-size: 12px;
}

.role-list-toolbar {
  padding: 0 20px 16px;
  display: flex;
  align-items: flex-end;
  gap: 10px;
  flex-wrap: wrap;
  border-bottom: 1px solid rgba(148, 163, 184, 0.22);
}

.role-list-field {
  min-width: 128px;
  flex: 1 1 142px;
  display: grid;
  gap: 6px;
}

.role-list-field span {
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.role-list-field input,
.role-list-field select {
  width: 100%;
  height: var(--system-control-height);
  padding: 0 10px;
  border: 1px solid rgba(148, 163, 184, 0.4);
  border-radius: var(--system-control-radius);
  background: #fff;
  color: #0f172a;
  font: inherit;
  font-size: 13px;
}

.role-list-actions {
  flex: 1 1 230px;
  margin-left: auto;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.role-command {
  border: 1px solid rgba(148, 163, 184, 0.4);
  background: #fff;
  color: #334155;
  cursor: pointer;
}

.role-command--primary {
  border-color: #16a34a;
  background: #16a34a;
  color: #fff;
}

.role-command--create {
  border-color: #2563eb;
  background: #2563eb;
  color: #fff;
}

.role-command:disabled {
  opacity: 0.62;
  cursor: not-allowed;
}

.role-list-error {
  margin: 12px 20px 0;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fef2f2;
  color: #b91c1c;
  font-size: 13px;
}

.role-list-results {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  scrollbar-width: thin;
}

.role-list-item {
  padding: 14px 18px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.22);
  background: #fff;
  transition: background 0.18s ease, box-shadow 0.18s ease;
}

.role-list-item:hover {
  background: #f8fafc;
}

.role-list-item.is-selected {
  background: #eff6ff;
  box-shadow: inset 0 0 0 1px rgba(37, 99, 235, 0.45);
}

.role-list-item__top {
  display: grid;
  grid-template-columns: minmax(170px, 1fr) auto auto;
  align-items: center;
  gap: 12px;
}

.role-list-item__select {
  min-width: 0 !important;
  min-height: 44px !important;
  height: auto !important;
  padding: 0 !important;
  display: flex;
  align-items: center;
  gap: 10px;
  border: 0;
  border-radius: 0 !important;
  background: transparent;
  color: #0f172a;
  text-align: left;
  cursor: pointer;
}

.role-list-item__icon {
  flex: 0 0 auto;
  color: #2563eb;
  font-size: 18px;
}

.role-list-item__identity {
  min-width: 0;
  display: grid;
  gap: 4px;
}

.role-list-item__identity strong,
.role-list-item__identity small {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.role-list-item__identity strong {
  font-size: 14px;
}

.role-list-item__identity small {
  color: #64748b;
  font-size: 12px;
}

.role-list-status {
  display: inline-flex;
  align-items: center;
  min-height: 26px;
  padding: 0 9px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}

.role-list-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.role-list-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.role-list-row-actions {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: nowrap;
}

.role-list-row-actions > button {
  min-width: 0 !important;
  padding: 0 2px !important;
  border: 0;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
}

.role-list-row-actions > button.is-danger {
  color: #dc2626;
}

.role-list-members {
  min-height: 30px;
  margin-top: 10px;
  padding-left: 48px;
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.role-list-members__label {
  color: #475569;
  font-size: 12px;
  font-weight: 700;
}

.role-member {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  color: #334155;
  font-size: 12px;
}

.role-member__avatar {
  width: 26px;
  height: 26px;
  display: inline-grid;
  place-items: center;
  border-radius: 50%;
  background: #dbeafe;
  color: #1d4ed8;
  font-weight: 700;
}

.role-list-members__muted,
.role-list-members__error {
  font-size: 12px;
}

.role-list-members__muted {
  color: #64748b;
}

.role-list-members__error {
  color: #b91c1c;
}

.role-list-empty {
  flex: 1;
  min-height: 260px;
  display: grid;
  place-items: center;
  color: #64748b;
  font-size: 13px;
}

.role-list-panel :deep(.system-pagination) {
  margin: auto 18px 0;
  padding-bottom: 14px;
}

@media (max-width: 760px) {
  .role-list-item__top {
    grid-template-columns: minmax(0, 1fr) auto;
  }

  .role-list-row-actions {
    grid-column: 1 / -1;
    justify-content: flex-end;
  }

  .role-list-members {
    padding-left: 0;
  }
}

@media (prefers-reduced-motion: reduce) {
  .role-list-item {
    transition: none;
  }
}
</style>
