import { queryRequest, request } from './request';
export function listJobGroups(query = { pageNum: 1, pageSize: 10 }) {
    return queryRequest(`/job/jobgroup/list`, { ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
}
export function saveJobGroup(payload) {
    return request({
        path: `/job/jobgroup/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function deleteJobGroup(id) {
    return request({ path: `/job/jobgroup/delete?ids%5B%5D=${id}`, method: 'POST' });
}
export function listJobs(query) {
    return queryRequest(`/job/jobinfo/list`, { ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
}
export function saveJob(payload) {
    return request({
        path: `/job/jobinfo/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function operateJob(action, id) {
    return request({ path: `/job/jobinfo/${action}?ids%5B%5D=${id}`, method: 'POST' });
}
export function triggerJob(id, executorParam = '', addressList = '') {
    return request({
        path: `/job/jobinfo/trigger?id=${id}&executorParam=${encodeURIComponent(executorParam)}&addressList=${encodeURIComponent(addressList)}`,
        method: 'POST'
    });
}
export function listJobLogs(query) {
    return queryRequest(`/job/joblog/list`, { ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
}
export function killJobLog(id) {
    return request({ path: `/job/joblog/logKill?id=${id}`, method: 'POST' });
}
export function clearJobLogs(jobGroup, jobId, type) {
    return request({
        path: `/job/joblog/clearLog?jobGroup=${jobGroup}&jobId=${jobId}&type=${type}`,
        method: 'POST'
    });
}
export function getJobLogContent(logId, fromLineNum = 0) {
    return request({ path: `/job/joblog/logDetailCat?logId=${logId}&fromLineNum=${fromLineNum}` });
}
