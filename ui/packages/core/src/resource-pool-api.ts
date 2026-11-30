import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'
import type {ResourceRow} from './resource-api'

/** 分页获取资源池名称与编码选项，选项值为资源池编码。 */
export function listResourcePoolLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/resourcePool/labelValueOptions', pageNum)
}

export interface ResourcePoolRow {
    resourceList?: ResourceRow[]
    id?: number
    poolCode: string
    poolName: string
    poolType?: string | null
    planLocationId?: number
    planLocationCode?: string | null
    planLocationName?: string
    criticalResourceFlag: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyResourcePool(): ResourcePoolRow {
    return {
        poolCode: '',
        poolName: '',
        poolType: null,
        planLocationCode: '',
        criticalResourceFlag: '否',
        status: '0',
        remark: ''
    }
}

export function listResourcePools(query: Record<string, unknown>) {
    return queryRequest<{ rows: ResourcePoolRow[]; total: number }>(`/basic-data/resourcePool/list`, query, {showError: false})
}

export function getResourcePool(id: number) {
    return request<{ data: ResourcePoolRow | null }>({
        path: `/basic-data/resourcePool/getInfo/${id}`, showError: false
    })
}

export function saveResourcePool(row: ResourcePoolRow) {
    return request({
        path: `/basic-data/resourcePool/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteResourcePool(id: number) {
    return request({path: `/basic-data/resourcePool/remove/${id}`, method: 'DELETE', showError: false})
}
