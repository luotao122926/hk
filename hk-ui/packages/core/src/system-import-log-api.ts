import {queryRequest} from './request'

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
    return queryRequest<{rows: ImportLogRow[], total: number}>(`/system/importLog/list`, query)
}
