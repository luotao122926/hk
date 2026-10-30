import {request} from './request'
import type {SystemAuditFields} from './system-api-model'
import type {TreeNode} from './system-role-api'

export interface MenuListQuery {
    pageNum?: number
    pageSize?: number
    systemId?: string | number
    id?: string | number
    parentId?: string | number
    menuName?: string
    status?: string
}

export interface MenuRow extends SystemAuditFields {
    id?: number | string
    systemId?: number | string
    parentId?: number | string
    menuName: string
    icon?: string
    orderNum?: number
    isFrame?: string
    path?: string
    isCache?: string
    visible?: string
    status?: string
    remark?: string
    createTime?: string
    children?: MenuRow[]
}

export interface MenuMutationPayload extends MenuRow {
    systemId?: number | string
    pageIds?: Array<number | string>
}

export interface MenuPageTreeResponse {
    menus: TreeNode[]
    checkedKeys: Array<string | number>
}

export interface MenuCopyPayload {
    sourceSystemId: number | string
    targetSystemId: number | string
}

export interface MenuListResponse {
    rows: MenuRow[]
    total: number
}

export interface MenuFormResponse {
    data?: MenuRow
}

export interface MenuTreeNode {
    id: number | string
    label: string
    children?: MenuTreeNode[]
}

function toQueryString(query: MenuListQuery) {
    const params = new URLSearchParams()
    Object.entries(query).forEach(([key, value]) => {
        if (value !== undefined && value !== null && value !== '') {
            params.set(key, String(value))
        }
    })
    return params.toString()
}

export function listMenus(query: MenuListQuery) {
    const queryString = toQueryString(query)
    return request<MenuListResponse>({
        path: `/system/menu/list${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getMenu(menuId: string | number) {
    return request<MenuFormResponse>({
        path: `/system/menu/getInfo/${menuId}`,
        method: 'GET'
    })
}

export function getMenuTreeSelect(query: MenuListQuery = {}) {
    const queryString = toQueryString(query)
    return request<{ data: MenuTreeNode[] }>({
        path: `/system/menu/treeselect${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function getMenuPageTree(menuId?: string | number) {
    const queryString = menuId ? new URLSearchParams({menuId: String(menuId)}).toString() : ''
    return request<MenuPageTreeResponse>({
        path: `/system/menu/pageTree${queryString ? `?${queryString}` : ''}`,
        method: 'GET'
    })
}

export function createMenu(payload: MenuMutationPayload) {
    return request<unknown>({
        path: '/system/menu/add',
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateMenu(payload: MenuMutationPayload) {
    return request<unknown>({
        path: '/system/menu/edit',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function copyMenu(menuId: string | number, payload: MenuCopyPayload) {
    return request<unknown>({
        path: `/system/menu/copy/${menuId}`,
        method: 'POST',
        body: JSON.stringify(payload)
    })
}

export function updateMenuSort(payload: MenuRow[]) {
    return request<unknown>({
        path: '/system/menu/updateSort',
        method: 'PUT',
        body: JSON.stringify(payload)
    })
}

export function deleteMenu(menuId: string | number) {
    return request<unknown>({
        path: `/system/menu/remove/${menuId}`,
        method: 'DELETE'
    })
}
