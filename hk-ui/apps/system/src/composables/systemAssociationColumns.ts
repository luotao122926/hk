import type {PermissionColumn} from '@hk/core'
import {DataType} from '@hk/core'

const PAGE_OWN_ID_CODES: Record<string, string> = {
    users: 'userId',
    roles: 'roleId',
    depts: 'deptId',
    posts: 'postId',
    systems: 'systemId',
    menus: 'menuId',
    pages: 'pageId',
    dicts: 'dictId',
    notices: 'noticeId',
    tenants: 'tenantId',
    buttons: 'btnId',
    columns: 'columnId'
}

export function resolveAssociationColumnCodes(columns: PermissionColumn[], routeName: unknown) {
    const normalizedRouteName = String(routeName || '')
    const ownIdCode = PAGE_OWN_ID_CODES[normalizedRouteName]
    return columns
        .filter(column => String(column.dataType || '').toUpperCase() === DataType.API
            && !String(column.dataSource || '').startsWith('/system/dict/data/options/'))
        .map(column => String(column.code || '').trim())
        .filter(code => code && code !== ownIdCode)
}
