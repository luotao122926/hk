import {request} from './request'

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
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: ItemWarehouseRow[]; total: number }>({
        path: `/basic-data/itemWarehouse/list?${params.toString()}`, showError: false
    })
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
