import {computed, type MaybeRefOrGetter, reactive, type Ref, shallowRef, toValue, watch} from 'vue'
import type {PermissionMenu, PermissionPage, PermissionSystem} from 'core'

export interface PermissionSidebarPageEntry {
    page: PermissionPage
    depth: number
    hasChildren: boolean
    ancestorIds: string[]
}

export interface PermissionSidebarMenuEntry {
    menu: PermissionMenu
    depth: number
    ancestorIds: string[]
    pages: PermissionSidebarPageEntry[]
    children: PermissionSidebarMenuEntry[]
}

export interface PermissionSidebarSearchItem {
    system: PermissionSystem
    menu: PermissionMenu
    page: PermissionPage
    menuAncestorIds: string[]
    ancestorIds: string[]
    breadcrumb: string[]
    searchText: string
}

interface IndexedMenu {
    menu: PermissionMenu
    depth: number
    ancestors: PermissionMenu[]
}

interface IndexedPage {
    page: PermissionPage
    parentId: string
}

interface UsePermissionSidebarTreeOptions {
    menus: MaybeRefOrGetter<PermissionMenu[]>
    collapsed: Ref<boolean>
}

function indexMenus(menus: PermissionMenu[], depth = 0, ancestors: PermissionMenu[] = []): IndexedMenu[] {
    return menus.flatMap((menu) => [
        {menu, depth, ancestors},
        ...indexMenus(menu.children || [], depth + 1, [...ancestors, menu])
    ])
}

function indexPages(pages: PermissionPage[], inferredParentId = '0', seen = new Set<string>()): IndexedPage[] {
    const result: IndexedPage[] = []
    pages.forEach((page) => {
        const pageId = String(page.pageId)
        if (seen.has(pageId)) {
            return
        }
        seen.add(pageId)
        const declaredParentId = String(page.parentId || '0')
        const parentId = declaredParentId === '0' ? inferredParentId : declaredParentId
        result.push({page, parentId})
        result.push(...indexPages(page.children || [], pageId, seen))
    })
    return result
}

function buildPageEntries(pages: PermissionPage[]) {
    const indexedPages = indexPages(pages)
    const pageIds = new Set(indexedPages.map(({page}) => String(page.pageId)))
    const children = new Map<string, IndexedPage[]>()
    const roots: IndexedPage[] = []

    indexedPages.forEach((entry) => {
        if (entry.parentId === '0' || !pageIds.has(entry.parentId)) {
            roots.push(entry)
            return
        }
        const siblings = children.get(entry.parentId) || []
        siblings.push(entry)
        children.set(entry.parentId, siblings)
    })

    const result: PermissionSidebarPageEntry[] = []
    const visited = new Set<string>()
    const append = (entry: IndexedPage, depth: number, ancestorIds: string[]) => {
        const pageId = String(entry.page.pageId)
        if (visited.has(pageId)) {
            return
        }
        visited.add(pageId)
        const pageChildren = children.get(pageId) || []
        result.push({page: entry.page, depth, hasChildren: pageChildren.length > 0, ancestorIds})
        pageChildren.forEach((child) => append(child, depth + 1, [...ancestorIds, pageId]))
    }
    roots.forEach((entry) => append(entry, 0, []))
    indexedPages.forEach((entry) => append(entry, 0, []))
    return result
}

