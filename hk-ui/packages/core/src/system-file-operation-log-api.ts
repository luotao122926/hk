import {request} from './request'

export interface FileOperationLogListQuery {
    pageNum?: number
    pageSize?: number
    businessType?: string
    operationType?: string
    status?: string
    storageType?: string
}

export interface FileOperationLogRow {
    fileLogId?: number | string
    businessType?: string
    operationType?: string
    status?: string
    storageType?: string
    downloadType?: string
    fileName?: string
    fileKey?: string
    fileSize?: number
    totalCount?: number
    successCount?: number
    errorCount?: number
    errorMessage?: string
    costTime?: number
    operName?: string
    createBy?: string
    createTime?: string
    updateTime?: string
    remark?: string
}

export interface FileOperationLogListResponse {
    total: number
    rows: FileOperationLogRow[]
}

function queryString(query: FileOperationLogListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listFileOperationLogs(query: FileOperationLogListQuery) {
    const search = queryString(query)
    return request<FileOperationLogListResponse>({
        path: `/system/fileOperationLog/list${search ? `?${search}` : ''}`,
        method: 'GET'
    })
}
