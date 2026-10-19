import { request } from './request';
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listDepts(query) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/dept/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function getDeptTreeSelect(query = {}) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/dept/treeselect${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
}
export function listDeptExcludeChild(deptId) {
    return request({
        path: `/system/dept/excludeChild/${deptId}`,
        method: 'GET'
    });
}
export function getDept(deptId) {
    return request({
        path: `/system/dept/getInfo/${deptId}`,
        method: 'GET'
    });
}
export function createDept(payload) {
    return request({
        path: '/system/dept/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateDept(payload) {
    return request({
        path: '/system/dept/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function updateDeptSort(payload) {
    return request({
        path: '/system/dept/updateSort',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteDept(deptId) {
    return request({
        path: `/system/dept/remove/${deptId}`,
        method: 'DELETE'
    });
}
