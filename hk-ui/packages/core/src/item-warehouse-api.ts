import {queryRequest, request} from './request'
import type {LabelValue} from './common-option-api'

/** 仓库编码对应的物料选项集合，选项值为物料编码。 */
export type WarehouseItemMap = Record<string, LabelValue<string>[]>

export type WarehouseItemMapQuery = Partial<Pick<ItemWarehouseRow,
    'id' | 'itemId' | 'itemCode' | 'itemName' | 'warehouseId' | 'warehouseCode' | 'warehouseName'
    | 'orgId' | 'orgCode' | 'orgName' | 'status'>>

/** 按关系条件获取完整仓库物料映射，空条件获取全部可访问关系。 */
export function getWarehouseItemMap(query: WarehouseItemMapQuery = {}) {
    return request<{data: WarehouseItemMap}>({
        path: '/basic-data/itemWarehouse/warehouseItemMap',
        method: 'POST', body: JSON.stringify(query)
    })
}

export interface ItemWarehouseRow {
    id?: number
    itemId?: number
    itemCode: string
    itemName?: string
    warehouseId?: number
    warehouseCode: string
    warehouseName?: string
    orgId?: number
    orgCode?: string
    orgName?: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export function createEmptyItemWarehouse(): ItemWarehouseRow {
    return {itemCode: '', warehouseCode: '', status: '0', remark: ''}
}

export function listItemWarehouses(query: Record<string, unknown>) {
    return queryRequest<{ rows: ItemWarehouseRow[]; total: number }>(`/basic-data/itemWarehouse/list`, query, {showError: false})
}

export function getItemWarehouse(id: number) {
    return request<{ data: ItemWarehouseRow | null }>({
        path: `/basic-data/itemWarehouse/getInfo/${id}`, showError: false
    })
}

export function saveItemWarehouse(row: ItemWarehouseRow) {
    return request({
        path: `/basic-data/itemWarehouse/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteItemWarehouse(id: number) {
    return request({path: `/basic-data/itemWarehouse/remove/${id}`, method: 'DELETE', showError: false})
}
