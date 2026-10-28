import { request } from './request';
function queryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
function formBody(payload) {
    const body = new URLSearchParams();
    Object.entries(payload).forEach(([key, value]) => {
        if (value !== undefined && value !== null) {
            body.set(key, String(value));
        }
    });
    return body;
}
export function listJobGroups(query = { pageNum: 1, pageSize: 10 }) {
    const params = queryString({ ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
    return request({ path: `/job/jobgroup/list?${params}` });
}
export function saveJobGroup(payload) {
    return request({
        path: `/job/jobgroup/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: formBody(payload),
        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    });
}
export function deleteJobGroup(id) {
    return request({ path: `/job/jobgroup/delete?ids%5B%5D=${id}`, method: 'POST' });
}
export function listJobs(query) {
    const params = queryString({ ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
    return request({ path: `/job/jobinfo/list?${params}` });
}
export function saveJob(payload) {
    return request({
        path: `/job/jobinfo/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: formBody(payload),
        headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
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
    const params = queryString({ ...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize });
    return request({ path: `/job/joblog/list?${params}` });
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
