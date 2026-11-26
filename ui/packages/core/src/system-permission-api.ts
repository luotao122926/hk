import {request} from './request'
import type {ColumnDataType} from './system-resource-api'
import {
    getPermissionResourceSnapshot,
    getUserProfile,
    type PermissionContext,
    setPermissionResourceSnapshot
} from './storage'

export interface PermissionBtn {
    btnId: string | number
    name: string
    orderNum?: number
}

export interface PermissionColumn {
    columnId: string | number
    parentId?: string | number
    code: string
    name: string
    dataType: ColumnDataType
    dataSource?: string
    dataSourceParams?: string
    orderNum?: number
}

export interface PermissionPage {
    searchPinyin?: string
    searchInitials?: string
    searchAliases?: string
    pageId: string | number
    name: string
    parentId?: string | number
    orderNum?: number
    path?: string
    component?: string
    routeName?: string
    icon?: string
    columnPermissionConfigured?: boolean
    btns: PermissionBtn[]
    columns: PermissionColumn[]
    children?: PermissionPage[]
}

export interface PermissionMenu {
    menuId: string | number
    name: string
    parentId?: string | number
    orderNum?: number
    path?: string
    icon?: string
    pages: PermissionPage[]
    children?: PermissionMenu[]
}

export interface PermissionSystem {
    systemId: string | number
    code: string
    name: string
    systemType: '0' | '1'
    icon?: string
    path?: string
    orderNum?: number
    menus: PermissionMenu[]
}

export interface PermissionResource {
    systems: PermissionSystem[]
}

export interface PageDisplayPermission {
    buttonIds: Array<string | number>
    buttons: PermissionBtn[]
    columns: PermissionColumn[]
    columnCodes: string[]
    columnPermissionConfigured: boolean
}

function flattenMenus(menus: PermissionMenu[]): PermissionMenu[] {
    return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children || [])])
}

function findMenu(menus: PermissionMenu[], menuId: string | number) {
    return flattenMenus(menus).find((item) => String(item.menuId) === String(menuId))
}

function flattenPages(pages: PermissionPage[]): PermissionPage[] {
    return pages.flatMap((page) => [page, ...flattenPages(page.children || [])])
}

let permissionResourceRequest: Promise<{ data: PermissionResource }> | null = null

export function getPermissionResource() {
    if (permissionResourceRequest) {
        return permissionResourceRequest
    }
    permissionResourceRequest = request<{ data: PermissionResource }>({
        path: '/system/permission/resource',
        method: 'GET'
    }).then((response) => {
        setPermissionResourceSnapshot(response.data, getUserProfile()?.id)
        return response
    }).finally(() => {
        permissionResourceRequest = null
    })
    return permissionResourceRequest
}

export function getCachedPermissionResource(options: { allowExpired?: boolean } = {}) {
    return getPermissionResourceSnapshot<PermissionResource>(getUserProfile()?.id, options)
}

export function resolvePageDisplayPermission(
    resource: PermissionResource | undefined,
    context: Required<PermissionContext>
): PageDisplayPermission {
    const system = resource?.systems.find(item => String(item.systemId) === String(context.systemId))
    const menu = system && findMenu(system.menus, context.menuId)
    const page = menu && flattenPages(menu.pages).find(item => String(item.pageId) === String(context.pageId))
    return {
        buttonIds: page?.btns.map(item => item.btnId) || [],
        buttons: page?.btns || [],
        columns: page?.columns || [],
        columnCodes: page?.columns.map(item => item.code) || [],
        // 旧版缓存资源不包含此标记，在刷新前默认采用限制性行为。
        columnPermissionConfigured: page?.columnPermissionConfigured !== false,
    }
}

export function filterPermittedColumns<T extends { key?: string; prop?: string; field?: string }>(
    columns: T[], allowedCodes: string[]
) {
    const allowed = new Set(allowedCodes)
    return columns.filter((column) => allowed.has(String(column.key || column.prop || column.field || '')))
}
