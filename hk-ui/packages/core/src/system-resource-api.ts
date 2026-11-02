import {ApiDataSourceParamSource, DataType} from './common-enums'
import {request} from './request'
import type {SystemAuditFields} from './system-api-model'
import {getAllCommonApiOptions, getCommonApiOptions, type LabelValue} from './common-option-api'

export interface PageRow extends SystemAuditFields {
    pageId?: string | number
    systemId?: string | number
    menuId?: string | number
    parentId?: string | number
    pageName: string
    orderNum?: number
    path: string
    component?: string
    query?: string
    routeName?: string
    isFrame?: number | string
    isCache?: number | string
    visible?: string
    status?: string
    icon?: string
    remark?: string
    createTime?: string
}

export interface PageCopyPayload {
    sourceSystemId: string | number
    targetSystemId: string | number
    targetMenuId: string | number
}

export interface BtnRow extends SystemAuditFields {
    btnId?: string | number
    pageId?: string | number
    btnName: string
    orderNum?: number
    status?: string
    remark?: string
    createTime?: string
}

export const COLUMN_DATA_TYPE_OPTIONS: Array<{ value: DataType; label: string }> = [
    {value: DataType.STRING, label: '字符串'},
    {value: DataType.NUMBER, label: '数字'},
    {value: DataType.ENUM, label: '枚举'},
    {value: DataType.ARRAY, label: '静态数组'},
    {value: DataType.API, label: '接口'},
    {value: DataType.BOOLEAN, label: '布尔值'},
    {value: DataType.DATE, label: '日期'},
    {value: DataType.DATA_INTERVAL, label: '时间区间'},
    {value: DataType.DATETIME, label: '日期时间'}
]

export type ColumnDataType = `${DataType}`

export const API_DATA_SOURCE_PARAM_OPTIONS: Array<{ value: ApiDataSourceParamSource; label: string }> = [
    {value: ApiDataSourceParamSource.FIXED, label: '固定值'},
    {value: ApiDataSourceParamSource.QUERY_FIELD, label: '查询字段'},
    {value: ApiDataSourceParamSource.FORM_FIELD, label: '表单字段'},
    {value: ApiDataSourceParamSource.CONTEXT, label: '页面上下文'},
    {value: ApiDataSourceParamSource.ROUTE, label: '路由字段'}
]

export interface ApiDataSourceParam {
    name: string
    source: `${ApiDataSourceParamSource}`
    sourceField?: string
    value?: string | number | boolean
    required?: boolean
}

export interface ColumnRow extends SystemAuditFields {
    columnId?: string | number
    pageId?: string | number
    parentId?: string | number
    columnCode: string
    columnName: string
    dataType: ColumnDataType
    dataSource?: string
    dataSourceParams?: string
    orderNum?: number
    status?: string
    remark?: string
    createTime?: string
}

export interface ResourceListResponse<T> {
    rows: T[];
    total: number
}

export interface DataResponse<T> {
    data?: T
}

interface PageOption extends LabelValue {
    parentId?: string | number
    orderNum?: number
}

interface ColumnOption extends LabelValue {
    pageId?: string | number
    parentId?: string | number
    columnCode?: string
    columnName?: string
}

function queryString(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    const value = params.toString()
    return value ? `?${value}` : ''
}

export function listPages(query: Record<string, unknown>) {
    return request<ResourceListResponse<PageRow>>({path: `/system/page/list${queryString(query)}`, method: 'GET'})
}

export async function listPageOptions(query: Record<string, unknown> = {}, pageNum = 1) {
    const page = await getCommonApiOptions<string | number, PageOption>('/system/page/options', pageNum, query)
    return {
        data: page.rows.map(option => ({
            pageId: option.value,
            pageName: option.label,
            parentId: option.parentId,
            orderNum: option.orderNum,
            path: ''
        })), hasMore: page.hasMore, pageNum: page.pageNum, pageSize: page.pageSize
    }
}

