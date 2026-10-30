import {request} from './request'

export interface DemandRow {
    id?: number
    demandRowId?: string | null
    planUnitId: number | null
    demandVersion?: string | null
    demandStartDate: string | null
    demandEndDate: string | null
    demandQty: number | null
    customerRef?: string | null
    priority?: number | null
    status: string
    createBy?: string | null
    createTime?: string | null
    updateBy?: string | null
    updateTime?: string | null
    remark?: string | null
}

export function createEmptyDemand(): DemandRow {
    return {
        demandRowId: "",
        planUnitId: null,
        demandVersion: "",
        demandStartDate: null,
        demandEndDate: null,
        demandQty: null,
        customerRef: "",
        priority: null,
        status: "0",
        createBy: "",
        createTime: null,
        updateBy: "",
        updateTime: null,
        remark: ""
    }
}

export function listDemands(query: Record<string, unknown>) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return request<{ rows: DemandRow[]; total: number }>({
        path: `/basic-data/demand/list?${params.toString()}`, showError: false
    })
}

export function getDemand(id: number) {
    return request<{ data: DemandRow | null }>({path: `/basic-data/demand/getInfo/${id}`, showError: false})
}

export function saveDemand(row: DemandRow) {
    return request({
        path: `/basic-data/demand/${row.id ? 'edit' : 'add'}`, method: row.id ? 'PUT' : 'POST',
        body: JSON.stringify(row), showError: false
    })
}

export function deleteDemand(id: number) {
    return request({path: `/basic-data/demand/remove/${id}`, method: 'DELETE', showError: false})
}
