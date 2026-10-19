import {request} from './request'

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

function buildWarehouseQuery(query: WarehouseQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listWarehouses(query: WarehouseQuery) {
    const queryString = buildWarehouseQuery(query)
    return request<WarehouseListResponse>({
        path: `/basic-data/warehouse/list${queryString ? `?${queryString}` : ''}`
    })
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
