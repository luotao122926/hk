import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取池产能桶选项，选项值为时桶标识。 */
export function listPoolCapacityBucketLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<number>('/basic-data/poolCapacityBucket/labelValueOptions', pageNum)
}

export interface PoolCapacityBucketRow {
    id?: number
    poolId?: number | null
    poolCode: string
    poolName: string
    bucketStartDate: string | null
    bucketGranularity: string
    availableHours: number | string | null
    sourceType: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyPoolCapacityBucket(): PoolCapacityBucketRow {
    return {
        poolCode: '',
        poolName: '',
        bucketStartDate: null,
        bucketGranularity: 'DAY',
        availableHours: null,
        sourceType: '',
        status: '0',
        remark: ''
    }
}

export function listPoolCapacityBuckets(query: Record<string, unknown>) {
    return queryRequest<{
        rows: PoolCapacityBucketRow[];
        total: number
    }>(`/basic-data/poolCapacityBucket/list`, query, {showError: false})
}

export function getPoolCapacityBucket(id: number) {
    return request<{ data: PoolCapacityBucketRow | null }>({
        path: `/basic-data/poolCapacityBucket/getInfo/${id}`,
        showError: false
    })
}

export function savePoolCapacityBucket(row: PoolCapacityBucketRow) {
    return request({
        path: `/basic-data/poolCapacityBucket/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row),
        showError: false
    })
}

export function deletePoolCapacityBucket(id: number) {
    return request({path: `/basic-data/poolCapacityBucket/remove/${id}`, method: 'DELETE', showError: false})
}
