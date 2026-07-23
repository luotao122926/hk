import {computed, ref} from 'vue'
import {
    filterPermittedColumns,
    getCachedPermissionResource,
    getPermissionResource,
    resolvePageDisplayPermission,
} from './system-permission-api'
import {getPermissionContext, type PermissionContext, setPermissionContext} from './storage'

export function usePagePermissions(initialContext?: PermissionContext) {
    const context = ref<PermissionContext>(initialContext || getPermissionContext())
    const buttonIds = ref<Array<string | number>>([])
    const columnCodes = ref<string[]>([])
    const loading = ref(false)

    const ready = computed(() => context.value.systemId != null
        && context.value.menuId != null && context.value.pageId != null)

    async function load(nextContext?: PermissionContext) {
        if (nextContext) context.value = nextContext
        if (!ready.value) {
            buttonIds.value = []
            columnCodes.value = []
            return
        }
        loading.value = true
        try {
            const completeContext = context.value as Required<PermissionContext>
            setPermissionContext(completeContext)
            const resource = getCachedPermissionResource() || (await getPermissionResource()).data
            const pagePermission = resolvePageDisplayPermission(resource, completeContext)
            buttonIds.value = pagePermission.buttonIds
            columnCodes.value = pagePermission.columnCodes
        } finally {
            loading.value = false
        }
    }

    function canShowButton(buttonId: string | number) {
        return buttonIds.value.some((id) => String(id) === String(buttonId))
    }

    function visibleColumns<T extends { key?: string; prop?: string; field?: string }>(columns: T[]) {
        return filterPermittedColumns(columns, columnCodes.value)
    }

    return {context, buttonIds, columnCodes, loading, ready, load, canShowButton, visibleColumns}
}
