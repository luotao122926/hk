import {queryRequest, request} from './request'

export interface ProductionLineRow {
    id?: number
    lineCode: string
    lineName: string
    orgId?: number
    orgCode: string
    orgName: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ProductionLineQuery {
    pageNum: number
    pageSize: number
    lineCode: string
    lineName: string
    orgName: string
    orgCode: string
    status: string
}

interface ProductionLineListResponse {
    code: number
    msg: string
    rows: ProductionLineRow[]
    total: number
}

interface ProductionLineDetailResponse {
    code: number
    msg: string
    data: ProductionLineRow
}

export function listProductionLines(query: ProductionLineQuery) {
    return queryRequest<ProductionLineListResponse>(`/basic-data/productionLine/list`, query)
}

export function getProductionLine(id: string | number) {
    return request<ProductionLineDetailResponse>({path: `/basic-data/productionLine/getInfo/${id}`})
}

export function createProductionLine(payload: ProductionLineRow) {
    return request<void>({path: '/basic-data/productionLine/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateProductionLine(payload: ProductionLineRow) {
    return request<void>({path: '/basic-data/productionLine/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteProductionLine(id: string | number) {
    return request<void>({path: `/basic-data/productionLine/remove/${id}`, method: 'DELETE'})
}
