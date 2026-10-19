import {request} from './request'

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

function buildProductionLineQuery(query: ProductionLineQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listProductionLines(query: ProductionLineQuery) {
    const queryString = buildProductionLineQuery(query)
    return request<ProductionLineListResponse>({
        path: `/basic-data/productionLine/list${queryString ? `?${queryString}` : ''}`
    })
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
