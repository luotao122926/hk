import {request} from './request'

export interface InventoryBalanceRow {
    id?: number
    planUnitId: number | null
    itemId?: number | null
    itemCode: string
    itemName: string
    planLocationId?: number | null
    planLocationCode: string
    planLocationName: string
    warehouseId?: number | null
    warehouseCode: string
    warehouseName: string
    orgId?: number | null
    orgCode: string
    orgName: string
    lotNo: string
    shelfLifeUntil?: string | null
    onHandQty?: number | string | null
    allocatedQty?: number | string | null
    inventoryType: string
    inventoryUpperLimit?: number | string | null
    status: string
    createBy: string
    createTime?: string | null
    updateBy: string
    updateTime?: string | null
    remark: string
}

export function createEmptyInventoryBalance(): InventoryBalanceRow {
    return {
        planUnitId: null,
        itemCode: "",
        itemName: "",
        planLocationCode: "",
        planLocationName: "",
        warehouseCode: "",
        warehouseName: "",
        orgCode: "",
        orgName: "",
        lotNo: "",
        inventoryType: "",
        status: "0",
        createBy: "",
        updateBy: "",
        remark: ""
    }
}

export function listInventoryBalances(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: InventoryBalanceRow[]; total: number }>({
        path: `/basic-data/inventoryBalance/list?${params.toString()}`, showError: false
    })
}

export function getInventoryBalance(id: number) {
    return request<{ data: InventoryBalanceRow | null }>({
        path: `/basic-data/inventoryBalance/getInfo/${id}`, showError: false
    })
}

export function saveInventoryBalance(row: InventoryBalanceRow) {
    return request({
        path: `/basic-data/inventoryBalance/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteInventoryBalance(id: number) {
    return request({path: `/basic-data/inventoryBalance/remove/${id}`, method: 'DELETE', showError: false})
}




