import {runtimeEnv} from '@hk/config/runtime'
import {request} from './request'
import type {
    ApprovalRuleDescriptor,
    WorkflowApplicationDetail,
    WorkflowApplicationListItem,
    WorkflowBusinessDefinition,
    WorkflowFormFieldCapabilities,
    WorkflowFormVersion,
    WorkflowId,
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

export const listWorkflowDefinitions = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowBusinessDefinition>>({path: `${root}/business-definition/list?${queryString(query)}`})
export const createWorkflowDefinition = (body: Partial<WorkflowBusinessDefinition>) =>
    request<AjaxResult<unknown>>({path: `${root}/business-definition`, method: 'POST', body: JSON.stringify(body)})
export const updateWorkflowDefinition = (body: Partial<WorkflowBusinessDefinition>) =>
    request<AjaxResult<unknown>>({path: `${root}/business-definition`, method: 'PUT', body: JSON.stringify(body)})
export const changeWorkflowDefinitionStatus = (row: WorkflowBusinessDefinition, status: string) =>
    request<AjaxResult<unknown>>({path: `${root}/business-definition/${row.id}/status?status=${status}&version=${row.version}`, method: 'PUT'})
export const listWorkflowFormVersions = (definitionId?: WorkflowId, definitionCode?: string) => {
    const query = definitionCode
        ? `definitionCode=${encodeURIComponent(definitionCode)}`
        : `definitionId=${definitionId ?? ''}`
    return request<AjaxResult<WorkflowFormVersion[]>>({path: `${root}/form/versions?${query}`})
}
export const listPublishedWorkflowFormVersions = (definitionCode: string) =>
    request<AjaxResult<WorkflowFormVersion[]>>({
        path: `${root}/form/published-versions?${queryString({definitionCode})}`
    })
export const getWorkflowFormVersion = (id: WorkflowId) =>
    request<AjaxResult<WorkflowFormVersion>>({path: `${root}/form/versions/${id}`})
export const getWorkflowFormFieldCapabilities = () =>
    request<AjaxResult<WorkflowFormFieldCapabilities>>({path: `${root}/form/field-capabilities`})
export const saveWorkflowFormDraft = (body: Record<string, unknown>) =>
    request<AjaxResult<WorkflowFormVersion>>({path: `${root}/form/draft`, method: 'POST', body: JSON.stringify(body)})
export const publishWorkflowForm = (body: Record<string, unknown>) =>
    request<AjaxResult<WorkflowFormVersion>>({path: `${root}/form/publish`, method: 'POST', body: JSON.stringify(body)})
export const listWorkflowForms = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowFormVersion>>({path: `${root}/form/list?${queryString(query)}`})

export const listWorkflowProcessVersions = (definitionId?: WorkflowId, definitionCode?: string) =>
    request<AjaxResult<WorkflowProcessVersion[]>>({path: `${root}/process-design/versions?${queryString(definitionCode ? {definitionCode} : {definitionId})}`})
export const listWorkflowProcesses = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowProcessVersion>>({path: `${root}/process-design/list?${queryString(query)}`})
export const listPublishedWorkflowProcessVersions = () =>
    request<AjaxResult<WorkflowProcessVersion[]>>({path: `${root}/process-design/published`})
export const saveWorkflowProcessDraft = (body: Record<string, unknown>) =>
    request<AjaxResult<WorkflowProcessVersion>>({path: `${root}/process-design/draft`, method: 'POST', body: JSON.stringify(body)})
export const listApprovalRules = () =>
    request<AjaxResult<ApprovalRuleDescriptor[]>>({path: `${root}/process-design/approval-rules`})
export const publishWorkflowDesign = (body: Record<string, unknown>) =>
    request<AjaxResult<unknown>>({path: `${root}/process-design/publish`, method: 'POST', body: JSON.stringify(body)})

export const listMyWorkflowApplications = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowApplicationListItem>>({path: `${root}/application/my/list?${queryString(query)}`})
export const submitWorkflowApplication = (body: Record<string, unknown>) =>
    request<AjaxResult<{applicationId: string; processInstanceId: string; status: string; idempotentHit: boolean}>>({
        path: `${root}/application/submit`, method: 'POST', body: JSON.stringify(body)
    })
export const getWorkflowApplicationDetail = (applicationId: string, taskId?: string) =>
    request<AjaxResult<WorkflowApplicationDetail>>({path: `${root}/application/${applicationId}/detail${taskId ? `?${queryString({taskId})}` : ''}`})
export const listWorkflowTasks = (type: 'todo' | 'done', query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowTaskListItem>>({path: `${root}/task/${type}?${queryString(query)}`})
export const executeWorkflowTaskAction = (body: Record<string, unknown>) =>
    request<AjaxResult<unknown>>({path: `${root}/task/action`, method: 'POST', body: JSON.stringify(body)})
export const listWorkflowOutbox = (query: Record<string, unknown> = {}) =>
    request<TableResult<WorkflowOutboxEvent>>({path: `${root}/outbox/list?${queryString(query)}`})
export const retryWorkflowOutbox = (id: number) =>
    request<AjaxResult<unknown>>({path: `${root}/outbox/${id}/retry`, method: 'PUT'})
