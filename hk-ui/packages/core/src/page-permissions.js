import { computed, ref } from 'vue';
import { filterPermittedColumns, getCachedPermissionResource, getPermissionResource, resolvePageDisplayPermission, } from './system-permission-api';
import { getPermissionContext, getUserProfile, setPermissionContext } from './storage';
export function usePagePermissions(initialContext) {
    const context = ref(initialContext || getPermissionContext());
    const buttonIds = ref([]);
    const buttons = ref([]);
    const columns = ref([]);
    const columnCodes = ref([]);
    const columnPermissionConfigured = ref(true);
    const loading = ref(false);
    const loaded = ref(false);
    const unrestricted = computed(() => String(getUserProfile()?.userId || '') === '1');
    const columnUnrestricted = computed(() => unrestricted.value
        || (loaded.value && !columnPermissionConfigured.value));
    const ready = computed(() => [context.value.systemId, context.value.menuId, context.value.pageId]
        .every(value => value !== undefined && value !== null && String(value).trim() !== ''));
    async function load(nextContext) {
        if (nextContext) {
            context.value = nextContext;
        }
        loaded.value = false;
        if (!ready.value) {
            buttonIds.value = [];
            buttons.value = [];
            columns.value = [];
            columnCodes.value = [];
            columnPermissionConfigured.value = true;
            loaded.value = true;
            return;
        }
        loading.value = true;
        try {
            const completeContext = context.value;
            setPermissionContext(completeContext);
            const resource = getCachedPermissionResource() || (await getPermissionResource()).data;
            const pagePermission = resolvePageDisplayPermission(resource, completeContext);
            buttonIds.value = pagePermission.buttonIds;
            buttons.value = pagePermission.buttons;
            columns.value = pagePermission.columns;
            columnCodes.value = pagePermission.columnCodes;
            columnPermissionConfigured.value = pagePermission.columnPermissionConfigured;
        }
        finally {
            loading.value = false;
            loaded.value = true;
        }
    }
    function canShowButton(buttonId) {
        return buttonIds.value.some((id) => String(id) === String(buttonId));
    }
    function canShowColumn(...codes) {
        if (columnUnrestricted.value) {
            return true;
        }
        const allowedCodes = new Set(columnCodes.value.map(String));
        return codes.some(code => allowedCodes.has(String(code)));
    }
    function visibleColumns(columns) {
        if (columnUnrestricted.value) {
            return columns;
        }
        return filterPermittedColumns(columns, columnCodes.value);
    }
    return {
        context,
        buttonIds,
        buttons,
        columns,
        columnCodes,
        columnPermissionConfigured,
        loading,
        loaded,
        ready,
        unrestricted,
        columnUnrestricted,
        load,
        canShowButton,
        canShowColumn,
        visibleColumns
    };
}
