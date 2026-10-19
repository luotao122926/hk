import type {ComputedRef, InjectionKey} from 'vue'
import type {PermissionColumn} from '@hk/core'

export interface SystemPageAccessState {
    columns: PermissionColumn[]
    columnCodes: string[]
    loaded: boolean
    unrestricted: boolean
    showAssociationColumnsInTable: boolean
    associationColumnCodes: string[]
}

export const SYSTEM_PAGE_ACCESS_KEY: InjectionKey<ComputedRef<SystemPageAccessState>> = Symbol('system-page-access')
