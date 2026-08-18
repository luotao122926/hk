import {request} from './request'

export interface OrganizationRow {
    id?: number
    orgCode: string
    orgName: string
    parentId: number
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface OrganizationQuery {
    pageNum: number
    pageSize: number
    orgCode: string
    orgName: string
    status: string
}

interface OrganizationListResponse {
    code: number
    msg: string
    rows: OrganizationRow[]
    total: number
}

interface OrganizationDetailResponse {
    code: number
    msg: string
    data: OrganizationRow
}

interface OrganizationOptionsResponse {
    code: number
    msg: string
    data: OrganizationRow[]
}

function buildOrganizationQuery(query: OrganizationQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== '' && value !== undefined && value !== null) params.set(key, String(value))
    })
    return params.toString()
}

export function listOrganizations(query: OrganizationQuery) {
    const queryString = buildOrganizationQuery(query)
    return request<OrganizationListResponse>({
        path: `/item/organization/list${queryString ? `?${queryString}` : ''}`
    })
}

export function listOrganizationOptions() {
    return request<OrganizationOptionsResponse>({path: '/item/organization/options'})
}

export function getOrganization(id: string | number) {
    return request<OrganizationDetailResponse>({path: `/item/organization/${id}`})
}

export function createOrganization(payload: OrganizationRow) {
    return request<void>({path: '/item/organization', method: 'POST', body: JSON.stringify(payload)})
}

export function updateOrganization(payload: OrganizationRow) {
    return request<void>({path: '/item/organization', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteOrganization(id: string | number) {
    return request<void>({path: `/item/organization/${id}`, method: 'DELETE'})
}
