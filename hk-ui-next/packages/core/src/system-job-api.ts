import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface JobListQuery {
    pageNum?: number
    pageSize?: number
    jobName?: string
    jobGroup?: string
    status?: string
}

export interface JobRow extends SystemAuditFields {
    jobId?: string | number
    jobName: string
    jobGroup: string
    invokeTarget: string
    cronExpression: string
    misfirePolicy: string
    concurrent: string
    status: string
    createTime?: string
    remark?: string
}

export interface JobLogListQuery {
    pageNum?: number
    pageSize?: number
    jobName?: string
    jobGroup?: string
    status?: string
    beginTime?: string
    endTime?: string
}

export interface JobLogRow {
    jobLogId?: string | number
    jobName?: string
    jobGroup?: string
    invokeTarget?: string
    jobMessage?: string
    status?: string
    exceptionInfo?: string
    startTime?: string
    endTime?: string
    createTime?: string
}

interface ListResponse<T> {
    total: number
    rows: T[]
}

interface DetailResponse<T> {
    data?: T
}

function toQueryString(query: object) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listJobs(query: JobListQuery) {
    const queryString = toQueryString(query)
    return request<ListResponse<JobRow>>({
        path: `/job/job/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getJob(jobId: string | number) {
    return request<DetailResponse<JobRow>>({path: `/job/job/${jobId}`, method: 'GET'})
}

export function createJob(payload: JobRow) {
    return request<unknown>({path: '/job/job', method: 'POST', body: JSON.stringify(payload)})
}

export function updateJob(payload: JobRow) {
    return request<unknown>({path: '/job/job', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteJob(jobId: string | number) {
    return request<unknown>({path: `/job/job/${jobId}`, method: 'DELETE'})
}

export function changeJobStatus(jobId: string | number, status: string) {
    return request<unknown>({
        path: '/job/job/changeStatus',
        method: 'PUT',
        body: JSON.stringify({jobId, status})
    })
}

export function runJob(jobId: string | number, jobGroup: string) {
    return request<unknown>({
        path: '/job/job/run',
        method: 'PUT',
        body: JSON.stringify({jobId, jobGroup})
    })
}

export function listJobLogs(query: JobLogListQuery) {
    const queryString = toQueryString(query)
    return request<ListResponse<JobLogRow>>({
        path: `/job/job/log/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function deleteJobLog(jobLogId: string | number) {
    return request<unknown>({path: `/job/job/log/${jobLogId}`, method: 'DELETE'})
}

export function cleanJobLogs() {
    return request<unknown>({path: '/job/job/log/clean', method: 'DELETE'})
}
