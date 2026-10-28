import {runtimeEnv} from '@hk/config/runtime';
import {request} from './request';

const root = runtimeEnv.prefixes.workflow;
const queryString = (values) => {
    const query = new URLSearchParams();
    Object.entries(values).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            query.set(key, String(value));
        }
    });
    return query.toString();
};
export const listWorkflowDefinitions = (query = {}) => request({path: `${root}/business-definition/list?${queryString(query)}`});
export const createWorkflowDefinition = (body) => request({
    path: `${root}/business-definition`,
    method: 'POST',
    body: JSON.stringify(body)
});
export const updateWorkflowDefinition = (body) => request({
    path: `${root}/business-definition`,
    method: 'PUT',
    body: JSON.stringify(body)
});
export const changeWorkflowDefinitionStatus = (row, status) => request({
    path: `${root}/business-definition/${row.id}/status?status=${status}&version=${row.version}`,
    method: 'PUT'
});
export const listWorkflowProcessVersions = (definitionId, definitionCode) => request({path: `${root}/process-design/versions?${queryString(definitionCode ? {definitionCode} : {definitionId})}`});
export const listWorkflowProcesses = (query = {}) => request({path: `${root}/process-design/list?${queryString(query)}`});
export const listPublishedWorkflowProcessVersions = () => request({path: `${root}/process-design/published`});
export const saveWorkflowProcessDraft = (body) => request({
    path: `${root}/process-design/draft`,
    method: 'POST',
    body: JSON.stringify(body)
});
export const listApprovalRules = () => request({path: `${root}/process-design/approval-rules`});

export function getWorkflowDataFields(service, businessType) {
    const prefix = service.replace(/^\/+|\/+$/g, '');
    if (!/^[a-z][a-z0-9-]*$/.test(prefix)) {
        throw new Error('请选择有效的业务扩展服务');
    }
    return request({
        path: `/${prefix}/workflow/fields/${encodeURIComponent(businessType)}`
    });
}

export const publishWorkflowDesign = (body) => request({
    path: `${root}/process-design/publish`,
    method: 'POST',
    body: JSON.stringify(body)
});
export const listMyWorkflowApplications = (query = {}) => request({path: `${root}/application/my/list?${queryString(query)}`});
export const getWorkflowApplicationDetail = (applicationId, taskId) => request({path: `${root}/application/${applicationId}/detail${taskId ? `?${queryString({taskId})}` : ''}`});
export const listWorkflowTasks = (type, query = {}) => request({path: `${root}/task/${type}?${queryString(query)}`});
export const executeWorkflowTaskAction = (body) => request({
    path: `${root}/task/action`,
    method: 'POST',
    body: JSON.stringify(body)
});
export const listWorkflowOutbox = (query = {}) => request({path: `${root}/outbox/list?${queryString(query)}`});
export const retryWorkflowOutbox = (id) => request({path: `${root}/outbox/${id}/retry`, method: 'PUT'});
