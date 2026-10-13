<script lang="ts" setup>
import {runtimeEnv} from '@hk/config/runtime'
import {useRouter} from 'vue-router'
import SystemButton from './SystemButton.vue'
import {SystemRowActions} from '@hk/ui'
import SystemDynamicQueryBar from './SystemDynamicQueryBar.vue'

import type {RoleRow} from '@hk/core'
import SystemMoreActions from './SystemMoreActions.vue'
import SystemPagination from './SystemPagination.vue'
import SystemAuditTableColumns from './SystemAuditTableColumns.vue'
import type {RoleMemberSummary} from '../composables/useSystemRoles'

const pageNum = defineModel<number>('pageNum', {required: true})
const pageSize = defineModel<number>('pageSize', {required: true})
const router = useRouter()

const props = defineProps<{
  loading: boolean
  query: Record<string, unknown>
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

function openRoleUsers(roleId?: string | number) {
  if (roleId === undefined) {
    return
  }
  void router.push(`/roles/${roleId}/users`)
}

</script>

<template>
  <div class="role-list-panel system-standard-page">
    <section class="hk-panel system-standard-filter-panel role-list-filter-panel">
      <SystemDynamicQueryBar :enum-service-prefix="runtimeEnv.prefixes.system" :loading="loading" :query="props.query" @reset="emit('reset')" @search="emit('search')">
        <template #actions>
          <SystemButton data-button-name="新增" variant="primary" @click="emit('create')">新增</SystemButton>
        </template>
        <template #moreActions>
          <slot name="excelActions"/>
        </template>
      </SystemDynamicQueryBar>
    </section>

    <section class="hk-panel system-standard-results-panel role-list-results-panel">
      <div class="role-list-table-wrap system-table-layout-wrap">
        <table class="role-list-table system-table--managed">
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
          <th data-column-code="users">角色用户</th>
          <SystemAuditTableColumns mode="header"/>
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
          <SystemAuditTableColumns :row="row" mode="cells"/>
          <td>
            <SystemRowActions>
              <SystemButton data-button-name="编辑" variant="ghost" @click="emit('edit', row.roleId || '')">编辑
              </SystemButton>
              <SystemButton data-button-name="删除" variant="danger" @click="emit('remove', row)">删除</SystemButton>
              <SystemMoreActions>
                <SystemButton data-button-name="启用|停用" variant="ghost" @click="emit('toggleStatus', row)">
                  {{ row.status === '0' ? '停用' : '启用' }}
                </SystemButton>
                <SystemButton data-button-name="数据权限" variant="ghost" @click="emit('dataScope', row.roleId || '')">
                  数据权限
                </SystemButton>
                <SystemButton data-button-name="租户权限" variant="ghost"
                              @click="emit('tenantScope', row.roleId || '')">
                  分配租户
                </SystemButton>
                <SystemButton data-button-name="分配用户" variant="ghost" @click="openRoleUsers(row.roleId)">分配用户
                </SystemButton>
              </SystemMoreActions>
            </SystemRowActions>
          </td>
        </tr>
        </tbody>
      </table>
      </div>

      <div v-if="!loading && !rows.length" class="role-list-empty">暂无角色数据</div>
      <div v-if="loading" class="role-list-empty">角色数据加载中...</div>

      <SystemPagination
          v-model:page-num="pageNum"
          v-model:page-size="pageSize"
          :total="total"
          @change="emit('pageChange')"
      />
    </section>
  </div>
</template>

<style scoped>
.role-list-panel {
  height: 100%;
  min-width: 0;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  gap: 12px;
}

.role-list-filter-panel {
  flex: 0 0 auto;
  min-width: 0;
  padding: 16px 18px !important;
}

.role-list-results-panel {
  flex: 1;
  min-height: 0;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.role-list-table th,
.role-list-table td {
  text-align: left;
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
  flex: 0 0 auto;
  min-height: 120px;
  display: grid;
  place-items: center;
  color: #64748b;
  font-size: 13px;
}

.role-list-panel :deep(.system-pagination) {
  margin-top: auto;
}

@media (prefers-reduced-motion: reduce) {
  .role-list-table tbody tr {
    transition: none;
  }
}

</style>
