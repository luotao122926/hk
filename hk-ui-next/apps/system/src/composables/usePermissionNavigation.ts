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

function normalizePermissionPath(path?: string) {
    if (!path) return ''
    return `/${path.replace(/^\/+/, '')}`
}

const removedSystemModuleNames = new Set(['系统监控', '系统工具'])
const removedSystemModulePaths = new Set(['monitor', 'tool'])

function isRemovedSystemModule(menu: PermissionMenu) {
    const normalizedPath = (menu.path || '').replace(/^\/+/, '')
    return removedSystemModuleNames.has(menu.name) || removedSystemModulePaths.has(normalizedPath)
}

export function filterPermissionResource(resource: PermissionResource | null | undefined): PermissionResource | null {
    if (!resource) return null
    return {
        systems: (resource.systems || []).map((system) => ({
            ...system,
            menus: system.systemType === '0'
                ? (system.menus || []).filter((menu) => !isRemovedSystemModule(menu))
                : (system.menus || [])
        }))
    }
}

export function findPermissionPage(resource: PermissionResource | null | undefined, path: string, routeName?: string) {
    for (const system of filterPermissionResource(resource)?.systems || []) {
        for (const menu of system.menus || []) {
            const page = (menu.pages || []).find((item) =>
                (routeName && item.routeName === routeName)
                || normalizePermissionPath(item.path) === path
                || Boolean(item.path && path.startsWith(`${normalizePermissionPath(item.path)}/`))
            )
            if (page) return {system, menu, page}
        }
    }
    return null
}

export function firstPermissionPage(resource: PermissionResource | null | undefined) {
    const system = filterPermissionResource(resource)?.systems?.[0]
    const menu = system?.menus?.[0]
    const page = menu?.pages?.[0]
    return system && menu && page ? {system, menu, page} : null
}

export function permissionPageLocation(item: PermissionNavigationItem) {
    const pagePath = normalizePermissionPath(
        item.page.path || (item.page.routeName ? item.page.routeName : item.menu.path)
    ) || '/'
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
    const filteredResource = computed(() => filterPermissionResource(resource.value))
    const cachedManagementSystem = filteredResource.value?.systems?.find((item) => item.systemType === '0')
    const selectedSystemId = shallowRef(String(route.query.systemId || cachedManagementSystem?.systemId || ''))

    const systems = computed(() => (filteredResource.value?.systems || []).filter((item) => item.systemType === '0'))
    const selectedSystem = computed(() => systems.value.find((item) => String(item.systemId) === selectedSystemId.value))
    const menus = computed(() => selectedSystem.value?.menus || [])
    const navigation = computed(() => menus.value.flatMap((menu) => (menu.pages || []).map((page) => ({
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
        return route.path === page.path || (page.path ? route.path.startsWith(`${page.path}/`) : false)
    }

    return {resource, systems, selectedSystemId, selectedSystem, menus, navigation, load, selectSystem, isActive}
}
