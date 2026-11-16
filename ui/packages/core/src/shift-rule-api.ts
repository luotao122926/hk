import {queryRequest, request} from './request'

export interface ShiftRuleRow {
    id?: number
    shiftCode: string
    shiftName: string
    startDate: string | null
    endDate: string | null
    shiftHoursPerDay: number | string | null
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyShiftRule(): ShiftRuleRow {
    return {
        shiftCode: '',
        shiftName: '',
        startDate: null,
        endDate: null,
        shiftHoursPerDay: null,
        status: '0',
        remark: ''
    }
}

export function listShiftRules(query: Record<string, unknown>) {
    return queryRequest<{ rows: ShiftRuleRow[]; total: number }>(`/basic-data/shiftRule/list`, query, {showError: false})
}

export function getShiftRule(id: number) {
    return request<{ data: ShiftRuleRow | null }>({path: `/basic-data/shiftRule/getInfo/${id}`, showError: false})
}

export function saveShiftRule(row: ShiftRuleRow) {
    return request({
        path: `/basic-data/shiftRule/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteShiftRule(id: number) {
    return request({path: `/basic-data/shiftRule/remove/${id}`, method: 'DELETE', showError: false})
}
