import { onMounted } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemRoles } from '../composables/useSystemRoles';
const service = getService('system');
const { loading, saving, dataScopeSaving, dataScopeLoading, dataScopeReady, dataScopeRules, dataScopeMetadata, dataScopeError, tenantScopeSaving, errorMessage, rows, total, query, formOpen, dataScopeOpen, tenantScopeOpen, formTitle, formModel, dataScopeModel, tenantScopeModel, deptOptions, tenantOptions, tenantScopeError, roleMembers, selectedRoleId, permissionRole, permissionOptions, permissionKeys, permissionLoading, permissionSaving, permissionError, permissionStatus, fetchRoles, selectRole, toggleStatus, togglePermission, toggleAllPermissions, resetPermissions, savePermissions, openCreateForm, openEditForm, openDataScope, openTenantScope, submitForm, submitDataScope, submitTenantScope, removeRole, closeForm, closeDataScope, closeTenantScope, resetFilters } = useSystemRoles();
async function handleSearch() {
    query.pageNum = 1;
    await fetchRoles();
}
async function handleReset() {
    resetFilters();
    await fetchRoles();
}
async function handleToggleStatus(row) {
    try {
        await toggleStatus(row);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleDelete(row) {
    if (row.id === undefined) {
        return;
    }
    const confirmed = await showNotice(`确认删除角色“${row.roleName || '-'}”吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeRole(row.id);
    }
    catch (error) {
        console.error(error);
    }
}
async function handlePermissionReset() {
    try {
        await resetPermissions();
    }
    catch (error) {
        console.error(error);
    }
}
async function handlePermissionSave() {
    try {
        await savePermissions();
    }
    catch (error) {
        console.error(error);
    }
}
async function handleTenantScopeSubmit(payload) {
    try {
        await submitTenantScope(payload);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchRoles);
