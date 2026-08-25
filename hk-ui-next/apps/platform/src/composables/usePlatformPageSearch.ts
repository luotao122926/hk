import {computed, shallowRef, toValue, watch, type MaybeRefOrGetter} from 'vue'
import type {PermissionMenu, PermissionPage, PermissionSystem} from '@hk/core'

export interface PlatformPageSearchItem {
    system: PermissionSystem
    menu: PermissionMenu
    page: PermissionPage
    breadcrumb: string[]
    searchText: string
}

function pageAncestors(page: PermissionPage, pages: PermissionPage[]) {
    const pageMap = new Map(pages.map(item => [String(item.pageId), item]))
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

function flattenMenus(menus: PermissionMenu[]): PermissionMenu[] {
    return menus.flatMap(menu => [menu, ...flattenMenus(menu.children || [])])
}

function flattenPages(pages: PermissionPage[]): PermissionPage[] {
    return pages.flatMap(page => [page, ...flattenPages(page.children || [])])
}

export function usePlatformPageSearch(
    systemSource: MaybeRefOrGetter<PermissionSystem | undefined>,
    menusSource: MaybeRefOrGetter<PermissionMenu[]>
) {
    const keyword = shallowRef('')
    const pageIndex = computed<PlatformPageSearchItem[]>(() => {
        const system = toValue(systemSource)
        if (!system) return []
        return flattenMenus(toValue(menusSource) || []).flatMap(menu => {
            const pages = flattenPages(menu.pages || [])
            return pages.map(page => {
                const ancestors = pageAncestors(page, pages)
                const breadcrumb = [menu.name, ...ancestors.map(item => item.name), page.name]
                return {
                    system,
                    menu,
                    page,
                    breadcrumb,
                    searchText: [page.name, page.path, page.routeName, ...breadcrumb]
                        .filter(Boolean)
                        .join(' ')
                        .toLocaleLowerCase()
                }
            })
        })
    })
    const results = computed(() => {
        const normalized = keyword.value.trim().toLocaleLowerCase()
        return normalized ? pageIndex.value.filter(item => item.searchText.includes(normalized)) : []
    })

    watch(() => toValue(systemSource)?.systemId, () => {
        keyword.value = ''
    })

    return {keyword, results}
}
