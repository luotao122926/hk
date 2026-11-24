import {queryRequest, request} from './request'

export interface ResourceCalendarInstanceRow {
    id?: number
    calDate: string | null
    effectiveAvailableHours: number | string | null
    objectType: string
    objectId: number | null
    objectCode: string
    objectName: string
    generatedAt: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyResourceCalendarInstance(): ResourceCalendarInstanceRow {
    return {
        calDate: null,
        effectiveAvailableHours: null,
        objectType: 'RESOURCE_POOL',
        objectId: null,
        objectCode: '',
        objectName: '',
        generatedAt: '',
        status: '0',
        remark: ''
    }
}

export function listResourceCalendarInstances(query: Record<string, unknown>) {
    return queryRequest<{ rows: ResourceCalendarInstanceRow[]; total: number }>(`/basic-data/resourceCalendarInstance/list`, query, {showError: false})
}

export function getResourceCalendarInstance(id: number) {
    return request<{ data: ResourceCalendarInstanceRow | null }>({path: `/basic-data/resourceCalendarInstance/getInfo/${id}`, showError: false})
}

export function saveResourceCalendarInstance(row: ResourceCalendarInstanceRow) {
    return request({
        path: `/basic-data/resourceCalendarInstance/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteResourceCalendarInstance(id: number) {
    return request({path: `/basic-data/resourceCalendarInstance/remove/${id}`, method: 'DELETE', showError: false})
}

export function refreshAllResourceCalendarInstances() {
    return request<{data: boolean; msg: string}>({path: '/basic-data/resourceCalendarInstance/refreshAll', method: 'POST', showError: false})
}