export function usePermissionSidebarTree(options: UsePermissionSidebarTreeOptions) {
    const collapsedMenus = reactive<Record<string, boolean>>({})
    const collapsedPages = reactive<Record<string, boolean>>({})

    // 权限数据变化时才构建层级及页面索引，展开状态不参与此计算。
    const menuIndex = computed<PermissionSidebarMenuEntry[]>(() => indexMenus(toValue(options.menus) || [])
        .map(({menu, depth, ancestors}) => ({
            menu,
            depth,
            ancestorIds: ancestors.map((ancestor) => String(ancestor.menuId)),
            pages: buildPageEntries(menu.pages || []),
            children: []
        })))
    const menuTree = computed(() => {
        const entries = menuIndex.value
        const byId = new Map(entries.map((entry) => [String(entry.menu.menuId), entry]))
        const roots: PermissionSidebarMenuEntry[] = []
        for (const entry of entries) {
            const parentId = entry.ancestorIds[entry.ancestorIds.length - 1]
            const parent = parentId ? byId.get(parentId) : undefined
            if (parent) {
                parent.children.push(entry)
            } else {
                roots.push(entry)
            }
        }
        return roots
    })

    function visiblePages(entry: PermissionSidebarMenuEntry) {
        return entry.pages.filter((item) => item.ancestorIds.every((id) => !collapsedPages[id]))
    }

    const visibleMenus = computed(() => menuIndex.value
        .filter((entry) => options.collapsed.value
            ? entry.depth === 0
            : entry.ancestorIds.every((id) => !collapsedMenus[id]))
        .map((entry) => ({...entry, pages: options.collapsed.value ? [] : visiblePages(entry)})))

    function isMenuCollapsed(menu: PermissionMenu) {
        return Boolean(collapsedMenus[String(menu.menuId)])
    }

    function toggleMenu(menu: PermissionMenu) {
        const key = String(menu.menuId)
        collapsedMenus[key] = !collapsedMenus[key]
    }

    function isPageCollapsed(page: PermissionPage) {
        return Boolean(collapsedPages[String(page.pageId)])
    }

    function togglePage(page: PermissionPage) {
        const key = String(page.pageId)
        collapsedPages[key] = !collapsedPages[key]
    }

    function expandSearchItem(item: Pick<PermissionSidebarSearchItem, 'menu' | 'menuAncestorIds' | 'ancestorIds'>) {
        item.menuAncestorIds.forEach((menuId) => {
            collapsedMenus[menuId] = false
        })
        collapsedMenus[String(item.menu.menuId)] = false
        item.ancestorIds.forEach((pageId) => {
            collapsedPages[pageId] = false
        })
    }

    return {
        menuTree,
        visiblePages,
        visibleMenus,
        isMenuCollapsed,
        toggleMenu,
        isPageCollapsed,
        togglePage,
        expandSearchItem
    }
}

export function usePermissionSidebarSearch(
    systemSource: MaybeRefOrGetter<PermissionSystem | undefined>,
    menusSource: MaybeRefOrGetter<PermissionMenu[]>
) {
    const keyword = shallowRef('')
    const pageIndex = computed<PermissionSidebarSearchItem[]>(() => {
        const system = toValue(systemSource)
        if (!system) {
            return []
        }
        return indexMenus(toValue(menusSource) || []).flatMap(({menu, ancestors: menuAncestors}) => {
            const pageEntries = buildPageEntries(menu.pages || [])
            const pageMap = new Map(pageEntries.map((entry) => [String(entry.page.pageId), entry.page]))
            return pageEntries.map(({page, ancestorIds}) => {
                const breadcrumb = [
                    ...menuAncestors.map((item) => item.name),
                    menu.name,
                    ...ancestorIds.flatMap((pageId) => pageMap.get(pageId)?.name || []),
                    page.name
                ]
                return {
                    system,
                    menu,
                    page,
                    menuAncestorIds: menuAncestors.map((item) => String(item.menuId)),
                    ancestorIds,
                    breadcrumb,
                    searchText: [page.name, page.path, page.routeName, page.searchPinyin, page.searchInitials,
                        page.searchAliases, ...breadcrumb]
                        .filter(Boolean)
                        .join(' ')
                        .toLocaleLowerCase()
                }
            })
        })
    })
    const results = computed(() => {
        const keywords = keyword.value.trim().toLocaleLowerCase().split(/\s+/).filter(Boolean)
        return keywords.length ? pageIndex.value.filter((item) => keywords.every(word => item.searchText.includes(word))) : []
    })

    watch(() => toValue(systemSource)?.systemId, () => {
        keyword.value = ''
    })

    function clear() {
        keyword.value = ''
    }

    return {keyword, results, pageIndex, clear}
}
