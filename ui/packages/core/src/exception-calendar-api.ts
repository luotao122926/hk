import {queryRequest, request} from './request'

export interface ExceptionCalendarRow {
    id?: number
    ruleCode: string
    ruleName: string
    objectType: string
    objectId: number | null
    objectCode: string
    objectName: string
    recurrenceType: string
    specificDate: string | null
    weekDay: number | null
    monthDay: number | null
    effectiveFrom: string | null
    effectiveTo: string | null
    timeRanges: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyExceptionCalendar(): ExceptionCalendarRow {
    return {
        ruleCode: '', ruleName: '', objectType: 'RESOURCE', objectId: null,
        objectCode: '', objectName: '', recurrenceType: 'ONCE', specificDate: null,
        weekDay: null, monthDay: null, effectiveFrom: null, effectiveTo: null, timeRanges: '',
        status: '0',
        remark: ''
    }
}

export function listExceptionCalendars(query: Record<string, unknown>) {
    return queryRequest<{ rows: ExceptionCalendarRow[]; total: number }>(`/basic-data/exceptionCalendar/list`, query, {showError: false})
}

export function getExceptionCalendar(id: number) {
    return request<{ data: ExceptionCalendarRow | null }>({path: `/basic-data/exceptionCalendar/getInfo/${id}`, showError: false})
}

export function saveExceptionCalendar(row: ExceptionCalendarRow) {
    return request({
        path: `/basic-data/exceptionCalendar/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteExceptionCalendar(id: number) {
    return request({path: `/basic-data/exceptionCalendar/remove/${id}`, method: 'DELETE', showError: false})
}
