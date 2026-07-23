import {computed, shallowRef} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {
    getCachedPermissionResource,
    getPermissionResource,
    type PermissionMenu,
    type PermissionPage,
    type PermissionResource,
    type PermissionSystem
} from '@hk/core'

export interface PermissionNavigationItem {
    system: PermissionSystem
    menu: PermissionMenu
    page: PermissionPage
}

export function findPermissionPage(resource: PermissionResource | null | undefined, path: string, routeName?: string) {
    for (const system of resource?.systems || []) {
        for (const menu of system.menus || []) {
            const page = (menu.pages || []).find((item) =>
                (routeName && item.routeName === routeName)
                || item.path === path
                || Boolean(item.path && path.startsWith(`${item.path}/`))
            )
            if (page) return {system, menu, page}
        }
    }
    return null
}

export function firstPermissionPage(resource: PermissionResource | null | undefined) {
    const system = resource?.systems?.[0]
    const menu = system?.menus?.[0]
    const page = menu?.pages?.[0]
    return system && menu && page ? {system, menu, page} : null
}

export function permissionPageLocation(item: PermissionNavigationItem) {
    const pagePath = item.page.path || (item.page.routeName ? `/${item.page.routeName}` : item.menu.path) || '/'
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
    const resource = shallowRef<PermissionResource | null>(getCachedPermissionResource())
    const selectedSystemId = shallowRef(String(route.query.systemId || resource.value?.systems?.[0]?.systemId || ''))

    const systems = computed(() => resource.value?.systems || [])
    const selectedSystem = computed(() => systems.value.find((item) => String(item.systemId) === selectedSystemId.value))
    const menus = computed(() => selectedSystem.value?.menus || [])
    const navigation = computed(() => menus.value.flatMap((menu) => (menu.pages || []).map((page) => ({
        system: selectedSystem.value!, menu, page
    }))))

    async function load() {
        if (resource.value) return resource.value
        const response = await getPermissionResource()
        resource.value = response.data
        if (!selectedSystemId.value) selectedSystemId.value = String(response.data.systems?.[0]?.systemId || '')
        return response.data
    }

    async function selectSystem(systemId: string | number) {
        selectedSystemId.value = String(systemId)
        const first = navigation.value[0]
        if (first) await router.replace(permissionPageLocation(first))
    }

    function isActive(page: PermissionPage) {
        return route.path === page.path || (page.path ? route.path.startsWith(`${page.path}/`) : false)
    }

    return {resource, systems, selectedSystemId, selectedSystem, menus, navigation, load, selectSystem, isActive}
}
