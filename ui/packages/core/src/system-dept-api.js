import { queryRequest, request } from './request';
export function listDepts(query) {
    return queryRequest(`/system/dept/list`, query);
}
export function getDeptTreeSelect(query = {}) {
    return queryRequest(`/system/dept/treeselect`, query);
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
