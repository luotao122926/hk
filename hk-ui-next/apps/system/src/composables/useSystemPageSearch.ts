import {computed, shallowRef, toValue, watch, type MaybeRefOrGetter} from 'vue'
import type {PermissionMenu, PermissionPage, PermissionSystem} from '@hk/core'

export interface SystemPageSearchItem {
    system: PermissionSystem
    menu: PermissionMenu
    page: PermissionPage
    ancestorIds: string[]
    breadcrumb: string[]
    searchText: string
}

function flattenPages(pages: PermissionPage[]): PermissionPage[] {
    return pages.flatMap((page) => [page, ...flattenPages(page.children || [])])
}

function flattenMenus(menus: PermissionMenu[]): PermissionMenu[] {
    return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children || [])])
}

function collectPageAncestors(page: PermissionPage, pageMap: Map<string, PermissionPage>) {
    const ancestors: PermissionPage[] = []
    const visited = new Set<string>()
    let parentId = String(page.parentId || '0')
    while (parentId !== '0' && !visited.has(parentId)) {
        visited.add(parentId)
        const parent = pageMap.get(parentId)
        if (!parent) break
        ancestors.unshift(parent)
        parentId = String(parent.parentId || '0')
    }
    return ancestors
}

export function useSystemPageSearch(
    systemSource: MaybeRefOrGetter<PermissionSystem | undefined>,
    menusSource: MaybeRefOrGetter<PermissionMenu[]>
) {
    const keyword = shallowRef('')

    const pageIndex = computed<SystemPageSearchItem[]>(() => {
        const system = toValue(systemSource)
        if (!system) return []
        return flattenMenus(toValue(menusSource) || []).flatMap((menu) => {
            const pages = flattenPages(menu.pages || [])
            const pageMap = new Map(pages.map(page => [String(page.pageId), page]))
            return pages.map((page) => {
                const ancestors = collectPageAncestors(page, pageMap)
                const breadcrumb = [menu.name, ...ancestors.map(item => item.name), page.name]
                return {
                    system,
                    menu,
                    page,
                    ancestorIds: ancestors.map(item => String(item.pageId)),
                    breadcrumb,
                    searchText: [page.name, menu.name, ...ancestors.map(item => item.name), page.path, page.routeName]
                        .filter(Boolean)
                        .join(' ')
                        .toLocaleLowerCase()
                }
            })
        })
    })

    const normalizedKeyword = computed(() => keyword.value.trim().toLocaleLowerCase())
    const results = computed(() => {
        if (!normalizedKeyword.value) return []
        return pageIndex.value.filter(item => item.searchText.includes(normalizedKeyword.value))
    })

    watch(() => toValue(systemSource)?.systemId, () => {
        keyword.value = ''
    })

    function clear() {
        keyword.value = ''
    }

    return {keyword, results, clear}
}
