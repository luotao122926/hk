<script lang="ts" setup>
import SystemSelectField from '../components/SystemSelectField.vue'

import {computed, inject, onMounted} from 'vue'
import {RouterLink} from 'vue-router'
import {AppShell} from '@hk/ui/shell'
import {formatDisplayTime, showError, showNotice, type UserFormPayload, type UserRow} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import SystemUserDetailDrawer from '../components/SystemUserDetailDrawer.vue'
import SystemUserFormDialog from '../components/SystemUserFormDialog.vue'
import SystemUserPasswordDialog from '../components/SystemUserPasswordDialog.vue'
import SystemUserRoleDialog from '../components/SystemUserRoleDialog.vue'
import SystemMoreActions from '../components/SystemMoreActions.vue'
import SystemPagination from '../components/SystemPagination.vue'
import {useSystemUsers} from '../composables/useSystemUsers'
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess'
import {
  SYSTEM_BUTTON_ACCESS_KEY,
  isSystemButtonDeclarationAllowed
} from '../directives/systemButtonAccess'

const service = getService('system')
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY)
const buttonAccess = inject(SYSTEM_BUTTON_ACCESS_KEY)

type UserColumnKey = 'userId' | 'userName' | 'nickName' | 'deptName' | 'phonenumber' | 'status' | 'createTime'

interface UserTableColumn {
  key: UserColumnKey
  label: string
}

const userTableColumns: UserTableColumn[] = [
  {key: 'userId', label: '用户编号'},
  {key: 'userName', label: '用户名'},
  {key: 'nickName', label: '昵称'},
  {key: 'deptName', label: '部门'},
  {key: 'phonenumber', label: '手机号码'},
  {key: 'status', label: '状态'},
  {key: 'createTime', label: '创建时间'}
]

const visibleUserColumns = computed(() => {
  if (pageAccess?.value.unrestricted) return userTableColumns
  if (!pageAccess?.value.loaded) return []
  const allowed = new Set(pageAccess.value.columnCodes.map(String))
  return userTableColumns.filter(column => allowed.has(column.key))
})
const permittedColumnCodes = computed(() => pageAccess?.value.columnCodes || [])
const canViewUserDetail = computed(() => {
  const state = buttonAccess?.value
  return state ? isSystemButtonDeclarationAllowed(undefined, '详情', false, state) : true
})
const {
  loading,
  saving,
  passwordSaving,
  roleSaving,
  errorMessage,
  rows,
  total,
  query,
  hasRows,
  formOpen,
  detailOpen,
  passwordOpen,
  roleOpen,
  formTitle,
  formModel,
  detailModel,
  detailPostOptions,
  detailRoleOptions,
  passwordTarget,
  roleTargetUser,
  roleOptionsForUser,
  deptOptions,
  postOptions,
  roleOptions,
  fetchUsers,
  toggleStatus,
  openCreateForm,
  openEditForm,
  openDetail,
  openPasswordDialog,
  openRoleDialog,
  submitForm,
  submitPasswordReset,
  submitRoleAssignment,
  removeUser,
  closeForm,
  closeDetail,
  closePasswordDialog,
  closeRoleDialog,
  resetFilters
} = useSystemUsers()

async function handleSearch() {
  query.pageNum = 1
  await fetchUsers()
}

async function handleReset() {
  resetFilters()
  await fetchUsers()
}

async function handleToggleStatus(userId: string | number) {
  const row = rows.value.find((item) => item.userId === userId)
  if (!row) return
  try {
    await toggleStatus(row)
  } catch (error) {
    console.error(error)
  }
}

async function handleDelete(userId: string | number) {
  const confirmed = await showNotice(`确认删除用户 ${userId} 吗？`)
  if (!confirmed) return
  try {
    await removeUser(userId)
  } catch (error) {
    console.error(error)
  }
}

async function handleFormSubmit(payload: UserFormPayload) {
  try {
    await submitForm(payload)
  } catch (error) {
    await showError(error instanceof Error ? error.message : '保存用户失败')
  }
}

