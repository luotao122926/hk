import { runtimeEnv } from '@hk/config/runtime';
import { queryRequest, request } from './request';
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
export const listWorkflowDefinitions = (query = {}) => queryRequest(`${root}/business-definition/list`, query);
export const createWorkflowDefinition = (body) => request({ path: `${root}/business-definition`, method: 'POST', body: JSON.stringify(body) });
export const updateWorkflowDefinition = (body) => request({ path: `${root}/business-definition`, method: 'PUT', body: JSON.stringify(body) });
export const changeWorkflowDefinitionStatus = (row, status) => request({
    path: `${root}/business-definition/${row.id}/status?status=${status}&version=${row.version}`,
    method: 'PUT'
});
export const listWorkflowProcessVersions = (definitionId, definitionCode) => request({ path: `${root}/process-design/versions?${queryString(definitionCode ? { definitionCode } : { definitionId })}` });
export const listWorkflowProcesses = (query = {}) => queryRequest(`${root}/process-design/list`, query);
export const listPublishedWorkflowProcessVersions = () => request({ path: `${root}/process-design/published` });
export const saveWorkflowProcessDraft = (body) => request({
    path: `${root}/process-design/draft`,
    method: 'POST',
    body: JSON.stringify(body)
});
export const listApprovalRules = () => request({ path: `${root}/process-design/approval-rules` });
export function getWorkflowDataFields(service, businessType) {
    const prefix = service.replace(/^\/+|\/+$/g, '');
    if (!/^[a-z][a-z0-9-]*$/.test(prefix)) {
        throw new Error('请选择有效的业务扩展服务');
    }
    return request({
        path: `/${prefix}/workflow/fields/${encodeURIComponent(businessType)}`
    });
}
export const publishWorkflowDesign = (body) => request({ path: `${root}/process-design/publish`, method: 'POST', body: JSON.stringify(body) });
export const listMyWorkflowApplications = (query = {}) => queryRequest(`${root}/application/my/list`, query);
export const getWorkflowApplicationDetail = (applicationId, taskId) => request({ path: `${root}/application/${applicationId}/detail${taskId ? `?${queryString({ taskId })}` : ''}` });
export const listWorkflowTasks = (type, query = {}) => queryRequest(`${root}/task/${type}`, query);
export const executeWorkflowTaskAction = (body) => request({ path: `${root}/task/action`, method: 'POST', body: JSON.stringify(body) });
export const listWorkflowOutbox = (query = {}) => queryRequest(`${root}/outbox/list`, query);
export const retryWorkflowOutbox = (id) => request({ path: `${root}/outbox/${id}/retry`, method: 'PUT' });
