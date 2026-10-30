import {request} from './request'

export interface ExceptionCalendarRow {
    id?: number
    resourceId: number | null
    resourceCode: string
    resourceName: string
    rule: string
    maintenanceHours: number | string | null
    sourceType: string
    status: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function createEmptyExceptionCalendar(): ExceptionCalendarRow {
    return {
        resourceId: null,
        resourceCode: '',
        resourceName: '',
        rule: '',
        maintenanceHours: null,
        sourceType: 'STANDARD_MAINTENANCE',
        status: '0',
        remark: ''
    }
}

export function listExceptionCalendars(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: ExceptionCalendarRow[]; total: number }>({
        path: `/basic-data/exceptionCalendar/list?${params.toString()}`, showError: false
    })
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
