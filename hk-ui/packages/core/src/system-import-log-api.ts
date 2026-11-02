import {request} from './request'

export interface ImportLogRow {
    id: number | string
    businessType?: string
    totalCount?: number
    successCount?: number
    errorCount?: number
    errorLog?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export interface ImportLogListQuery extends Record<string, unknown> {
    pageNum: number
    pageSize: number
    businessType?: string
    totalCount?: number | string
    successCount?: number | string
    errorCount?: number | string
    errorLog?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
    remark?: string
}

export function listImportLogs(query: ImportLogListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return request<{rows: ImportLogRow[], total: number}>({
        path: `/system/importLog/list?${params.toString()}`,
        method: 'GET'
    })
}
