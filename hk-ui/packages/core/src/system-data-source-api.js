import { queryRequest, request } from './request';
import { getAllCommonApiOptions } from './common-option-api';
export function listDataSourceConfigs(query) {
    return queryRequest(`/system/dataSourceConfig/list`, query);
}
export async function listDataSourceConfigOptions() {
    const options = await getAllCommonApiOptions('/system/dataSourceConfig/options', {}, true);
    return {
        data: options.map(option => ({
            id: option.value,
            dataSourceKey: String(option.value),
            url: '',
            username: '',
            driverClassName: '',
            status: '0'
        }))
    };
}
export function getDataSourceConfig(id) {
    return request({
        path: `/system/dataSourceConfig/getInfo/${id}`,
        method: 'GET'
    });
}
export function createDataSourceConfig(payload) {
    return request({
        path: '/system/dataSourceConfig/add',
        method: 'POST',
        body: JSON.stringify(payload)
    });
}
export function updateDataSourceConfig(payload) {
    return request({
        path: '/system/dataSourceConfig/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    });
}
export function deleteDataSourceConfig(id) {
    return request({
        path: `/system/dataSourceConfig/remove/${id}`,
        method: 'DELETE'
    });
}
