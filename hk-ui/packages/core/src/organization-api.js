import { request } from './request';
function buildOrganizationQuery(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listOrganizations(query) {
    const queryString = buildOrganizationQuery(query);
    return request({
        path: `/basic-data/organization/list${queryString ? `?${queryString}` : ''}`
    });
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
