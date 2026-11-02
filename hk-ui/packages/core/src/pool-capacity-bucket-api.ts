import {request} from './request'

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
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{
        rows: PoolCapacityBucketRow[];
        total: number
    }>({path: `/basic-data/poolCapacityBucket/list?${params.toString()}`, showError: false})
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