/**
 * 查询页面下拉的完整选项集合，供页面管理表单在缺少筛选条件时加载全部页面。
 */
export async function listAllPageOptions(query: Record<string, unknown> = {}) {
    const response = await request<{ data?: PageOption[] }>({
        path: `/system/page/optionselect${queryString(query)}`,
        method: 'GET'
    })
    return {
        data: (response.data || []).map(option => ({
            pageId: option.value,
            pageName: option.label,
            parentId: option.parentId,
            orderNum: option.orderNum,
            path: ''
        }))
    }
}

export function getPage(pageId: string | number, systemId?: string | number) {
    return request<DataResponse<PageRow>>({
        path: `/system/page/getInfo/${pageId}${queryString({systemId})}`,
        method: 'GET'
    })
}

export function createPage(data: PageRow) {
    return request<unknown>({path: '/system/page/add', method: 'POST', body: JSON.stringify(data)})
}

export function updatePage(data: PageRow) {
    return request<unknown>({path: '/system/page/edit', method: 'PUT', body: JSON.stringify(data)})
}

export function copyPage(pageId: string | number, data: PageCopyPayload) {
    return request<unknown>({
        path: `/system/page/copy/${pageId}`,
        method: 'POST',
        body: JSON.stringify(data)
    })
}

export function deletePage(ids: string | number | Array<string | number>) {
    return request<unknown>({path: `/system/page/remove/${Array.isArray(ids) ? ids.join(',') : ids}`, method: 'DELETE'})
}

export function listBtns(query: Record<string, unknown>) {
    return request<ResourceListResponse<BtnRow>>({path: `/system/btn/list${queryString(query)}`, method: 'GET'})
}

export async function listBtnOptions() {
    const options = await getAllCommonApiOptions('/system/btn/options', {}, true)
    return {data: options.map(option => ({btnId: option.value, btnName: option.label}))}
}

export function getBtn(btnId: string | number) {
    return request<DataResponse<BtnRow>>({path: `/system/btn/getInfo/${btnId}`, method: 'GET'})
}

export function createBtn(data: BtnRow) {
    return request<unknown>({path: '/system/btn/add', method: 'POST', body: JSON.stringify(data)})
}

export function updateBtn(data: BtnRow) {
    return request<unknown>({path: '/system/btn/edit', method: 'PUT', body: JSON.stringify(data)})
}

export function deleteBtn(ids: string | number | Array<string | number>) {
    return request<unknown>({path: `/system/btn/remove/${Array.isArray(ids) ? ids.join(',') : ids}`, method: 'DELETE'})
}

export function listColumns(query: Record<string, unknown>) {
    return request<ResourceListResponse<ColumnRow>>({path: `/system/column/list${queryString(query)}`, method: 'GET'})
}

export async function listColumnOptions(pageNum = 1) {
    const page = await getCommonApiOptions<string | number, ColumnOption>('/system/column/options', pageNum)
    return {
        data: page.rows.map(option => ({
            columnId: option.value,
            pageId: option.pageId,
            parentId: option.parentId,
            columnCode: option.columnCode || '',
            columnName: option.columnName || option.label,
            dataType: DataType.STRING as ColumnDataType
        })), hasMore: page.hasMore, pageNum: page.pageNum, pageSize: page.pageSize
    }
}

export function getColumn(columnId: string | number) {
    return request<DataResponse<ColumnRow>>({path: `/system/column/getInfo/${columnId}`, method: 'GET'})
}

export function createColumn(data: ColumnRow) {
    return request<unknown>({path: '/system/column/add', method: 'POST', body: JSON.stringify(data)})
}

export function updateColumn(data: ColumnRow) {
    return request<unknown>({path: '/system/column/edit', method: 'PUT', body: JSON.stringify(data)})
}

export function deleteColumn(ids: string | number | Array<string | number>) {
    return request<unknown>({
        path: `/system/column/remove/${Array.isArray(ids) ? ids.join(',') : ids}`,
        method: 'DELETE'
    })
}
