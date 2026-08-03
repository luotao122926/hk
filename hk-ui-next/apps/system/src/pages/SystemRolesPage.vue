<script lang="ts" setup>
import {onMounted} from 'vue'
import type {RoleRow} from '@hk/core'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config'
import {AppShell} from '@hk/ui'
import SystemRoleDataScopeDialog from '../components/SystemRoleDataScopeDialog.vue'
import SystemRoleFormDialog from '../components/SystemRoleFormDialog.vue'
import SystemRoleListPanel from '../components/SystemRoleListPanel.vue'
import SystemRolePermissionPanel from '../components/SystemRolePermissionPanel.vue'
import {useSystemRoles} from '../composables/useSystemRoles'

const service = getService('system')
const {
  loading,
  saving,
  dataScopeSaving,
  errorMessage,
  rows,
  total,
  query,
  formOpen,
  dataScopeOpen,
  formTitle,
  formModel,
  dataScopeModel,
  resourceOptions,
  deptOptions,
  roleMembers,
  selectedRoleId,
  permissionRole,
  permissionOptions,
  permissionKeys,
  permissionLoading,
  permissionSaving,
  permissionError,
  permissionStatus,
  fetchRoles,
  selectRole,
  toggleStatus,
  togglePermission,
  toggleAllPermissions,
  resetPermissions,
  savePermissions,
  openCreateForm,
  openEditForm,
  openDataScope,
  submitForm,
  submitDataScope,
  removeRole,
  closeForm,
  closeDataScope,
  resetFilters
} = useSystemRoles()

async function handleSearch() {
  query.pageNum = 1
  await fetchRoles()
}

async function handleReset() {
  resetFilters()
  await fetchRoles()
}

async function handleToggleStatus(row: RoleRow) {
  try {
    await toggleStatus(row)
  } catch (error) {
    console.error(error)
  }
}

async function handleDelete(row: RoleRow) {
  if (row.roleId === undefined) return
  const confirmed = await showNotice(`确认删除角色“${row.roleName || '-'}”吗？`)
  if (!confirmed) return
  try {
    await removeRole(row.roleId)
  } catch (error) {
    console.error(error)
  }
}

async function handlePermissionReset() {
  try {
    await resetPermissions()
  } catch (error) {
    console.error(error)
  }
}

async function handlePermissionSave() {
  try {
    await savePermissions()
  } catch (error) {
    console.error(error)
  }
}

onMounted(fetchRoles)
</script>

<template>
  <AppShell
      :accent="service.accent"
      :env-label="runtimeEnv.appEnv"
      :title="`${service.title} / 角色管理`"
      description="统一维护角色、成员及系统资源权限。"
  >
    <div class="roles-workspace">
      <SystemRoleListPanel
          v-model:page-num="query.pageNum"
          v-model:page-size="query.pageSize"
          v-model:role-key="query.roleKey"
          v-model:role-name="query.roleName"
          v-model:status="query.status"
          :error-message="errorMessage"
          :loading="loading"
          :members="roleMembers"
          :rows="rows"
          :selected-role-id="selectedRoleId"
          :total="total"
          @create="openCreateForm"
          @data-scope="openDataScope"
          @edit="openEditForm"
          @page-change="fetchRoles"
          @remove="handleDelete"
          @reset="handleReset"
          @search="handleSearch"
          @select="selectRole"
          @toggle-status="handleToggleStatus"
      />

      <SystemRolePermissionPanel
          :error-message="permissionError"
          :loading="permissionLoading"
          :nodes="permissionOptions"
          :role="permissionRole"
          :saving="permissionSaving"
          :selected-keys="permissionKeys"
          :status-message="permissionStatus"
          @data-scope="openDataScope"
          @edit="openEditForm"
          @reset="handlePermissionReset"
          @save="handlePermissionSave"
          @toggle="togglePermission"
          @toggle-all="toggleAllPermissions"
      />
    </div>

    <SystemRoleFormDialog
        :loading="saving"
        :model-value="formModel"
        :open="formOpen"
        :resource-options="resourceOptions"
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />

    <SystemRoleDataScopeDialog
        :dept-options="deptOptions"
        :loading="dataScopeSaving"
        :model-value="dataScopeModel"
        :open="dataScopeOpen"
        @close="closeDataScope"
        @submit="submitDataScope"
    />
  </AppShell>
</template>

<style scoped>
.roles-workspace {
  width: 100%;
  height: calc(100dvh - 144px);
  min-width: 0;
  min-height: 0;
  display: grid;
  grid-template-columns: minmax(0, 58fr) minmax(0, 42fr);
  grid-template-rows: minmax(0, 1fr);
  align-items: stretch;
  gap: 16px;
  overflow: hidden;
}

@media (max-width: 960px) {
  .roles-workspace {
    height: calc(100dvh - 244px);
  }
}
</style>
