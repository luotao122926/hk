import {request} from './request'

export interface PlanParameterRow {
    id?: number
    planUnitRecordId?: number | null
    planUnitId: string
    lotSizeRule: string
    lotSizeBase?: number | string | null
    lotSizeMax?: number | string | null
    safetyStockLevel?: number | string | null
    safetyCoverageDays?: number | null
    frozenDays?: number | null
    slushyDays?: number | null
    planBucketGranularity: string
    inventoryTarget?: number | string | null
    holdingCostRate?: number | string | null
    maxInventory?: number | string | null
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyPlanParameter(): PlanParameterRow {
    return {planUnitId: '', lotSizeRule: 'LFL', planBucketGranularity: 'DAY', status: '0', remark: ''}
}

export function listPlanParameters(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{rows: PlanParameterRow[]; total: number}>({
        path: `/basic-data/planParameter/list?${params.toString()}`, showError: false
    })
}

export function getPlanParameter(id: number) {
    return request<{data: PlanParameterRow | null}>({
        path: `/basic-data/planParameter/getInfo/${id}`, showError: false
    })
}

export function savePlanParameter(row: PlanParameterRow) {
    return request({
        path: `/basic-data/planParameter/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deletePlanParameter(id: number) {
    return request({path: `/basic-data/planParameter/remove/${id}`, method: 'DELETE', showError: false})
}



