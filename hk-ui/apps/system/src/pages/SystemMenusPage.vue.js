import { onMounted } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemMenus } from '../composables/useSystemMenus';
const service = getService('system');
const { loading, saving, copySaving, errorMessage, query, total, viewRows, hasRows, formOpen, copyOpen, copyErrorMessage, copySource, copySourceSystemId, formTitle, formModel, parentOptions, pageOptions, pageCheckedKeys, systems, loadOptions, fetchMenus, openCreateForm, openEditForm, submitForm, removeMenu, openCopyForm, submitCopy, closeCopyForm, closeForm, resetFilters } = useSystemMenus();
async function handleSearch() {
    if (query.pageNum === 1) {
        await fetchMenus();
        return;
    }
    query.pageNum = 1;
}
async function handleReset() {
    const wasFirstPage = query.pageNum === 1;
    resetFilters();
    if (wasFirstPage) {
        await fetchMenus();
    }
}
async function handleDelete(menuId, menuName) {
    const confirmed = await showNotice(`确认删除菜单“${menuName}”吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeMenu(menuId);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleCopy(targetSystemId) {
    try {
        await submitCopy(targetSystemId);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await loadOptions();
    await fetchMenus();
});
