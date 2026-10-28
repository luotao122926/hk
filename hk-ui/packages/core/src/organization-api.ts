import {request} from './request'

export interface OrganizationRow {
    id?: number
    orgCode: string
    orgName: string
    parentOrgCode?: string
    parent?: OrganizationRow
    orgLevel: number
    enabledFlag: string
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface OrganizationQuery {
    parentOrgCode?: string
    orgLevel?: number
    enabledFlag?: string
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
        if (value !== '' && value !== undefined && value !== null) {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listOrganizations(query: OrganizationQuery) {
    const queryString = buildOrganizationQuery(query)
    return request<OrganizationListResponse>({
        path: `/basic-data/organization/list${queryString ? `?${queryString}` : ''}`
    })
}

export function listOrganizationOptions() {
    return request<OrganizationOptionsResponse>({path: '/basic-data/organization/options'})
}

export function getOrganization(id: string | number) {
    return request<OrganizationDetailResponse>({path: `/basic-data/organization/getInfo/${id}`})
}

export function createOrganization(payload: OrganizationRow) {
    return request<void>({path: '/basic-data/organization/add', method: 'POST', body: JSON.stringify(payload)})
}

export function updateOrganization(payload: OrganizationRow) {
    return request<void>({path: '/basic-data/organization/edit', method: 'PUT', body: JSON.stringify(payload)})
}

export function deleteOrganization(id: string | number) {
    return request<void>({path: `/basic-data/organization/remove/${id}`, method: 'DELETE'})
}