async function handlePasswordSubmit(password: string) {
  try {
    await submitPasswordReset(password)
  } catch (error) {
    await showError(error instanceof Error ? error.message : '重置密码失败')
  }
}

async function handleRoleSubmit(roleIds: Array<string | number>) {
  try {
    await submitRoleAssignment(roleIds)
  } catch (error) {
    await showError(error instanceof Error ? error.message : '保存角色分配失败')
  }
}

function getColumnValue(row: UserRow, column: UserColumnKey) {
  if (column === 'deptName') return row.dept?.deptName || '-'
  if (column === 'createTime') return formatDisplayTime(row.createTime)
  const value = row[column]
  return value === undefined || value === null || value === '' ? '-' : value
}

onMounted(fetchUsers)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 用户管理`"
      description="用户管理已经迁入新的 system 子应用，当前支持新增、编辑、详情查看、删除、重置密码与角色分配。"
  >
    <div class="users-page">
      <section class="hk-panel">
        <div class="users-toolbar">
          <label class="users-field">
            <span>用户名</span>
            <input v-model="query.userName" placeholder="请输入用户名" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="users-field">
            <span>手机号码</span>
            <input v-model="query.phonenumber" placeholder="请输入手机号码" type="text" @keyup.enter="handleSearch"/>
          </label>
          <label class="users-field">
            <span>状态</span>
            <SystemSelectField v-model="query.status" :options="[{value:'',label:'全部'},{value:'0',label:'启用'},{value:'1',label:'停用'}]" placeholder="请选择" />
          </label>
          <div class="users-actions">
            <button :disabled="loading" class="users-btn" data-button-name="查询" @click="handleSearch">{{
                loading ? '查询中...' : '查询'
              }}
            </button>
            <button class="users-btn users-btn--create" data-button-name="新增用户" @click="openCreateForm">新增用户</button>
            <SystemMoreActions>
              <button class="users-btn users-btn--soft" data-button-name="重置" @click="handleReset">重置</button>
              <RouterLink class="users-btn users-btn--plain" data-button-name="个人中心" to="/profile/info">个人中心</RouterLink>
            </SystemMoreActions>
          </div>
        </div>
      </section>

      <section class="hk-panel">
        <div class="users-summary">
          <div>
            <p class="hk-eyebrow">用户总数</p>
            <h2 class="hk-card-title">{{ total }}</h2>
          </div>
        </div>

        <p v-if="errorMessage" class="users-error">{{ errorMessage }}</p>

        <div v-if="hasRows && pageAccess?.loaded" class="users-table-wrap">
          <table class="users-table">
            <thead>
            <tr>
              <th v-for="column in visibleUserColumns" :key="column.key">{{ column.label }}</th>
              <th class="system-table-operation-column">操作</th>
            </tr>
            </thead>
            <tbody>
            <tr v-for="row in rows" :key="row.userId">
              <td v-for="column in visibleUserColumns" :key="column.key">
                <button v-if="column.key === 'userName' && canViewUserDetail" class="users-link users-link--primary"
                        data-button-name="详情" @click="openDetail(row.userId)">
                  {{ row.userName }}
                </button>
                <span v-else-if="column.key === 'userName'">{{ row.userName || '-' }}</span>
                <span v-else-if="column.key === 'status'"
                      :class="row.status === '0' ? 'is-active' : 'is-inactive'" class="users-status">
                  {{ row.status === '0' ? '启用' : '停用' }}
                </span>
                <template v-else>{{ getColumnValue(row, column.key) }}</template>
              </td>
              <td>
                <div class="users-row-actions">
                  <button class="users-link" data-button-name="启用|停用" @click="handleToggleStatus(row.userId)">
                    {{ row.status === '0' ? '停用' : '启用' }}
                  </button>
                  <button class="users-link" data-button-name="编辑" @click="openEditForm(row.userId)">编辑</button>
                  <button class="users-link users-link--danger" data-button-name="删除" @click="handleDelete(row.userId)">删除</button>
                  <SystemMoreActions>
                    <button class="users-link" data-button-name="重置密码" @click="openPasswordDialog(row)">重置密码</button>
                    <button class="users-link" data-button-name="分配角色" @click="openRoleDialog(row.userId)">分配角色</button>
                  </SystemMoreActions>
                </div>
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <div v-else-if="!loading && pageAccess?.loaded" class="users-empty">暂无用户数据</div>
        <SystemPagination
            v-model:page-num="query.pageNum"
            v-model:page-size="query.pageSize"
            :total="total"
            @change="fetchUsers"
        />
      </section>
    </div>

    <SystemUserFormDialog
        :column-codes="permittedColumnCodes"
        :dept-options="deptOptions"
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :post-options="postOptions"
        :role-options="roleOptions"
        :title="formTitle"
        :unrestricted="pageAccess?.unrestricted || false"
        @close="closeForm"
        @submit="handleFormSubmit"
    />

    <SystemUserDetailDrawer
        :column-codes="permittedColumnCodes"
        :open="detailOpen"
        :post-options="detailPostOptions"
        :role-options="detailRoleOptions"
        :unrestricted="pageAccess?.unrestricted || false"
        :user="detailModel"
        @close="closeDetail"
    />

    <SystemUserPasswordDialog
        :loading="passwordSaving"
        :open="passwordOpen"
        :user-name="passwordTarget?.userName || ''"
        @close="closePasswordDialog"
        @submit="handlePasswordSubmit"
    />

    <SystemUserRoleDialog
        :loading="roleSaving"
        :open="roleOpen"
        :roles="roleOptionsForUser"
        :user="roleTargetUser"
        @close="closeRoleDialog"
        @submit="handleRoleSubmit"
    />
  </AppShell>
</template>

<style scoped>
.users-page {
  display: grid;
  gap: 20px;
}

.users-toolbar {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
}

.users-field {
  display: grid;
  gap: 8px;
}

.users-field span {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.users-field input, .users-field select {
  width: 100%;
  border: 1px solid rgba(148, 163, 184, 0.35);
  border-radius: 14px;
  padding: 12px 14px;
  font-size: 14px;
  background: white;
}

.users-actions {
  display: flex;
  align-items: end;
  gap: 12px;
  flex-wrap: wrap;
}

.users-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-height: 44px;
  padding: 0 16px;
  border: none;
  border-radius: 14px;
  background: #16a34a;
  color: white;
  font-weight: 700;
  cursor: pointer;
  text-decoration: none;
}

.users-btn--soft {
  background: #0f766e;
}

.users-btn--create {
  background: #2563eb;
}

.users-btn--plain {
  background: #e2e8f0;
  color: #0f172a;
}

.users-summary {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 16px;
  margin-bottom: 16px;
}

.users-error {
  margin: 0 0 16px;
  border-radius: 14px;
  background: #fef2f2;
  color: #b91c1c;
  padding: 12px 14px;
}

.users-table-wrap {
  overflow: visible;
}

.users-table {
  width: 100%;
  border-collapse: collapse;
}

.users-table th, .users-table td {
  padding: 14px 12px;
  border-bottom: 1px solid rgba(148, 163, 184, 0.2);
  text-align: left;
  font-size: 14px;
}

.users-table th {
  color: #475569;
  font-weight: 700;
}

.users-status {
  display: inline-flex;
  align-items: center;
  border-radius: 999px;
  padding: 6px 10px;
  font-size: 12px;
  font-weight: 700;
}

.users-status.is-active {
  background: #dcfce7;
  color: #166534;
}

.users-status.is-inactive {
  background: #fee2e2;
  color: #991b1b;
}

.users-row-actions {
  display: flex;
  gap: 8px;
  flex-wrap: nowrap;
}

.users-link {
  border: none;
  background: transparent;
  color: #0f766e;
  font-weight: 700;
  cursor: pointer;
  padding: 0;
}

.users-link--primary {
  color: #2563eb;
}

.users-link--danger {
  color: #dc2626;
}

.users-empty {
  padding: 32px 0 12px;
  color: #64748b;
  text-align: center;
}
</style>
