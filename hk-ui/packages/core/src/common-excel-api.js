import { downloadFile, request } from './request';
function commonPath(serviceName, action, businessType) {
    return `/${serviceName}/common/${action}/${encodeURIComponent(businessType)}`;
}
export function exportCommonExcelData(serviceName, businessType, query, filename, scope) {
    return downloadFile(commonPath(serviceName, 'export', businessType), { ...query, exportScope: scope }, filename, { includePagination: scope === 'CURRENT' });
}
export function exportCommonExcelTemplate(serviceName, businessType, filename) {
    return downloadFile(commonPath(serviceName, 'exportTemplate', businessType), {}, filename);
}
export function importCommonExcelData(serviceName, businessType, file, updateSupport = false) {
    const body = new FormData();
    body.append('file', file);
    body.append('updateSupport', String(updateSupport));
    return request({
        path: commonPath(serviceName, 'import/data', businessType),
        method: 'POST',
        body
    });
}
