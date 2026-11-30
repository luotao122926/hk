import type {ResourcePoolRow, ResourceRow} from 'core'

export interface ResourceCalendarPoolNode {
    pool: ResourcePoolRow
    resources: ResourceRow[]
    expanded: boolean
    loading: boolean
    hasMore: boolean
    failed: boolean
}

export interface ResourceCalendarTarget {
    objectType: 'RESOURCE_POOL' | 'RESOURCE'
    objectId: number
    objectCode: string
    objectName: string
}
