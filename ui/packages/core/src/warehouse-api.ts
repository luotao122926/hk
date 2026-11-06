import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取仓库名称与编码选项，选项值为仓库编码。 */
export function listWarehouseLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/warehouse/labelValueOptions', pageNum)
}

export interface WarehouseRow {
    id?: number
    warehouseCode: string
    warehouseName: string
    orgId?: number
    orgCode: string
    orgName: string
    warehouseAddress?: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface WarehouseQuery {
    pageNum: number
    pageSize: number
    warehouseCode: string
    warehouseName: string
    orgName: string
    status: string
}

interface WarehouseListResponse {
    code: number
    msg: string
    rows: WarehouseRow[]
    total: number
}

interface WarehouseDetailResponse {
    code: number
    msg: string
    data: WarehouseRow
}

export function listWarehouses(query: WarehouseQuery) {
    return queryRequest<WarehouseListResponse>(`/basic-data/warehouse/list`, query)
}

export function getWarehouse(id: string | number) {
    return request<WarehouseDetailResponse>({path: `/basic-data/warehouse/getInfo/${id}`})
}

export function createWarehouse(payload: WarehouseRow) {
    return request<void>({path: '/basic-data/warehouse/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateWarehouse(payload: WarehouseRow) {
    return request<void>({path: '/basic-data/warehouse/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteWarehouse(id: string | number) {
    return request<void>({path: `/basic-data/warehouse/remove/${id}`, method: 'DELETE'})
}
