import {computed, shallowRef} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {
    getCachedPermissionResource,
    getPermissionResource,
    type PermissionMenu,
    type PermissionPage,
    type PermissionResource,
    type PermissionSystem
} from '@hk/core/permission'

export interface PermissionNavigationItem {
    system: PermissionSystem
    menu: PermissionMenu
    page: PermissionPage
}

function flattenMenus(menus: PermissionMenu[]): PermissionMenu[] {
    return menus.flatMap((menu) => [menu, ...flattenMenus(menu.children || [])])
}

function flattenPages(pages: PermissionPage[]): PermissionPage[] {
    return pages.flatMap((page) => [page, ...flattenPages(page.children || [])])
}

function normalizePermissionPath(path?: string) {
    if (!path) return ''
    return `/${path.replace(/^\/+/, '')}`
}

export function isLegacySystemInterfacePath(path?: string) {
    if (!path) return false
    try {
        const url = new URL(path.trim(), 'http://permission.local')
        return url.pathname.includes('/swagger-ui/')
    } catch {
        return false
    }
}

function isSystemInterfacePage(page: PermissionPage) {
    const routeName = page.routeName?.trim().toLowerCase()
    return String(page.pageId) === '116'
        || page.name?.trim() === '系统接口'
        || routeName === 'interfaces'
        || routeName === 'swagger'
        || isLegacySystemInterfacePath(page.path)
}

export function resolvePermissionPagePath(page: PermissionPage, fallbackPath?: string) {
    if (isSystemInterfacePage(page)) return '/interfaces'
    return normalizePermissionPath(page.path || page.routeName || fallbackPath) || '/'
}

export function findPermissionPage(resource: PermissionResource | null | undefined, path: string, routeName?: string) {
    for (const system of resource?.systems || []) {
        for (const menu of flattenMenus(system.menus || [])) {
            const page = flattenPages(menu.pages || []).find((item) =>
                (routeName && item.routeName === routeName)
                || resolvePermissionPagePath(item, menu.path) === path
                || path.startsWith(`${resolvePermissionPagePath(item, menu.path)}/`)
            )
            if (page) return {system, menu, page}
        }
    }
    return null
}

export function firstPermissionPage(resource: PermissionResource | null | undefined) {
    const system = resource?.systems?.[0]
    const menu = system && flattenMenus(system.menus || [])[0]
    const page = menu && flattenPages(menu.pages || [])[0]
    return system && menu && page ? {system, menu, page} : null
}

export function permissionPageLocation(item: PermissionNavigationItem) {
    const pagePath = resolvePermissionPagePath(item.page, item.menu.path)
    return {
        path: pagePath,
        query: {
            systemId: String(item.system.systemId),
            menuId: String(item.menu.menuId),
            pageId: String(item.page.pageId)
        }
    }
}

export function usePermissionNavigation() {
    const route = useRoute()
    const router = useRouter()
    const resource = shallowRef<PermissionResource | null>(getCachedPermissionResource({allowExpired: true}))
    const cachedManagementSystem = resource.value?.systems?.find((item) => item.systemType === '0')
    const selectedSystemId = shallowRef(String(route.query.systemId || cachedManagementSystem?.systemId || ''))

    const systems = computed(() => (resource.value?.systems || []).filter((item) => item.systemType === '0'))
    const selectedSystem = computed(() => systems.value.find((item) => String(item.systemId) === selectedSystemId.value))
    const menus = computed(() => selectedSystem.value?.menus || [])
    const navigation = computed(() => flattenMenus(menus.value).flatMap((menu) => flattenPages(menu.pages || []).map((page) => ({
        system: selectedSystem.value!, menu, page
    }))))

    async function load() {
        if (resource.value) {
            selectedSystemId.value = String(systems.value[0]?.systemId || '')
            return resource.value
        }
        const response = await getPermissionResource()
        resource.value = response.data
        const managementSystem = response.data.systems?.find((item) => item.systemType === '0')
        selectedSystemId.value = String(managementSystem?.systemId || '')
        return response.data
    }

    async function selectSystem(systemId: string | number) {
        selectedSystemId.value = String(systemId)
        const first = navigation.value[0]
        if (first) await router.replace(permissionPageLocation(first))
    }

    function isActive(page: PermissionPage) {
        const pagePath = resolvePermissionPagePath(page)
        return route.path === pagePath || route.path.startsWith(`${pagePath}/`)
    }

    return {resource, systems, selectedSystemId, selectedSystem, menus, navigation, load, selectSystem, isActive}
}

