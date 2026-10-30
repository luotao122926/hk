import {request} from './request'

export interface SalesOrderRow {
    id?: number
    orderLineId?: string | null
    customerId?: number | null
    customerCode: string | null
    customerName?: string | null
    planUnitId: number | null
    orderQty: number | null
    deliveryDate: string | null
    priority?: number | null
    acceptEarlyFlag?: boolean | null
    earlyToleranceDays?: number | null
    lateToleranceDays?: number | null
    delayCostRate?: number | null
    customerOrderNo?: string | null
    status: string
    createBy?: string | null
    createTime?: string | null
    updateBy?: string | null
    updateTime?: string | null
    remark?: string | null
}

export function createEmptySalesOrder(): SalesOrderRow {
    return {
        orderLineId: "",
        customerId: null,
        customerCode: "",
        customerName: "",
        planUnitId: null,
        orderQty: null,
        deliveryDate: null,
        priority: null,
        acceptEarlyFlag: false,
        earlyToleranceDays: null,
        lateToleranceDays: null,
        delayCostRate: null,
        customerOrderNo: "",
        status: "0",
        createBy: "",
        createTime: null,
        updateBy: "",
        updateTime: null,
        remark: ""
    }
}

export function listSalesOrders(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: SalesOrderRow[]; total: number }>({
        path: `/basic-data/salesOrder/list?${params.toString()}`, showError: false
    })
}

export function getSalesOrder(id: number) {
    return request<{ data: SalesOrderRow | null }>({path: `/basic-data/salesOrder/getInfo/${id}`, showError: false})
}

export function saveSalesOrder(row: SalesOrderRow) {
    return request({
        path: `/basic-data/salesOrder/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteSalesOrder(id: number) {
    return request({path: `/basic-data/salesOrder/remove/${id}`, method: 'DELETE', showError: false})
}
