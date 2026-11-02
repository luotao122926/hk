import { onMounted } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemDepts } from '../composables/useSystemDepts';
const service = getService('system');
const { loading, saving, sortSaving, errorMessage, query, total, viewRows, hasRows, formOpen, formTitle, formModel, parentOptions, fetchDepts, openCreateForm, openEditForm, submitForm, submitSort, removeDept, closeForm, resetFilters } = useSystemDepts();
async function handleSearch() {
    if (query.pageNum === 1) {
        await fetchDepts();
        return;
    }
    query.pageNum = 1;
}
async function handleReset() {
    const wasFirstPage = query.pageNum === 1;
    resetFilters();
    if (wasFirstPage) {
        await fetchDepts();
    }
}
async function handleDelete(deptId) {
    const confirmed = await showNotice(`确认删除部门 ${deptId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeDept(deptId);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleSaveSort() {
    try {
        await submitSort();
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchDepts);
