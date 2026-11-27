const retiredPageIdentifiers = new Set([
    'standard-routings',
    'basic-data/standard-routings/index',
    'ibp/process-information',
    'ibp-process-information',
    'mps/ibp/process-information/index',
    'tools',
    'tooling-information',
    'ibp/tooling-information',
    'ibp-tooling-information',
    'basic-data/tools/index',
    'mps/ibp/tooling-information/index',
    'production-lines',
    'production-line',
    'ibp/production-line',
    'ibp-production-line',
    'basic-data/production-lines/index',
    'mps/ibp/production-line/index',
    'equipments',
    'equipment-information',
    'basic-data/equipments/index',
    'mps/ibp/equipment-information/index',
    'workflow-forms',
    'workflow/forms',
    'workflow/forms/index'
]);
const hiddenPageIdentifiers = new Set([
    'workflow-start',
    'workflow/start',
    'workflow/start/index'
]);
/** 统一组件标识，兼容数据库和登录缓存中仍带旧模块前缀的资源。 */
export function normalizePageIdentifier(value) {
    return String(value || '')
        .trim()
        .replace(/^\/+|\/+$/g, '')
        .toLowerCase()
        .replace(/^hk-(?=(?:basic-data|mps|system|job|workflow)\/)/, '');
}
function matchesPageIdentifier(page, identifiers) {
    return [page.routeName, page.path, page.component].some(value => identifiers.has(normalizePageIdentifier(value)));
}
/** 已删除的页面不再进入导航，兼容旧权限缓存中的资源。 */
export function isRetiredPage(page) {
    if (normalizePageIdentifier(page.component) === 'mps/tools/index') {
        return false
    }
    return matchesPageIdentifier(page, retiredPageIdentifiers);
}
function filterPages(pages) {
    return pages.flatMap(page => {
        const children = filterPages(page.children || [])
        const ids = [page.routeName, page.path, page.component].map(normalizePageIdentifier)
        if (isRetiredPage(page) || ids.some(id => /^(?:job|workflow)(?:[\/-]|$)/.test(id) || id === "system/jobs/index")) {
            return children
        }
        return [{...page, children}]
    })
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
