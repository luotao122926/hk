import {runtimeEnv} from '@hk/config/runtime'
import {request} from './request'
import type {
    ApprovalRuleDescriptor,
    WorkflowApplicationDetail,
    WorkflowApplicationListItem,
    WorkflowBusinessType,
    WorkflowFormFieldCapabilities,
    WorkflowFormVersion,
    WorkflowOutboxEvent,
    WorkflowProcessVersion,
    WorkflowTaskListItem
} from './workflow-model'

interface AjaxResult<T> { code: number; msg: string; data: T }
interface TableResult<T> { code: number; msg: string; rows: T[]; total: number }

const root = runtimeEnv.prefixes.workflow
const queryString = (values: Record<string, unknown>) => {
    const query = new URLSearchParams()
    Object.entries(values).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') query.set(key, String(value))
    })
    return query.toString()
}

export const listWorkflowBusinessTypes = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowBusinessType>>({path: `${root}/business-type/list?${queryString(query)}`})
export const createWorkflowBusinessType = (body: Partial<WorkflowBusinessType>) =>
    request<AjaxResult<unknown>>({path: `${root}/business-type`, method: 'POST', body: JSON.stringify(body)})
export const updateWorkflowBusinessType = (body: Partial<WorkflowBusinessType>) =>
    request<AjaxResult<unknown>>({path: `${root}/business-type`, method: 'PUT', body: JSON.stringify(body)})
export const changeWorkflowBusinessTypeStatus = (row: WorkflowBusinessType, status: string) =>
    request<AjaxResult<unknown>>({path: `${root}/business-type/${row.id}/status?status=${status}&version=${row.version}`, method: 'PUT'})
export const bindWorkflowBusinessTypeVersions = (row: WorkflowBusinessType, formVersionId: number, processVersionId: number) =>
    request<AjaxResult<unknown>>({
        path: `${root}/business-type/${row.id}/versions`,
        method: 'PUT',
        body: JSON.stringify({formVersionId, processVersionId, version: row.version})
    })

export const listWorkflowFormVersions = (businessType: string) =>
    request<AjaxResult<WorkflowFormVersion[]>>({path: `${root}/form/versions?businessType=${encodeURIComponent(businessType)}`})
export const getWorkflowFormFieldCapabilities = () =>
    request<AjaxResult<WorkflowFormFieldCapabilities>>({path: `${root}/form/field-capabilities`})
export const saveWorkflowFormDraft = (body: Record<string, unknown>) =>
    request<AjaxResult<WorkflowFormVersion>>({path: `${root}/form/draft`, method: 'POST', body: JSON.stringify(body)})

export const listWorkflowProcessVersions = (businessType: string) =>
    request<AjaxResult<WorkflowProcessVersion[]>>({path: `${root}/process-design/versions?businessType=${encodeURIComponent(businessType)}`})
export const saveWorkflowProcessDraft = (body: Record<string, unknown>) =>
    request<AjaxResult<WorkflowProcessVersion>>({path: `${root}/process-design/draft`, method: 'POST', body: JSON.stringify(body)})
export const listApprovalRules = () =>
    request<AjaxResult<ApprovalRuleDescriptor[]>>({path: `${root}/process-design/approval-rules`})
export const publishWorkflowDesign = (body: Record<string, unknown>) =>
    request<AjaxResult<unknown>>({path: `${root}/process-design/publish`, method: 'POST', body: JSON.stringify(body)})

export const listMyWorkflowApplications = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowApplicationListItem>>({path: `${root}/application/my/list?${queryString(query)}`})
export const getWorkflowApplicationDetail = (applicationId: string) =>
    request<AjaxResult<WorkflowApplicationDetail>>({path: `${root}/application/${applicationId}/detail`})
export const listWorkflowTasks = (type: 'todo' | 'done', query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowTaskListItem>>({path: `${root}/task/${type}?${queryString(query)}`})
export const executeWorkflowTaskAction = (body: Record<string, unknown>) =>
    request<AjaxResult<unknown>>({path: `${root}/task/action`, method: 'POST', body: JSON.stringify(body)})
export const listWorkflowOutbox = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowOutboxEvent>>({path: `${root}/outbox/list?${queryString(query)}`})
export const retryWorkflowOutbox = (id: number) =>
    request<AjaxResult<unknown>>({path: `${root}/outbox/${id}/retry`, method: 'PUT'})
