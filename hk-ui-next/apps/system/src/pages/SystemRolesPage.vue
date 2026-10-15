<script lang="ts" setup>
import {onMounted} from 'vue'
import type {RoleRow} from '@hk/core'
import {showNotice} from '@hk/core'
import {getService, runtimeEnv} from '@hk/config/runtime'
import {AppShell} from '@hk/ui/shell'
import SystemRoleDataScopeDialog from '../components/SystemRoleDataScopeDialog.vue'
import SystemRoleFormDialog from '../components/SystemRoleFormDialog.vue'
import SystemRoleListPanel from '../components/SystemRoleListPanel.vue'
import SystemRolePermissionPanel from '../components/SystemRolePermissionPanel.vue'
import SystemRoleTenantScopeDialog from '../components/SystemRoleTenantScopeDialog.vue'
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue'
import {useSystemRoles} from '../composables/useSystemRoles'

const service = getService('system')
const {
  loading,
  saving,
  dataScopeSaving,
  dataScopeLoading,
  dataScopeReady,
  dataScopeRules,
  dataScopeMetadata,
  dataScopeError,
  tenantScopeSaving,
  errorMessage,
  rows,
  total,
  query,
  formOpen,
  dataScopeOpen,
  tenantScopeOpen,
  formTitle,
  formModel,
  dataScopeModel,
  tenantScopeModel,
  deptOptions,
  tenantOptions,
  tenantScopeError,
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
  openTenantScope,
  submitForm,
  submitDataScope,
  submitTenantScope,
  removeRole,
  closeForm,
  closeDataScope,
  closeTenantScope,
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
  if (row.roleId === undefined) {
    return
  }
  const confirmed = await showNotice(`确认删除角色“${row.roleName || '-'}”吗？`)
  if (!confirmed) {
    return
  }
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

async function handleTenantScopeSubmit(payload: Pick<RoleRow, 'roleId' | 'tenantIds'>) {
  try {
    await submitTenantScope(payload)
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
          :error-message="errorMessage"
          :loading="loading"
          :members="roleMembers"
          :query="query"
          :rows="rows"
          :selected-role-id="selectedRoleId"
          :total="total"
          @create="openCreateForm"
          @edit="openEditForm"
          @remove="handleDelete"
          @reset="handleReset"
          @search="handleSearch"
          @select="selectRole"
          @data-scope="openDataScope"
          @tenant-scope="openTenantScope"
          @page-change="fetchRoles"
          @toggle-status="handleToggleStatus"
      >
        <template #excelActions>
          <SystemExcelActions
              :has-rows="rows.length > 0"
              :query="query"
              business-type="role"
              embedded
              filename="角色数据.xlsx"
              service-name="system"
              @imported="fetchRoles"
          />
        </template>
      </SystemRoleListPanel>

      <SystemRolePermissionPanel
          :error-message="permissionError"
          :loading="permissionLoading"
          :nodes="permissionOptions"
          :role="permissionRole"
          :saving="permissionSaving"
          :selected-keys="permissionKeys"
          :status-message="permissionStatus"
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
        :title="formTitle"
        @close="closeForm"
        @submit="submitForm"
    />

    <SystemRoleDataScopeDialog
        :dept-options="deptOptions"
        :loading="dataScopeSaving || dataScopeLoading"
        :ready="dataScopeReady"
        :rules="dataScopeRules"
        :metadata="dataScopeMetadata"
        :error-message="dataScopeError"
        :model-value="dataScopeModel"
        :open="dataScopeOpen"
        @close="closeDataScope"
        @submit="submitDataScope"
    />

    <SystemRoleTenantScopeDialog
        :error-message="tenantScopeError"
        :loading="tenantScopeSaving"
        :model-value="tenantScopeModel"
        :open="tenantScopeOpen"
        :tenant-options="tenantOptions"
        @close="closeTenantScope"
        @submit="handleTenantScopeSubmit"
    />
  </AppShell>
</template>

<style scoped>
.roles-workspace {
  width: 100%;
  height: 100%;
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
    height: 100%;
  }
}
</style>
