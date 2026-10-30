import { computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { getPermissionContext, showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemDictData } from '../composables/useSystemDictData';
import { permissionPageLocation, usePermissionNavigation } from '../composables/usePermissionNavigation';
const route = useRoute();
const router = useRouter();
const service = getService('system');
const dictId = String(route.params.dictId || '');
const { resource: permissionResource, load: loadPermissionNavigation } = usePermissionNavigation();
const { loading, saving, errorMessage, rows, total, typeOptions, query, hasRows, formOpen, formTitle, formModel, initialize, fetchDictData, openCreateForm, openEditForm, submitForm, removeDictData, closeForm, resetFilters } = useSystemDictData(dictId);
const currentSystemId = computed(() => String(getPermissionContext().systemId || ''));
function flattenPages(pages) {
    return pages.flatMap(page => [page, ...flattenPages(page.children || [])]);
}
const dictTypesLocation = computed(() => {
    const systems = permissionResource.value?.systems || [];
    const prioritizedSystems = currentSystemId.value
        ? [
            ...systems.filter((system) => String(system.systemId) === currentSystemId.value),
            ...systems.filter((system) => String(system.systemId) !== currentSystemId.value)
        ]
        : systems;
    for (const system of prioritizedSystems) {
        for (const menu of system.menus || []) {
            const page = flattenPages(menu.pages || []).find((item) => {
                const routeName = String(item.routeName || '').toLowerCase();
                const pageName = String(item.name || '');
                const pagePath = String(item.path || '').replace(/^\/+/, '');
                return routeName === 'dicts' || pageName === '字典管理' || pagePath === 'dicts';
            });
            if (page) {
                return permissionPageLocation({ system, menu, page });
            }
        }
    }
    return '/dicts';
});
function listClassLabel(value) {
    return value || 'default';
}
function goBackToDictTypes() {
    void router.push(dictTypesLocation.value);
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchDictData();
}
async function handleReset() {
    resetFilters();
    await fetchDictData();
}
async function handleDelete(dictCode) {
    if (!await showNotice(`确认删除字典数据 ${dictCode} 吗？`)) {
        return;
    }
    try {
        await removeDictData(dictCode);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await loadPermissionNavigation();
    await initialize();
});
