import {request} from './request'

export interface EquipmentRow {
    id?: number
    equipmentCode: string
    equipmentName: string
    arrivalTime: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface EquipmentQuery {
    pageNum: number
    pageSize: number
    equipmentCode: string
    equipmentName: string
    status: string
}

interface EquipmentListResponse {
    code: number
    msg: string
    rows: EquipmentRow[]
    total: number
}

interface EquipmentDetailResponse {
    code: number
    msg: string
    data: EquipmentRow
}

function buildQuery(query: EquipmentQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listEquipments(query: EquipmentQuery) {
    const queryString = buildQuery(query)
    return request<EquipmentListResponse>({path: `/basic-data/equipment/list${queryString ? `?${queryString}` : ''}`})
}

export function getEquipment(id: string | number) {
    return request<EquipmentDetailResponse>({path: `/basic-data/equipment/getInfo/${id}`})
}

export function createEquipment(payload: EquipmentRow) {
    return request<void>({path: '/basic-data/equipment/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateEquipment(payload: EquipmentRow) {
    return request<void>({path: '/basic-data/equipment/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteEquipment(id: string | number) {
    return request<void>({path: `/basic-data/equipment/remove/${id}`, method: 'DELETE'})
}
