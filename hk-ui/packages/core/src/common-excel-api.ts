import {downloadFile, request} from './request'

export type ExcelServiceName = 'system' | 'basic-data' | 'demand'
export type ExcelExportScope = 'CURRENT' | 'ALL'

export interface ExcelImportResult {
    businessType?: string
    totalCount?: number
    successCount?: number
    errorCount?: number
    errorLog?: string
    message?: string
}

export interface ExcelImportResponse {
    code: number
    msg?: string
    data?: ExcelImportResult
}

function commonPath(serviceName: ExcelServiceName, action: string, businessType: string) {
    return `/${serviceName}/common/${action}/${encodeURIComponent(businessType)}`
}

export function exportCommonExcelData(
    serviceName: ExcelServiceName,
    businessType: string,
    query: object,
    filename: string,
    scope: ExcelExportScope
) {
    return downloadFile(
        commonPath(serviceName, 'export', businessType),
        {...query, exportScope: scope},
        filename,
        {includePagination: scope === 'CURRENT'}
    )
}

export function exportCommonExcelTemplate(
    serviceName: ExcelServiceName,
    businessType: string,
    filename: string
) {
    return downloadFile(commonPath(serviceName, 'exportTemplate', businessType), {}, filename)
}

export function importCommonExcelData(
    serviceName: ExcelServiceName,
    businessType: string,
    file: File,
    updateSupport = false
) {
    const body = new FormData()
    body.append('file', file)
    body.append('updateSupport', String(updateSupport))
    return request<ExcelImportResponse>({
        path: commonPath(serviceName, 'import/data', businessType),
        method: 'POST',
        body
    })
}
