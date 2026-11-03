import { queryRequest } from './request';
export function listFileOperationLogs(query) {
    return queryRequest(`/system/fileOperationLog/list`, query);
}
