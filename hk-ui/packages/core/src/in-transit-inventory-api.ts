import {request} from './request'

export interface InTransitInventoryRow {
    id?: number
    planUnitId: number | null
    itemId?: number | null
    itemCode: string
    itemName: string
    planLocationId?: number | null
    planLocationCode: string
    planLocationName: string
    docType: string
    docNo: string
    receiptQty?: number | string | null
    expectedDate?: string | null
    receiptStatus: string
    status: string
    createBy: string
    createTime?: string | null
    updateBy: string
    updateTime?: string | null
    remark: string
}

export function createEmptyInTransitInventory(): InTransitInventoryRow {
    return {
        planUnitId: null,
        itemCode: "",
        itemName: "",
        planLocationCode: "",
        planLocationName: "",
        docType: "PURCHASE",
        docNo: "",
        receiptStatus: "",
        status: "0",
        createBy: "",
        updateBy: "",
        remark: ""
    }
}

export function listInTransitInventories(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: InTransitInventoryRow[]; total: number }>({
        path: `/basic-data/inTransitInventory/list?${params.toString()}`, showError: false
    })
}

export function getInTransitInventory(id: number) {
    return request<{ data: InTransitInventoryRow | null }>({
        path: `/basic-data/inTransitInventory/getInfo/${id}`, showError: false
    })
}

export function saveInTransitInventory(row: InTransitInventoryRow) {
    return request({
        path: `/basic-data/inTransitInventory/${row.id ? 'edit' : 'add'}`,
        method: row.id ? 'PUT' : 'POST', body: JSON.stringify(row), showError: false
    })
}

export function deleteInTransitInventory(id: number) {
    return request({path: `/basic-data/inTransitInventory/remove/${id}`, method: 'DELETE', showError: false})
}




