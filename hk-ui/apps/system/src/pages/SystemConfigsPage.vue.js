import { onMounted } from 'vue';
import { showError, showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemConfigs } from '../composables/useSystemConfigs';
const service = getService('system');
const { loading, saving, refreshing, rows, total, query, hasRows, formOpen, formTitle, formModel, fetchConfigs, openCreateForm, openEditForm, submitForm, removeConfig, refreshCache, closeForm, resetFilters } = useSystemConfigs();
async function handleSearch() {
    query.pageNum = 1;
    await fetchConfigs();
}
async function handleReset() {
    resetFilters();
    await fetchConfigs();
}
async function handleDelete(configId) {
    if (!await showNotice(`确认删除参数 ${configId} 吗？`)) {
        return;
    }
    try {
        await removeConfig(configId);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '删除参数失败');
    }
}
async function handleEdit(configId) {
    try {
        await openEditForm(configId);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '获取参数详情失败');
    }
}
async function handleSubmit(payload) {
    try {
        await submitForm(payload);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '保存参数失败');
    }
}
async function handleRefreshCache() {
    try {
        await refreshCache();
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchConfigs);
