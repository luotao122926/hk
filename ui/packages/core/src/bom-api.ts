import {queryRequest, request} from './request'

export interface BomRow {
    id?: number
    materialCode: string
    materialName: string
    parentMaterialCode: string
    parentMaterialName: string
    quantity?: number
    version: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface BomQuery {
    pageNum: number
    pageSize: number
    materialCode: string
    materialName: string
    parentMaterialCode: string
    parentMaterialName: string
    version: string
    status: string
}

interface BomListResponse {
    code: number
    msg: string
    rows: BomRow[]
    total: number
}

interface BomDetailResponse {
    code: number
    msg: string
    data: BomRow
}

export function listBoms(query: BomQuery) {
    return queryRequest<BomListResponse>(`/basic-data/bom/list`, query)
}

export function getBom(id: string | number) {
    return request<BomDetailResponse>({path: `/basic-data/bom/getInfo/${id}`})
}

export function createBom(payload: BomRow) {
    return request<void>({path: '/basic-data/bom/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateBom(payload: BomRow) {
    return request<void>({path: '/basic-data/bom/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteBom(id: string | number) {
    return request<void>({path: `/basic-data/bom/remove/${id}`, method: 'DELETE'})
}
