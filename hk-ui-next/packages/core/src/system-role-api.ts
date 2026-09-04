import {request} from './request'
import type {SystemAuditFields} from './system-api-model'

export interface RoleListQuery {
    pageNum?: number
    pageSize?: number
    roleName?: string
    roleKey?: string
    status?: string
}

export interface RoleUserListQuery {
    pageNum?: number
    pageSize?: number
    roleId?: number | string
    userName?: string
    phonenumber?: string
}

export interface RoleRow extends SystemAuditFields {
    roleId?: number | string
    roleName: string
    roleKey: string
    roleSort?: number
    status?: string
    remark?: string
    createTime?: string
    menuCheckStrictly?: boolean
    deptCheckStrictly?: boolean
    menuIds?: Array<string | number>
    systemIds?: Array<string | number>
    pageIds?: Array<string | number>
    btnIds?: Array<string | number>
    columnIds?: Array<string | number>
    resourceGrants?: RoleResourceGrant[]
    resourceKeys?: string[]
    deptIds?: Array<string | number>
    tenantIds?: Array<string | number>
    dataScope?: string
}

export interface TenantOption {
    tenantId: string | number
    tenantCode: string
    tenantName: string
    status?: string
    orderNum?: number
}

export interface RoleTenantListResponse {
    tenants: TenantOption[]
    checkedKeys: Array<string | number>
}

export interface RoleResourceGrant {
    systemId: number
    menuId: number
    pageId?: number
    btnIds: number[]
    columnIds: number[]
}

export interface RoleListResponse {
    total: number
    rows: RoleRow[]
}

export interface RoleFormResponse {
    data?: RoleRow
}

export interface TreeNode {
    id: string | number
    label: string
    disabled?: boolean
    menuType?: string
    children?: TreeNode[]
}

export interface RoleUserRow extends SystemAuditFields {
    userId: number | string
    userName: string
    nickName?: string
    deptName?: string
    phonenumber?: string
    status?: string
    createTime?: string
}

export interface RoleUserListResponse {
    total: number
    rows: RoleUserRow[]
}

export interface RoleMenuTreeResponse {
    menus: TreeNode[]
    checkedKeys: Array<string | number>
}

export interface RoleResourceTreeResponse {
    resources: TreeNode[]
    checkedKeys: string[]
}

export interface RoleDeptTreeResponse {
    depts: TreeNode[]
    checkedKeys: Array<string | number>
}

function toQueryString(query: RoleListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listRoles(query: RoleListQuery) {
    const queryString = toQueryString(query)
    return request<RoleListResponse>({
        path: `/system/role/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getRole(roleId: string | number) {
    return request<RoleFormResponse>({
        path: `/system/role/getInfo/${roleId}`,
        method: 'GET'
    })
}

export function createRole(payload: RoleRow) {
    return request<unknown>({
        path: '/system/role/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateRole(payload: RoleRow) {
    return request<unknown>({
        path: '/system/role/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteRole(roleId: string | number) {
    return request<unknown>({
        path: `/system/role/remove/${roleId}`,
        method: 'DELETE'
    })
}

export function changeRoleStatus(roleId: string | number, status: string) {
    return request<unknown>({
        path: '/system/role/changeStatus',
        method: 'PUT',
        body: JSON.stringify({roleId, status})
    })
}

export function getRoleMenuTree(roleId: string | number) {
    return request<RoleMenuTreeResponse>({
        path: `/system/menu/roleMenuTreeselect/${roleId}`,
        method: 'GET'
    })
}

export function getMenuTree() {
    return request<{ data: TreeNode[] }>({
        path: '/system/menu/treeselect',
        method: 'GET'
    })
}

export function getRoleResourceTree(roleId?: string | number) {
    return request<RoleResourceTreeResponse>({
        path: roleId === undefined ? '/system/role/resourceTree' : `/system/role/resourceTree/${roleId}`,
        method: 'GET'
    })
}

export function getRoleDeptTree(roleId: string | number) {
    return request<RoleDeptTreeResponse>({
        path: `/system/role/deptTree/${roleId}`,
        method: 'GET'
    })
}

export function updateRoleDataScope(payload: RoleRow) {
    return request<unknown>({
        path: '/system/role/dataScope',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function getRoleTenantList(roleId: string | number) {
    return request<RoleTenantListResponse>({
        path: `/system/role/tenantList/${roleId}`,
        method: 'GET'
    })
}

export function updateRoleTenantScope(payload: Pick<RoleRow, 'roleId' | 'tenantIds'>) {
    return request<unknown>({
        path: '/system/role/tenantScope',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function listAllocatedRoleUsers(query: RoleUserListQuery) {
    const queryString = toQueryString(query)
    return request<RoleUserListResponse>({
        path: `/system/role/allocatedList${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function listUnallocatedRoleUsers(query: RoleUserListQuery) {
    const queryString = toQueryString(query)
    return request<RoleUserListResponse>({
        path: `/system/role/unallocatedList${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function cancelRoleUser(roleId: string | number, userId: string | number) {
    return request<unknown>({
        path: '/system/role/cancelAuthUser',
        method: 'PUT',
        body: JSON.stringify({roleId, userId})
    })
}

export function cancelAllRoleUsers(roleId: string | number, userIds: Array<string | number>) {
    const params = new URLSearchParams()
    params.set('roleId', String(roleId))
    params.set('userIds', userIds.join(','))
    return request<unknown>({
        path: `/system/role/cancelAuthUserAll?${params.toString()}`,
        method: 'PUT'
    })
}

export function selectAllRoleUsers(roleId: string | number, userIds: Array<string | number>) {
    const params = new URLSearchParams()
    params.set('roleId', String(roleId))
    params.set('userIds', userIds.join(','))
    return request<unknown>({
        path: `/system/role/selectAuthUserAll?${params.toString()}`,
        method: 'PUT'
    })
}
