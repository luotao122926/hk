import { ApiDataSourceParamSource, DataType } from './common-enums';
import { request } from './request';
import { getAllCommonApiOptions, getCommonApiOptions } from './common-option-api';
export const COLUMN_DATA_TYPE_OPTIONS = [
    { value: DataType.STRING, label: '字符串' },
    { value: DataType.NUMBER, label: '数字' },
    { value: DataType.ENUM, label: '枚举' },
    { value: DataType.ARRAY, label: '静态数组' },
    { value: DataType.API, label: '接口' },
    { value: DataType.BOOLEAN, label: '布尔值' },
    { value: DataType.DATE, label: '日期' },
    { value: DataType.DATA_INTERVAL, label: '时间区间' },
    { value: DataType.DATETIME, label: '日期时间' }
];
export const API_DATA_SOURCE_PARAM_OPTIONS = [
    { value: ApiDataSourceParamSource.FIXED, label: '固定值' },
    { value: ApiDataSourceParamSource.QUERY_FIELD, label: '查询字段' },
    { value: ApiDataSourceParamSource.FORM_FIELD, label: '表单字段' },
    { value: ApiDataSourceParamSource.CONTEXT, label: '页面上下文' },
    { value: ApiDataSourceParamSource.ROUTE, label: '路由字段' }
];
function queryString(query) {
    const params = new URLSearchParams();
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value));
        }
    });
    const value = params.toString();
    return value ? `?${value}` : '';
}
export function listPages(query) {
    return request({ path: `/system/page/list${queryString(query)}`, method: 'GET' });
}
export async function listPageOptions(query = {}, pageNum = 1) {
    const page = await getCommonApiOptions('/system/page/options', pageNum, query);
    return {
        data: page.rows.map(option => ({
            pageId: option.value,
            pageName: option.label,
            parentId: option.parentId,
            orderNum: option.orderNum,
            path: ''
        })), hasMore: page.hasMore, pageNum: page.pageNum, pageSize: page.pageSize
    };
}
/**
 * 查询页面下拉的完整选项集合，供页面管理表单在缺少筛选条件时加载全部页面。
 */
export async function listAllPageOptions(query = {}) {
    const response = await request({
        path: `/system/page/optionselect${queryString(query)}`,
        method: 'GET'
    });
    return {
        data: (response.data || []).map(option => ({
            pageId: option.value,
            pageName: option.label,
            parentId: option.parentId,
            orderNum: option.orderNum,
            path: ''
        }))
    };
}
export function getPage(pageId, systemId) {
    return request({
        path: `/system/page/getInfo/${pageId}${queryString({ systemId })}`,
        method: 'GET'
    });
}
export function createPage(data) {
    return request({ path: '/system/page/add', method: 'POST', body: JSON.stringify(data) });
}
export function updatePage(data) {
    return request({ path: '/system/page/edit', method: 'PUT', body: JSON.stringify(data) });
}
export function copyPage(pageId, data) {
    return request({
        path: `/system/page/copy/${pageId}`,
        method: 'POST',
        body: JSON.stringify(data)
    });
}
export function deletePage(ids) {
    return request({ path: `/system/page/remove/${Array.isArray(ids) ? ids.join(',') : ids}`, method: 'DELETE' });
}
export function listBtns(query) {
    return request({ path: `/system/btn/list${queryString(query)}`, method: 'GET' });
}
export async function listBtnOptions() {
    const options = await getAllCommonApiOptions('/system/btn/options', {}, true);
    return { data: options.map(option => ({ btnId: option.value, btnName: option.label })) };
}
export function getBtn(btnId) {
    return request({ path: `/system/btn/getInfo/${btnId}`, method: 'GET' });
}
export function createBtn(data) {
    return request({ path: '/system/btn/add', method: 'POST', body: JSON.stringify(data) });
}
export function updateBtn(data) {
    return request({ path: '/system/btn/edit', method: 'PUT', body: JSON.stringify(data) });
}
export function deleteBtn(ids) {
    return request({ path: `/system/btn/remove/${Array.isArray(ids) ? ids.join(',') : ids}`, method: 'DELETE' });
}
export function listColumns(query) {
    return request({ path: `/system/column/list${queryString(query)}`, method: 'GET' });
}
export async function listColumnOptions(pageNum = 1) {
    const page = await getCommonApiOptions('/system/column/options', pageNum);
    return {
        data: page.rows.map(option => ({
            columnId: option.value,
            pageId: option.pageId,
            parentId: option.parentId,
            columnCode: option.columnCode || '',
            columnName: option.columnName || option.label,
            dataType: DataType.STRING
        })), hasMore: page.hasMore, pageNum: page.pageNum, pageSize: page.pageSize
    };
}
export function getColumn(columnId) {
    return request({ path: `/system/column/getInfo/${columnId}`, method: 'GET' });
}
export function createColumn(data) {
    return request({ path: '/system/column/add', method: 'POST', body: JSON.stringify(data) });
}
export function updateColumn(data) {
    return request({ path: '/system/column/edit', method: 'PUT', body: JSON.stringify(data) });
}
export function deleteColumn(ids) {
    return request({
        path: `/system/column/remove/${Array.isArray(ids) ? ids.join(',') : ids}`,
        method: 'DELETE'
    });
}
