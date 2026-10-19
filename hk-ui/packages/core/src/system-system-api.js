import { request } from './request';
import { getAllCommonApiOptions } from './common-option-api';
function toQueryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    return params.toString();
}
export function listSystemModules(query = {}) {
    const queryString = toQueryString(query);
    return request({
        path: `/system/system/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    });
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
            systemId: option.value,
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
