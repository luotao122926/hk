import {request} from './request'

export interface PlanLocationRow {
    id?: number
    planLocationCode: string
    locationName: string
    locationType?: string | null
    orgId?: number
    orgCode?: string | null
    orgName?: string
    enabledFlag: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyPlanLocation(): PlanLocationRow {
    return {planLocationCode: '', locationName: '', locationType: null, orgCode: '', enabledFlag: '是', status: '0', remark: ''}
}

export function listPlanLocations(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{rows: PlanLocationRow[]; total: number}>({
        path: `/basic-data/planLocation/list?${params.toString()}`, showError: false
    })
}

export function getPlanLocation(id: number) {
    return request<{data: PlanLocationRow | null}>({
        path: `/basic-data/planLocation/getInfo/${id}`, showError: false
    })
}

export function savePlanLocation(row: PlanLocationRow) {
    return request({
        path: `/basic-data/planLocation/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deletePlanLocation(id: number) {
    return request({path: `/basic-data/planLocation/remove/${id}`, method: 'DELETE', showError: false})
}

