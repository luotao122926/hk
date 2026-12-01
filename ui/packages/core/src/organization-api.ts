import {queryRequest, request} from './request'

export interface OrganizationRow {
    id?: number
    orgCode: string
    orgName: string
    orgType?: string | null
    parentOrgCode?: string
    parent?: OrganizationRow
    orgLevel: number
    status: string
    remark?: string
    createBy?: string
    createTime?: string
    updateBy?: string
    updateTime?: string
}

export interface OrganizationQuery {
    orgType?: string | null
    parentOrgCode?: string
    orgLevel?: number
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

export function listOrganizations(query: OrganizationQuery) {
    return queryRequest<OrganizationListResponse>(`/basic-data/organization/list`, query)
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

/** 按组织类型查询完整组织列表，不进行数据权限过滤。 */
export function listOrganizationsByType(orgType: string) {
    return request<OrganizationOptionsResponse>({path: '/basic-data/organization/listByType?orgType=' + encodeURIComponent(orgType)})
}
