import { queryRequest } from './request';
export function listImportLogs(query) {
    return queryRequest(`/system/importLog/list`, query);
}
