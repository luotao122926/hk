import { onMounted } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemTenants } from '../composables/useSystemTenants';
const service = getService('system');
const { loading, saving, optionsLoading, errorMessage, formErrorMessage, rows, dataSourceOptions, total, query, hasRows, formOpen, formTitle, formModel, fetchTenants, openCreateForm, openEditForm, submitForm, removeTenant, closeForm, resetFilters } = useSystemTenants();
async function handleSearch() {
    query.pageNum = 1;
    await fetchTenants();
}
async function handleReset() {
    resetFilters();
    await fetchTenants();
}
async function handleDelete(tenantId) {
    if (!await showNotice(`确认删除租户 ${tenantId} 吗？`)) {
        return;
    }
    try {
        await removeTenant(tenantId);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchTenants);
