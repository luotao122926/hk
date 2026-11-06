import {queryRequest} from './request'

export interface FileOperationLogListQuery {
    pageNum?: number
    pageSize?: number
    businessType?: string
    operationType?: string
    status?: string
    storageType?: string
}

export interface FileOperationLogRow {
    id?: number | string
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
    createBy?: string
    createTime?: string
    updateTime?: string
    remark?: string
}

export interface FileOperationLogListResponse {
    total: number
    rows: FileOperationLogRow[]
}

export function listFileOperationLogs(query: FileOperationLogListQuery) {
    return queryRequest<FileOperationLogListResponse>(`/system/fileOperationLog/list`, query)
}
