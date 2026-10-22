import type {FavoritePage, PermissionMenu, PermissionPage, PermissionSystem} from '@hk/core'

const retiredPageIdentifiers = new Set([
    'workflow-forms',
    'workflow/forms',
    'hk-workflow/forms/index'
])

const hiddenPageIdentifiers = new Set([
    'workflow-start',
    'workflow/start',
    'hk-workflow/start/index'
])

function matchesPageIdentifier(page: PermissionPage, identifiers: Set<string>) {
    return [page.routeName, page.path, page.component].some(value =>
        identifiers.has(String(value || '').trim().replace(/^\/+|\/+$/g, '').toLowerCase())
    )
}

/** 旧权限缓存中的表单设计资源已没有对应页面，不能继续进入导航。 */
export function isRetiredPage(page: PermissionPage) {
    return matchesPageIdentifier(page, retiredPageIdentifiers)
}

function filterPages(pages: PermissionPage[]): PermissionPage[] {
    return pages.flatMap(page => {
        const children = filterPages(page.children || [])
        if (isRetiredPage(page) || matchesPageIdentifier(page, hiddenPageIdentifiers)) {
            return children
        }
        return [{...page, children}]
    })
}

function filterMenus(menus: PermissionMenu[]): PermissionMenu[] {
    return menus.map(menu => ({
        ...menu,
        pages: filterPages(menu.pages || []),
        children: filterMenus(menu.children || [])
    }))
}

/** 两个平台共用导航资源清理；不修改原始权限缓存或其他页面的授权数据。 */
export function getNavigationSystems(systems: PermissionSystem[] = []): PermissionSystem[] {
    return systems.map(system => ({...system, menus: filterMenus(system.menus || [])}))
}

/** 收藏入口也必须对应当前导航中的真实页面，避免旧收藏继续打开废弃资源。 */
export function getNavigationFavorites(favorites: readonly FavoritePage[], menus: PermissionMenu[]) {
    const pageKeys = new Set<string>()

    function collectPages(pages: PermissionPage[], menuId: string | number) {
        for (const page of pages) {
            pageKeys.add(`${menuId}:${page.pageId}`)
            collectPages(page.children || [], menuId)
        }
    }

    function collectMenus(items: PermissionMenu[]) {
        for (const menu of items) {
            collectPages(menu.pages || [], menu.menuId)
            collectMenus(menu.children || [])
        }
    }

    collectMenus(menus)
    return favorites.filter(item => pageKeys.has(`${item.menuId}:${item.pageId}`))
}
