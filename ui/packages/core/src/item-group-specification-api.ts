import {queryRequest, request} from './request'

export interface ItemGroupSpecificationRow {
    id?: number
    itemGroupId?: number
    itemGroupCode: string
    itemGroupName: string
    specification: string
    specificationData: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface ItemGroupSpecificationQuery {
    pageNum: number
    pageSize: number
    itemGroupCode: string
    itemGroupName: string
    specification: string
    status: string
}

interface ItemGroupSpecificationListResponse {
    code: number
    msg: string
    rows: ItemGroupSpecificationRow[]
    total: number
}

interface ItemGroupSpecificationDetailResponse {
    code: number
    msg: string
    data: ItemGroupSpecificationRow
}

export function listItemGroupSpecifications(query: ItemGroupSpecificationQuery) {
    return queryRequest<ItemGroupSpecificationListResponse>(`/basic-data/itemGroupSpecification/list`, query)
}

export function getItemGroupSpecification(id: string | number) {
    return request<ItemGroupSpecificationDetailResponse>({path: `/basic-data/itemGroupSpecification/getInfo/${id}`})
}

export function createItemGroupSpecification(payload: ItemGroupSpecificationRow) {
    return request<void>({
        path: '/basic-data/itemGroupSpecification/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateItemGroupSpecification(payload: ItemGroupSpecificationRow) {
    return request<void>({
        path: '/basic-data/itemGroupSpecification/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteItemGroupSpecification(id: string | number) {
    return request<void>({path: `/basic-data/itemGroupSpecification/remove/${id}`, method: 'DELETE'})
}
