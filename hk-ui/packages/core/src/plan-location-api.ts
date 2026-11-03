import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取计划地点名称与编码选项，选项值为地点编码。 */
export function listPlanLocationLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/planLocation/labelValueOptions', pageNum)
}

export interface PlanLocationRow {
    id?: number
    planLocationCode: string
    locationName: string
    locationType?: string | null
    orgId?: number
    orgCode?: string | null
    orgName?: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyPlanLocation(): PlanLocationRow {
    return {planLocationCode: '', locationName: '', locationType: null, orgCode: '', status: '0', remark: ''}
}

export function listPlanLocations(query: Record<string, unknown>) {
    return queryRequest<{ rows: PlanLocationRow[]; total: number }>(`/basic-data/planLocation/list`, query, {showError: false})
}

export function getPlanLocation(id: number) {
    return request<{ data: PlanLocationRow | null }>({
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

