import {computed, type ComputedRef, inject} from 'vue'
import {SYSTEM_PAGE_ACCESS_KEY} from '../../../shared/systemPageRuntime'
import type {SystemPageAccessState} from '../../../system/src/composables/systemPageAccess'

export interface WorkflowTableColumn {
    code: string
    label: string
}

/**
 * 将工作流列表的表头与当前页面 sys_column 权限绑定。
 *
 * 页面只声明后端对象中的字段编码，是否可以展示由宿主加载的页面权限决定；
 * 这样系统平台和业务平台复用同一份列权限上下文，不在具体页面读取缓存或用户信息。
 */
export function useWorkflowTableColumns(definitions: WorkflowTableColumn[]) {
    const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY) as ComputedRef<SystemPageAccessState> | undefined

    const visibleColumns = computed(() => {
        const access = pageAccess?.value
        if (!access?.loaded) {
            return []
        }
        if (access.unrestricted) {
            return definitions
        }
        const allowed = new Set(access.columnCodes.map(String))
        return definitions.filter(column => allowed.has(column.code))
    })

    const permittedColumnCodes = computed(() =>
        pageAccess?.value.unrestricted
            ? definitions.map(column => column.code)
            : pageAccess?.value.columnCodes || []
    )

    function hasColumn(code: string) {
        return visibleColumns.value.some(column => column.code === code)
    }

    return {pageAccess, visibleColumns, permittedColumnCodes, hasColumn}
}
