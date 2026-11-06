import {queryRequest, request} from './request'

export interface PoolItemMatrixRow {
    id?: number
    poolId?: number | null
    poolCode: string
    poolName: string
    itemId?: number | null
    itemCode: string
    itemName: string
    stdHoursPerUnit: number | string | null
    setupTime: number | string | null
    yieldRate: number | string | null
    changeoverCost: number | string | null
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyPoolItemMatrix(): PoolItemMatrixRow {
    return {
        poolCode: '',
        poolName: '',
        itemCode: '',
        itemName: '',
        stdHoursPerUnit: null,
        setupTime: null,
        yieldRate: null,
        changeoverCost: null,
        status: '0',
        remark: ''
    }
}

export function listPoolItemMatrices(query: Record<string, unknown>) {
    return queryRequest<{
        rows: PoolItemMatrixRow[];
        total: number
    }>(`/basic-data/poolItemMatrix/list`, query, {showError: false})
}

export function getPoolItemMatrix(id: number) {
    return request<{ data: PoolItemMatrixRow | null }>({
        path: `/basic-data/poolItemMatrix/getInfo/${id}`,
        showError: false
    })
}

export function savePoolItemMatrix(row: PoolItemMatrixRow) {
    return request({
        path: `/basic-data/poolItemMatrix/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row),
        showError: false
    })
}

export function deletePoolItemMatrix(id: number) {
    return request({path: `/basic-data/poolItemMatrix/remove/${id}`, method: 'DELETE', showError: false})
}
