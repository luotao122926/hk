import {computed, type Ref, shallowRef, watch} from 'vue'
import {
    getPermissionContext,
    type PermissionMenu,
    type PermissionPage,
    type PermissionResource,
    type PermissionSystem,
    setPermissionContext
} from '@hk/core'
import {getNavigationSystems} from '../../../shared/pageNavigationResources'

export interface PlatformNavigationItem {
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

function valueEquals(left: string | number | undefined, right: string | number | undefined) {
    return left != null && right != null && String(left) === String(right)
}

function normalizePath(path?: string) {
    const value = String(path || '').trim()
    if (!value) {
        return '/'
    }
    const normalized = `/${value.replace(/^\/+/, '')}`.replace(/\/+$/, '')
    return normalized || '/'
}

function basePath() {
    return normalizePath(import.meta.env.BASE_URL).replace(/\/+$/, '')
}

function pagePath(page: PermissionPage, menu?: PermissionMenu) {
    // 页面路由优先使用 path，其次使用 routeName；历史数据没有页面路由时才回退到菜单路由。
    const rawPath = String(page.path || '').trim()
    // 外部地址不能直接拼接到当前应用基路径；公共页面组件使用 routeName 作为内部路由。
    if (/^[a-z][a-z\d+\-.]*:\/\//i.test(rawPath)) {
        return normalizePath(page.routeName || '/interfaces')
    }
    return normalizePath(rawPath || page.routeName || menu?.path)
}

function relativeCurrentPath() {
    const current = normalizePath(window.location.pathname)
    const base = basePath()
    if (base && base !== '/' && (current === base || current.startsWith(`${base}/`))) {
        return normalizePath(current.slice(base.length))
    }
    return current
}

function toRoutePath(page: PermissionPage, menu?: PermissionMenu) {
    const base = basePath()
    const path = pagePath(page, menu)
    return base && base !== '/' ? `${base}${path === '/' ? '' : path}` || '/' : path
}

export function usePlatformNavigation(resource: Ref<PermissionResource | null>) {
    const selectedSystemId = shallowRef('')
    const selectedPageId = shallowRef('')

    // 页面归属不限制宿主平台；可访问系统和页面完全来自权限资源。
    const systems = computed(() => getNavigationSystems(resource.value?.systems))
    const selectedSystem = computed(() => systems.value.find(
        (system) => valueEquals(system.systemId, selectedSystemId.value)
    ) || systems.value[0])
    const menus = computed(() => selectedSystem.value?.menus || [])
    const pageEntries = computed<PlatformNavigationItem[]>(() => {
        const system = selectedSystem.value
        if (!system) {
            return []
        }
        return flattenMenus(system.menus || []).flatMap((menu) =>
            flattenPages(menu.pages || []).map((page) => ({system, menu, page}))
        )
    })
    const selectedItem = computed(() =>
        pageEntries.value.find((entry) => valueEquals(entry.page.pageId, selectedPageId.value)) || null
    )

    function writeRoute(item: PlatformNavigationItem) {
        const routePath = toRoutePath(item.page, item.menu)
        // 页面地址只暴露业务路由名称，资源 ID 保存在权限上下文中。
        if (window.location.pathname !== routePath) {
            window.history.replaceState(null, '', routePath)
        }
        setPermissionContext({
            systemId: item.system.systemId,
            menuId: item.menu.menuId,
            pageId: item.page.pageId
        })
    }

    function activate(item: PlatformNavigationItem) {
        selectedSystemId.value = String(item.system.systemId)
        selectedPageId.value = String(item.page.pageId)
        writeRoute(item)
        return item
    }

    function firstPage(system = selectedSystem.value): PlatformNavigationItem | null {
        if (!system) {
            return null
        }
        const menu = flattenMenus(system.menus || []).find((entry) => (entry.pages || []).length > 0)
        const page = menu && flattenPages(menu.pages || [])[0]
        return menu && page ? {system, menu, page} : null
    }

    function selectPage(menu: PermissionMenu, page: PermissionPage) {
        const item = pageEntries.value.find((entry) =>
            valueEquals(entry.menu.menuId, menu.menuId) && valueEquals(entry.page.pageId, page.pageId)
        )
        if (!item) {
            return false
        }
        activate(item)
        return true
    }

    function selectSystem(systemId: string | number) {
        const system = systems.value.find((item) => valueEquals(item.systemId, systemId))
        if (!system) {
            return false
        }
        selectedSystemId.value = String(system.systemId)
        const first = firstPage(system)
        if (!first) {
            selectedPageId.value = ''
            setPermissionContext({systemId: system.systemId, menuId: undefined, pageId: undefined})
            return true
        }
        activate(first)
        return true
    }

    function selectPageContext(systemId: string | number, menuId: string | number, pageId: string | number) {
        const system = systems.value.find((item) => valueEquals(item.systemId, systemId))
        if (!system) {
            return false
        }
        const menu = flattenMenus(system.menus || []).find((item) => valueEquals(item.menuId, menuId))
        const page = menu && flattenPages(menu.pages || []).find((item) => valueEquals(item.pageId, pageId))
        if (!menu || !page) {
            return false
        }
        activate({system, menu, page})
        return true
    }

    function synchronizeSelection(availableSystems: PermissionSystem[]) {
        if (!availableSystems.length) {
            selectedSystemId.value = ''
            selectedPageId.value = ''
            return
        }

        const context = getPermissionContext()
        const contextSystem = availableSystems.find((system) => valueEquals(system.systemId, context.systemId))
        const system = contextSystem
            || availableSystems.find((item) => valueEquals(item.systemId, selectedSystemId.value))
            || availableSystems[0]
        selectedSystemId.value = String(system.systemId)

        const currentPath = relativeCurrentPath()
        const entries = pageEntries.value
        const requested = entries.find((item) => pagePath(item.page, item.menu) === currentPath)
        const contextual = contextSystem && valueEquals(contextSystem.systemId, system.systemId)
            ? entries.find((item) =>
                valueEquals(item.menu.menuId, context.menuId) && valueEquals(item.page.pageId, context.pageId)
            )
            : undefined
        const next = requested || contextual || firstPage(system)
        if (next) {
            // 不重复改写同一个地址，避免页面初始化时产生额外导航副作用。
            const previous = selectedItem.value
            selectedPageId.value = String(next.page.pageId)
            if (
                !previous
                || !valueEquals(previous.system.systemId, next.system.systemId)
                || !valueEquals(previous.menu.menuId, next.menu.menuId)
                || !valueEquals(previous.page.pageId, next.page.pageId)
                || relativeCurrentPath() !== pagePath(next.page, next.menu)
            ) {
                writeRoute(next)
            }
        } else {
            selectedPageId.value = ''
        }
    }

    watch(systems, synchronizeSelection, {immediate: true})

    return {
        systems,
        selectedSystem,
        menus,
        pageEntries,
        selectedItem,
        selectedSystemId,
        selectedPageId,
        selectSystem,
        selectPage,
        selectPageContext
    }
}
