import {queryRequest, request} from './request'

export interface ShiftGroupCalendarInstanceRow {
    id?: number
    calDate: string | null
    effectiveAvailableHours: number | string | null
    shiftRuleId: number | null
    shiftRuleCode: string
    shiftRuleName: string
    generatedAt: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyShiftGroupCalendarInstance(): ShiftGroupCalendarInstanceRow {
    return {
        calDate: null,
        effectiveAvailableHours: null,
        shiftRuleId: null,
        shiftRuleCode: '',
        shiftRuleName: '',
        generatedAt: '',
        status: '0',
        remark: ''
    }
}

export function listShiftGroupCalendarInstances(query: Record<string, unknown>) {
    return queryRequest<{ rows: ShiftGroupCalendarInstanceRow[]; total: number }>(`/basic-data/shiftGroupCalendarInstance/list`, query, {showError: false})
}

export function getShiftGroupCalendarInstance(id: number) {
    return request<{ data: ShiftGroupCalendarInstanceRow | null }>({path: `/basic-data/shiftGroupCalendarInstance/getInfo/${id}`, showError: false})
}

export function saveShiftGroupCalendarInstance(row: ShiftGroupCalendarInstanceRow) {
    return request({
        path: `/basic-data/shiftGroupCalendarInstance/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteShiftGroupCalendarInstance(id: number) {
    return request({path: `/basic-data/shiftGroupCalendarInstance/remove/${id}`, method: 'DELETE', showError: false})
}
