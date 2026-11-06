import {queryRequest, request} from './request'

export interface HolidayRuleRow {
    id?: number
    orgId: number | null
    orgCode: string
    orgName: string
    holidayRule: string
    isHolidayFlag: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyHolidayRule(): HolidayRuleRow {
    return {
        orgId: null,
        orgCode: '',
        orgName: '',
        holidayRule: '',
        isHolidayFlag: 'N',
        status: '0',
        remark: ''
    }
}

export function listHolidayRules(query: Record<string, unknown>) {
    return queryRequest<{ rows: HolidayRuleRow[]; total: number }>(`/basic-data/holidayRule/list`, query, {showError: false})
}

export function getHolidayRule(id: number) {
    return request<{ data: HolidayRuleRow | null }>({path: `/basic-data/holidayRule/getInfo/${id}`, showError: false})
}

export function saveHolidayRule(row: HolidayRuleRow) {
    return request({
        path: `/basic-data/holidayRule/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteHolidayRule(id: number) {
    return request({path: `/basic-data/holidayRule/remove/${id}`, method: 'DELETE', showError: false})
}
