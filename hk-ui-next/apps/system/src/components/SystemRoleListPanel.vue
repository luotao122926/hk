<script lang="ts" setup>
import SystemSelectField from './SystemSelectField.vue'

import {RouterLink} from 'vue-router'
import {formatDisplayTime, type RoleRow} from '@hk/core'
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

defineSlots<{
  excelActions(): unknown
}>()

function memberSummary(roleId?: string | number) {
  return roleId === undefined ? undefined : props.members[String(roleId)]
}

function isSelected(roleId?: string | number) {
  return roleId !== undefined && String(roleId) === String(props.selectedRoleId)
}

function dataScopeLabel(value?: string) {
  return ({
    '1': '全部数据',
    '2': '自定义数据',
    '3': '本部门数据',
    '4': '本部门及以下',
    '5': '仅本人数据'
  } as Record<string, string>)[value || ''] || '-'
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
        <input v-model="roleName" placeholder="请输入角色名称" type="text" @keyup.enter="emit('search')"/>
      </label>
      <label class="role-list-field">
        <span>权限字符</span>
        <input v-model="roleKey" placeholder="请输入权限字符" type="text" @keyup.enter="emit('search')"/>
      </label>
      <label class="role-list-field">
        <span>状态</span>
        <SystemSelectField v-model="status"
                           :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]"
                           placeholder="请选择"/>
      </label>
      <div class="role-list-actions">
        <button :disabled="loading" class="system-btn system-btn--secondary role-command role-command--primary" data-button-name="查询" type="button"
                @click="emit('search')">
          {{ loading ? '查询中...' : '查询' }}
        </button>
        <button class="system-btn system-btn--primary role-command role-command--create" data-button-name="新增" type="button" @click="emit('create')">
          新增
        </button>
        <SystemMoreActions>
          <button class="system-btn system-btn--ghost role-command" data-button-name="重置" type="button" @click="emit('reset')">重置</button>
          <slot name="excelActions" />
        </SystemMoreActions>
      </div>
    </div>

    <p v-if="errorMessage" class="role-list-error">{{ errorMessage }}</p>

    <div v-if="rows.length" class="role-list-table-wrap">
      <table class="role-list-table">
        <thead>
        <tr>
          <th data-column-code="roleName">角色名称</th>
          <th data-column-code="roleKey">权限字符</th>
          <th data-column-code="roleSort">显示顺序</th>
          <th data-column-code="status">状态</th>
          <th data-column-code="roleId">角色编号</th>
          <th data-column-code="dataScope">数据范围</th>
          <th data-column-code="menuCheckStrictly">菜单级联</th>
          <th data-column-code="deptCheckStrictly">部门级联</th>
          <th data-column-code="createBy">创建人</th>
          <th data-column-code="createTime">创建时间</th>
          <th data-column-code="updateBy">更新人</th>
          <th data-column-code="updateTime">更新时间</th>
          <th data-column-code="remark">备注</th>
          <th data-column-code="users">角色用户</th>
          <th class="system-table-operation-column">操作</th>
        </tr>
        </thead>
        <tbody>
        <tr v-for="row in rows" :key="row.roleId" :class="{'is-selected': isSelected(row.roleId)}">
          <td>
            <button
                :aria-pressed="isSelected(row.roleId)"
                class="role-list-name"
                data-button-access-ignore="true"
                type="button"
                @click="emit('select', row.roleId || '')"
            >
              {{ row.roleName || '-' }}
            </button>
          </td>
          <td>{{ row.roleKey || '-' }}</td>
          <td>{{ row.roleSort ?? '-' }}</td>
          <td>
            <span :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="role-list-status">
              {{ row.status === '0' ? '启用' : '停用' }}
            </span>
          </td>
          <td>{{ row.roleId ?? '-' }}</td>
          <td>{{ dataScopeLabel(row.dataScope) }}</td>
          <td>{{ row.menuCheckStrictly ? '是' : '否' }}</td>
          <td>{{ row.deptCheckStrictly ? '是' : '否' }}</td>
          <td>{{ row.createBy || '-' }}</td>
          <td>{{ formatDisplayTime(row.createTime) }}</td>
          <td>{{ row.updateBy || '-' }}</td>
          <td>{{ formatDisplayTime(row.updateTime) }}</td>
          <td>{{ row.remark || '-' }}</td>
          <td>
            <div class="role-list-members-cell">
              <span v-if="memberSummary(row.roleId)?.loading" class="role-list-members__muted">加载中...</span>
              <span v-else-if="memberSummary(row.roleId)?.error" class="role-list-members__error">成员加载失败</span>
              <template v-else-if="memberSummary(row.roleId)?.rows.length">
                <span v-for="user in memberSummary(row.roleId)?.rows" :key="user.userId" class="role-member-name">
                  {{ user.nickName || user.userName }}
                </span>
                <span
                    v-if="(memberSummary(row.roleId)?.total || 0) > (memberSummary(row.roleId)?.rows.length || 0)"
                    class="role-list-members__muted"
                >
                  等 {{ memberSummary(row.roleId)?.total }} 人
                </span>
              </template>
              <span v-else class="role-list-members__muted">暂无用户</span>
            </div>
          </td>
          <td>
            <div class="role-list-row-actions">
              <button data-button-name="编辑" type="button" @click="emit('edit', row.roleId || '')">编辑</button>
              <button class="is-danger" data-button-name="删除" type="button" @click="emit('remove', row)">删除</button>
              <SystemMoreActions>
                <button data-button-name="启用|停用" type="button" @click="emit('toggleStatus', row)">
                  {{ row.status === '0' ? '停用' : '启用' }}
                </button>
                <button data-button-name="数据权限" type="button" @click="emit('dataScope', row.roleId || '')">
                  数据权限
                </button>
                <button data-button-name="租户权限" type="button" @click="emit('tenantScope', row.roleId || '')">
                  分配租户
                </button>
                <RouterLink :to="`/roles/${row.roleId}/users`" data-button-name="分配用户">分配用户</RouterLink>
              </SystemMoreActions>
            </div>
          </td>
        </tr>
        </tbody>
      </table>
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

