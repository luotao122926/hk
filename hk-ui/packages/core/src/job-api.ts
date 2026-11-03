import {queryRequest, request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface JobGroupRow {
    id?: number
    appname: string
    name: string
    addressType: number
    addressList?: string
    accessToken?: string
    updateTime?: string
}

export interface JobInfoRow extends SystemAuditFields {
    id?: number
    jobGroup: number
    name: string
    author: string
    alarmEmail?: string
    scheduleType: string
    scheduleConf: string
    misfireStrategy: string
    executorRouteStrategy: string
    executorHandler: string
    executorParam?: string
    executorBlockStrategy: string
    executorTimeout: number
    executorFailRetryCount: number
    glueType: string
    childJobId?: string
    triggerStatus: number
    triggerLastTime?: number
    triggerNextTime?: number
    createTime?: string
    remark?: string
}

export interface JobLogRow {
    id: number
    jobGroup: number
    jobId: number
    executorAddress?: string
    executorHandler?: string
    executorParam?: string
    triggerTime?: string
    triggerCode: number
    triggerMsg?: string
    handleTime?: string
    handleCode: number
    handleMsg?: string
}

export interface JobListQuery {
    pageNum: number
    pageSize: number
    jobGroup?: number | string
    triggerStatus?: number | string
    name?: string
    executorHandler?: string
    author?: string

    [key: string]: unknown
}

export interface JobLogQuery {
    pageNum: number
    pageSize: number
    jobGroup?: number | string
    jobId?: number | string
    logStatus?: number | string
    filterTime?: string

    [key: string]: unknown
}

export interface JobGroupListQuery {
    pageNum: number
    pageSize: number
    appname?: string
    name?: string
    addressType?: number | string
    addressList?: string

    [key: string]: unknown
}

interface ListResponse<T> {
    code: number;
    msg: string;
    rows: T[];
    total: number
}

interface DataResponse<T> {
    code: number;
    msg: string;
    data: T
}

export function listJobGroups(query: JobGroupListQuery = {pageNum: 1, pageSize: 10}) {
    return queryRequest<ListResponse<JobGroupRow>>(`/job/jobgroup/list`, {...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
}

export function saveJobGroup(payload: JobGroupRow) {
    return request<DataResponse<unknown>>({
        path: `/job/jobgroup/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function deleteJobGroup(id: number) {
    return request<DataResponse<unknown>>({path: `/job/jobgroup/delete?ids%5B%5D=${id}`, method: 'POST'})
}

export function listJobs(query: JobListQuery) {
    return queryRequest<ListResponse<JobInfoRow>>(`/job/jobinfo/list`, {...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
}

export function saveJob(payload: JobInfoRow) {
    return request<DataResponse<unknown>>({
        path: `/job/jobinfo/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function operateJob(action: 'start' | 'stop' | 'delete', id: number) {
    return request<DataResponse<unknown>>({path: `/job/jobinfo/${action}?ids%5B%5D=${id}`, method: 'POST'})
}

export function triggerJob(id: number, executorParam = '', addressList = '') {
    return request<DataResponse<unknown>>({
        path: `/job/jobinfo/trigger?id=${id}&executorParam=${encodeURIComponent(executorParam)}&addressList=${encodeURIComponent(addressList)}`,
        method: 'POST'
    })
}

export function listJobLogs(query: JobLogQuery) {
    return queryRequest<ListResponse<JobLogRow>>(`/job/joblog/list`, {...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
}

export function killJobLog(id: number) {
    return request<DataResponse<unknown>>({path: `/job/joblog/logKill?id=${id}`, method: 'POST'})
}

export function clearJobLogs(jobGroup: number, jobId: number, type: number) {
    return request<DataResponse<unknown>>({
        path: `/job/joblog/clearLog?jobGroup=${jobGroup}&jobId=${jobId}&type=${type}`,
        method: 'POST'
    })
}

export function getJobLogContent(logId: number, fromLineNum = 0) {
    return request<DataResponse<{
        logContent?: string;
        fromLineNum: number;
        toLineNum: number;
        end?: boolean
    }>>({path: `/job/joblog/logDetailCat?logId=${logId}&fromLineNum=${fromLineNum}`})
}
