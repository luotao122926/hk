import {queryRequest, request} from './request'
import {getCommonApiOptions} from './common-option-api'

/** 分页获取设备名称与编码选项，选项值为设备编码。 */
export function listEquipmentLabelValueOptions(pageNum = 1) {
    return getCommonApiOptions<string>('/basic-data/equipment/labelValueOptions', pageNum)
}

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

export function listEquipments(query: EquipmentQuery) {
    return queryRequest<EquipmentListResponse>(`/basic-data/equipment/list`, query)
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
