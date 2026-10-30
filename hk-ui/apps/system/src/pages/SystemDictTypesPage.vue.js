import { onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { useSystemDictTypes } from '../composables/useSystemDictTypes';
const service = getService('system');
const router = useRouter();
const { loading, saving, refreshing, errorMessage, rows, total, query, hasRows, formOpen, formTitle, formModel, fetchDictTypes, openCreateForm, openEditForm, submitForm, removeDictType, refreshCache, closeForm, resetFilters } = useSystemDictTypes();
function dictDataLocation(dictId) {
    return `/dicts/${dictId}/data`;
}
function openDictData(dictId) {
    void router.push(dictDataLocation(dictId));
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchDictTypes();
}
async function handleReset() {
    resetFilters();
    await fetchDictTypes();
}
async function handleDelete(dictId) {
    if (!await showNotice(`确认删除字典类型 ${dictId} 吗？`)) {
        return;
    }
    try {
        await removeDictType(dictId);
    }
    catch (error) {
        console.error(error);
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
onMounted(fetchDictTypes);
