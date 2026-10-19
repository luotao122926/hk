import { computed, reactive, shallowRef, toValue, watch } from 'vue';
function indexMenus(menus, depth = 0, ancestors = []) {
    return menus.flatMap((menu) => [
        { menu, depth, ancestors },
        ...indexMenus(menu.children || [], depth + 1, [...ancestors, menu])
    ]);
}
function indexPages(pages, inferredParentId = '0', seen = new Set()) {
    const result = [];
    pages.forEach((page) => {
        const pageId = String(page.pageId);
        if (seen.has(pageId)) {
            return;
        }
        seen.add(pageId);
        const declaredParentId = String(page.parentId || '0');
        const parentId = declaredParentId === '0' ? inferredParentId : declaredParentId;
        result.push({ page, parentId });
        result.push(...indexPages(page.children || [], pageId, seen));
    });
    return result;
}
function buildPageEntries(pages) {
    const indexedPages = indexPages(pages);
    const pageIds = new Set(indexedPages.map(({ page }) => String(page.pageId)));
    const children = new Map();
    const roots = [];
    indexedPages.forEach((entry) => {
        if (entry.parentId === '0' || !pageIds.has(entry.parentId)) {
            roots.push(entry);
            return;
        }
        const siblings = children.get(entry.parentId) || [];
        siblings.push(entry);
        children.set(entry.parentId, siblings);
    });
    const result = [];
    const visited = new Set();
    const append = (entry, depth, ancestorIds) => {
        const pageId = String(entry.page.pageId);
        if (visited.has(pageId)) {
            return;
        }
        visited.add(pageId);
        const pageChildren = children.get(pageId) || [];
        result.push({ page: entry.page, depth, hasChildren: pageChildren.length > 0, ancestorIds });
        pageChildren.forEach((child) => append(child, depth + 1, [...ancestorIds, pageId]));
    };
    roots.forEach((entry) => append(entry, 0, []));
    indexedPages.forEach((entry) => append(entry, 0, []));
    return result;
}
export function usePermissionSidebarTree(options) {
    const collapsedMenus = reactive({});
    const collapsedPages = reactive({});
    const visibleMenus = computed(() => indexMenus(toValue(options.menus) || [])
        .filter(({ depth, ancestors }) => options.collapsed.value
        ? depth === 0
        : ancestors.every((ancestor) => !collapsedMenus[String(ancestor.menuId)]))
        .map(({ menu, depth, ancestors }) => ({
        menu,
        depth,
        ancestorIds: ancestors.map((ancestor) => String(ancestor.menuId)),
        pages: buildPageEntries(menu.pages || []).filter((entry) => !options.collapsed.value
            && entry.ancestorIds.every((ancestorId) => !collapsedPages[ancestorId]))
    })));
    function isMenuCollapsed(menu) {
        return Boolean(collapsedMenus[String(menu.menuId)]);
    }
    function toggleMenu(menu) {
        const key = String(menu.menuId);
        collapsedMenus[key] = !collapsedMenus[key];
    }
    function isPageCollapsed(page) {
        return Boolean(collapsedPages[String(page.pageId)]);
    }
    function togglePage(page) {
        const key = String(page.pageId);
        collapsedPages[key] = !collapsedPages[key];
    }
    function expandSearchItem(item) {
        item.menuAncestorIds.forEach((menuId) => {
            collapsedMenus[menuId] = false;
        });
        collapsedMenus[String(item.menu.menuId)] = false;
        item.ancestorIds.forEach((pageId) => {
            collapsedPages[pageId] = false;
        });
    }
    return {
        visibleMenus,
        isMenuCollapsed,
        toggleMenu,
        isPageCollapsed,
        togglePage,
        expandSearchItem
    };
}
export function usePermissionSidebarSearch(systemSource, menusSource) {
    const keyword = shallowRef('');
    const pageIndex = computed(() => {
        const system = toValue(systemSource);
        if (!system) {
            return [];
        }
        return indexMenus(toValue(menusSource) || []).flatMap(({ menu, ancestors: menuAncestors }) => {
            const pageEntries = buildPageEntries(menu.pages || []);
            const pageMap = new Map(pageEntries.map((entry) => [String(entry.page.pageId), entry.page]));
            return pageEntries.map(({ page, ancestorIds }) => {
                const breadcrumb = [
                    ...menuAncestors.map((item) => item.name),
                    menu.name,
                    ...ancestorIds.flatMap((pageId) => pageMap.get(pageId)?.name || []),
                    page.name
                ];
                return {
                    system,
                    menu,
                    page,
                    menuAncestorIds: menuAncestors.map((item) => String(item.menuId)),
                    ancestorIds,
                    breadcrumb,
                    searchText: [page.name, page.path, page.routeName, ...breadcrumb]
                        .filter(Boolean)
                        .join(' ')
                        .toLocaleLowerCase()
                };
            });
        });
    });
    const results = computed(() => {
        const normalized = keyword.value.trim().toLocaleLowerCase();
        return normalized ? pageIndex.value.filter((item) => item.searchText.includes(normalized)) : [];
    });
    watch(() => toValue(systemSource)?.systemId, () => {
        keyword.value = '';
    });
    function clear() {
        keyword.value = '';
    }
    return { keyword, results, clear };
}
