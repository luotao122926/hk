import {request} from './request'

export interface WipInventoryRow {
    id?: number
    planUnitId: number | null
    itemId?: number | null
    itemCode: string
    itemName: string
    planLocationId?: number | null
    planLocationCode: string
    planLocationName: string
    wipQty?: number | string | null
    expectedCompletionDate?: string | null
    wipStatus: string
    sourceProdOrderNo: string
    status: string
    createBy: string
    createTime?: string | null
    updateBy: string
    updateTime?: string | null
    remark: string
}

export function createEmptyWipInventory(): WipInventoryRow {
    return {
        planUnitId: null,
        itemCode: "",
        itemName: "",
        planLocationCode: "",
        planLocationName: "",
        wipStatus: "RELEASED",
        sourceProdOrderNo: "",
        status: "0",
        createBy: "",
        updateBy: "",
        remark: ""
    }
}

export function listWipInventories(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: WipInventoryRow[]; total: number }>({
        path: `/basic-data/wipInventory/list?${params.toString()}`, showError: false
    })
}

export function getWipInventory(id: number) {
    return request<{ data: WipInventoryRow | null }>({
        path: `/basic-data/wipInventory/getInfo/${id}`, showError: false
    })
}

export function saveWipInventory(row: WipInventoryRow) {
    return request({
        path: `/basic-data/wipInventory/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteWipInventory(id: number) {
    return request({path: `/basic-data/wipInventory/remove/${id}`, method: 'DELETE', showError: false})
}




