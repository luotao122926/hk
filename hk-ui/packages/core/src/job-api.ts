import {request} from './request'

export interface JobGroupRow {
    id?: number
    appname: string
    name: string
    addressType: number
    addressList?: string
    accessToken?: string
    updateTime?: string
}

export interface JobInfoRow {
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

function queryString(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

function formBody(payload: Record<string, unknown>) {
    const body = new URLSearchParams()
    Object.entries(payload).forEach(([key, value]) => {
        if (value !== undefined && value !== null) {
            body.set(key, String(value))
        }
    })
    return body
}

export function listJobGroups(query: JobGroupListQuery = {pageNum: 1, pageSize: 10}) {
    const params = queryString({...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
    return request<ListResponse<JobGroupRow>>({path: `/job/jobgroup/list?${params}`})
}

export function saveJobGroup(payload: JobGroupRow) {
    return request<DataResponse<unknown>>({
        path: `/job/jobgroup/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: formBody(payload as unknown as Record<string, unknown>),
        headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'}
    })
}

export function deleteJobGroup(id: number) {
    return request<DataResponse<unknown>>({path: `/job/jobgroup/delete?ids%5B%5D=${id}`, method: 'POST'})
}

export function listJobs(query: JobListQuery) {
    const params = queryString({...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
    return request<ListResponse<JobInfoRow>>({path: `/job/jobinfo/list?${params}`})
}

export function saveJob(payload: JobInfoRow) {
    return request<DataResponse<unknown>>({
        path: `/job/jobinfo/${payload.id ? 'update' : 'insert'}`,
        method: 'POST',
        body: formBody(payload as unknown as Record<string, unknown>),
        headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'}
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
    const params = queryString({...query, offset: (query.pageNum - 1) * query.pageSize, pagesize: query.pageSize})
    return request<ListResponse<JobLogRow>>({path: `/job/joblog/list?${params}`})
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
