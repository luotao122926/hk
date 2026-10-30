import { onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { useSystemModules } from '../composables/useSystemModules';
const service = getService('system');
const state = useSystemModules();
async function handleSearch() {
    state.query.pageNum = 1;
    await state.fetchSystemModules();
}
async function handleReset() {
    state.resetFilters();
    await state.fetchSystemModules();
}
async function handleOpenCreate() {
    try {
        await state.openCreateForm();
    }
    catch (error) {
        console.error(error);
    }
}
async function handleOpenEdit(systemId) {
    try {
        await state.openEditForm(systemId);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleSubmit(payload) {
    try {
        await state.submitForm(payload);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleDelete(row) {
    if (!await showNotice(`确认删除系统模块“${row.systemName}”吗？`)) {
        return;
    }
    try {
        await state.removeSystemModule(row.id || '');
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(state.fetchSystemModules);
