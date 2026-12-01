import { queryRequest, request } from './request';
export function listOrganizations(query) {
    return queryRequest(`/basic-data/organization/list`, query);
}
export function listOrganizationOptions() {
    return request({ path: '/basic-data/organization/options' });
}
export function getOrganization(id) {
    return request({ path: `/basic-data/organization/getInfo/${id}` });
}
export function createOrganization(payload) {
    return request({ path: '/basic-data/organization/add', method: 'POST', body: JSON.stringify(payload) });
}
export function updateOrganization(payload) {
    return request({ path: '/basic-data/organization/edit', method: 'PUT', body: JSON.stringify(payload) });
}
export function deleteOrganization(id) {
    return request({ path: `/basic-data/organization/remove/${id}`, method: 'DELETE' });
}

export function listOrganizationsByType(orgType) {
    return request({path: '/basic-data/organization/listByType?orgType=' + encodeURIComponent(orgType)});
}
