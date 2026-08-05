import {computed, type Ref, shallowRef, watch} from 'vue'
import {setPermissionContext, type PermissionMenu, type PermissionPage, type PermissionResource} from '@hk/core'

export function usePlatformNavigation(resource: Ref<PermissionResource | null>) {
    const selectedSystemId = shallowRef('')
    const selectedPageId = shallowRef('')

    const systems = computed(() => (resource.value?.systems || []).filter((system) => system.systemType === '1'))
    const selectedSystem = computed(() => systems.value.find(
        (system) => String(system.systemId) === selectedSystemId.value
    ) || systems.value[0])
    const menus = computed(() => selectedSystem.value?.menus || [])
    const selectedItem = computed(() => {
        for (const menu of menus.value) {
            const page = (menu.pages || []).find((item) => String(item.pageId) === selectedPageId.value)
            if (page) return {menu, page}
        }
        return null
    })

    function firstPage() {
        for (const menu of menus.value) {
            if (menu.pages?.[0]) return {menu, page: menu.pages[0]}
        }
        return null
    }

    function updateRoute(menu: PermissionMenu, page: PermissionPage) {
        const path = page.path?.startsWith('/') ? page.path : `/${page.path || ''}`
        const basePath = import.meta.env.BASE_URL.replace(/\/$/, '')
        const routePath = path === '/' ? basePath || '/' : `${basePath}${path}`
        const query = new URLSearchParams({
            systemId: String(selectedSystem.value?.systemId || ''),
            menuId: String(menu.menuId),
            pageId: String(page.pageId)
        })
        window.history.replaceState(null, '', `${routePath}?${query}`)
        setPermissionContext({
            systemId: selectedSystem.value?.systemId,
            menuId: menu.menuId,
            pageId: page.pageId
        })
    }

    function selectPage(menu: PermissionMenu, page: PermissionPage) {
        selectedPageId.value = String(page.pageId)
        updateRoute(menu, page)
    }

    function selectSystem(systemId: string | number) {
        selectedSystemId.value = String(systemId)
        selectedPageId.value = ''
        const first = firstPage()
        if (first) selectPage(first.menu, first.page)
    }

    watch(systems, (availableSystems) => {
        if (!availableSystems.length) return
        const query = new URLSearchParams(window.location.search)
        const requestedSystemId = query.get('systemId') || selectedSystemId.value
        selectedSystemId.value = availableSystems.some((system) => String(system.systemId) === requestedSystemId)
            ? requestedSystemId
            : String(availableSystems[0].systemId)
        const requestedPageId = query.get('pageId') || ''
        const requested = menus.value.flatMap((menu) => menu.pages || [])
            .find((page) => String(page.pageId) === requestedPageId)
        if (requested) {
            selectedPageId.value = String(requested.pageId)
            return
        }
        const first = firstPage()
        if (first) selectPage(first.menu, first.page)
    }, {immediate: true})

    return {systems, selectedSystem, menus, selectedItem, selectedSystemId, selectedPageId, selectSystem, selectPage}
}