.role-list-table-wrap {
  flex: 1;
  min-height: 0;
  overflow: auto;
  overscroll-behavior: contain;
  scrollbar-gutter: stable;
  scrollbar-width: thin;
}

.role-list-table {
  width: 100%;
  border-collapse: separate;
  border-spacing: 0;
  table-layout: fixed;
}

.role-list-table th,
.role-list-table td {
  padding: 13px 14px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  color: #334155;
  font-size: 13px;
  text-align: left;
  vertical-align: middle;
}

.role-list-table th {
  position: sticky;
  top: 0;
  z-index: 2;
  background: #f8fafc;
  color: #475569;
  font-weight: 700;
}

.role-list-table tbody tr {
  background: #fff;
  transition: background-color 0.16s ease;
}

.role-list-table tbody tr:hover {
  background: #f8fafc;
}

.role-list-table tbody tr.is-selected {
  background: #eff6ff;
}

.role-list-name {
  min-width: 0 !important;
  height: auto !important;
  min-height: 0 !important;
  padding: 0 !important;
  border: 0;
  background: transparent;
  color: #2563eb;
  font: inherit;
  font-weight: 700;
  text-align: left;
  cursor: pointer;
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

.role-list-members-cell {
  display: flex;
  align-items: center;
  gap: 5px;
  flex-wrap: wrap;
}

.role-member-name {
  color: #334155;
  font-size: 12px;
}

.role-member-name + .role-member-name::before {
  margin-right: 5px;
  color: #94a3b8;
  content: '、';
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
  .role-list-row-actions {
    gap: 5px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .role-list-table tbody tr {
    transition: none;
  }
}
</style>
