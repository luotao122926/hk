import { queryRequest, request } from './request';
export function listIntegrationApis(query) {
    return queryRequest(`/integration/integration/api/list`, query);
}
export function getIntegrationApi(id) {
    return request({
        path: `/integration/integration/api/getInfo/${id}`,
        method: 'GET'
    });
}
export function createIntegrationApi(payload) {
    return request({
        path: '/integration/integration/api/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateIntegrationApi(payload) {
    return request({
        path: '/integration/integration/api/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteIntegrationApi(id) {
    return request({
        path: `/integration/integration/api/remove/${id}`,
        method: 'DELETE'
    });
}
