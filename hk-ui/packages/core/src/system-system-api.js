import { queryRequest, request } from './request';
import { getAllCommonApiOptions } from './common-option-api';
export function listSystemModules(query = {}) {
    return queryRequest(`/system/system/list`, query);
}
export function getSystemModule(systemId) {
    return request({
        path: `/system/system/getInfo/${systemId}`,
        method: 'GET'
    });
}
export function getSystemModuleMenus(systemId) {
    return request({
        path: `/system/system/menuList/${systemId}`,
        method: 'GET'
    });
}
export async function listSystemOptions() {
    const options = await getAllCommonApiOptions('/system/system/options', {}, true);
    return {
        data: options.map(option => ({
            id: option.value,
            systemCode: '',
            systemName: option.label,
            systemType: '0',
            orderNum: 0,
            status: '0'
        }))
    };
}
export function createSystemModule(payload) {
    return request({
        path: '/system/system/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateSystemModule(payload) {
    return request({
        path: '/system/system/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteSystemModule(systemId) {
    return request({
        path: `/system/system/remove/${systemId}`,
        method: 'DELETE'
    });
}
