import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取资源名称与编码选项，选项值为资源编码。 */
export function listResourceLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/resource/labelValueOptions', pageNum)
}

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
    return queryRequest<{ rows: ResourceRow[]; total: number }>(`/basic-data/resource/list`, query, {showError: false})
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
