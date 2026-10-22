function filterPages(pages) {
    return pages.map(page => ({...page, children: filterPages(page.children || [])}));
}

function filterMenus(menus) {
    return menus.map(menu => ({
        ...menu,
        pages: filterPages(menu.pages || []),
        children: filterMenus(menu.children || [])
    }));
}
/** 两个平台共用导航资源清理；不修改原始权限缓存或其他页面的授权数据。 */
export function getNavigationSystems(systems = []) {
    return systems.map(system => ({ ...system, menus: filterMenus(system.menus || []) }));
}
/** 收藏入口也必须对应当前导航中的真实页面，避免旧收藏继续打开废弃资源。 */
export function getNavigationFavorites(favorites, menus) {
    const pageKeys = new Set();
    function collectPages(pages, menuId) {
        for (const page of pages) {
            pageKeys.add(`${menuId}:${page.pageId}`);
            collectPages(page.children || [], menuId);
        }
    }
    function collectMenus(items) {
        for (const menu of items) {
            collectPages(menu.pages || [], menu.menuId);
            collectMenus(menu.children || []);
        }
    }
    collectMenus(menus);
    return favorites.filter(item => pageKeys.has(`${item.menuId}:${item.pageId}`));
}
