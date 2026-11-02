import {computed, ref} from 'vue'
import {
    filterPermittedColumns,
    getCachedPermissionResource,
    getPermissionResource,
    type PermissionColumn,
    resolvePageDisplayPermission,
} from './system-permission-api'
import {getPermissionContext, getUserProfile, type PermissionContext, setPermissionContext} from './storage'

export function usePagePermissions(initialContext?: PermissionContext) {
    const context = ref<PermissionContext>(initialContext || getPermissionContext())
    const buttonIds = ref<Array<string | number>>([])
    const buttons = ref<Array<{ btnId: string | number; name?: string }>>([])
    const columns = ref<PermissionColumn[]>([])
    const columnCodes = ref<string[]>([])
    const columnPermissionConfigured = ref(true)
    const loading = ref(false)
    const loaded = ref(false)
    const unrestricted = computed(() => String(getUserProfile()?.userId || '') === '1')
    const columnUnrestricted = computed(() => unrestricted.value
        || (loaded.value && !columnPermissionConfigured.value))

    const ready = computed(() => [context.value.systemId, context.value.menuId, context.value.pageId]
        .every(value => value !== undefined && value !== null && String(value).trim() !== ''))

    async function load(nextContext?: PermissionContext) {
        if (nextContext) {
            context.value = nextContext
        }
        loaded.value = false
        if (!ready.value) {
            buttonIds.value = []
            buttons.value = []
            columns.value = []
            columnCodes.value = []
            columnPermissionConfigured.value = true
            loaded.value = true
            return
        }
        loading.value = true
        try {
            const completeContext = context.value as Required<PermissionContext>
            setPermissionContext(completeContext)
            const resource = getCachedPermissionResource() || (await getPermissionResource()).data
            const pagePermission = resolvePageDisplayPermission(resource, completeContext)
            buttonIds.value = pagePermission.buttonIds
            buttons.value = pagePermission.buttons
            columns.value = pagePermission.columns
            columnCodes.value = pagePermission.columnCodes
            columnPermissionConfigured.value = pagePermission.columnPermissionConfigured
        } finally {
            loading.value = false
            loaded.value = true
        }
    }

    function canShowButton(buttonId: string | number) {
        return buttonIds.value.some((id) => String(id) === String(buttonId))
    }

    function canShowColumn(...codes: string[]) {
        if (columnUnrestricted.value) {
            return true
        }
        const allowedCodes = new Set(columnCodes.value.map(String))
        return codes.some(code => allowedCodes.has(String(code)))
    }

    function visibleColumns<T extends { key?: string; prop?: string; field?: string }>(columns: T[]) {
        if (columnUnrestricted.value) {
            return columns
        }
        return filterPermittedColumns(columns, columnCodes.value)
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
    }
}

