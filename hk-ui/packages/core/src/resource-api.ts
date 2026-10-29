import {request} from './request'

export interface ResourceRow {
    id?: number
    resourceCode: string
    resourceName: string
    resourceType?: string | null
    poolId?: number
    poolCode?: string | null
    poolName?: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyResource(): ResourceRow {
    return {resourceCode: '', resourceName: '', resourceType: null, poolCode: '', status: '0', remark: ''}
}

export function listResources(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: ResourceRow[]; total: number }>({
        path: `/basic-data/resource/list?${params.toString()}`, showError: false
    })
}

export function getResource(id: number) {
    return request<{ data: ResourceRow | null }>({
        path: `/basic-data/resource/getInfo/${id}`, showError: false
    })
}

export function saveResource(row: ResourceRow) {
    return request({
        path: `/basic-data/resource/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteResource(id: number) {
    return request({path: `/basic-data/resource/remove/${id}`, method: 'DELETE', showError: false})
}
