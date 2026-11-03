import {queryRequest, request} from './request'

export interface PlanUnitRow {
    id?: number
    itemId?: number | null
    itemCode: string
    itemName?: string
    planLocationId?: number | null
    planLocationCode: string
    planLocationName?: string
    growthRule: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyPlanUnit(): PlanUnitRow {
    return {itemCode: '', planLocationCode: '', growthRule: 'DEMAND', status: '0', remark: ''}
}

export function listPlanUnits(query: Record<string, unknown>) {
    return queryRequest<{ rows: PlanUnitRow[]; total: number }>(`/basic-data/planUnit/list`, query, {showError: false})
}

export function getPlanUnit(id: number) {
    return request<{ data: PlanUnitRow | null }>({
        path: `/basic-data/planUnit/getInfo/${id}`, showError: false
    })
}

export function savePlanUnit(row: PlanUnitRow) {
    return request({
        path: `/basic-data/planUnit/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deletePlanUnit(id: number) {
    return request({path: `/basic-data/planUnit/remove/${id}`, method: 'DELETE', showError: false})
}



