import {readonly, shallowRef} from 'vue'
import type {RouteLocationNormalizedLoaded} from 'vue-router'
import {createHistoryTabsController} from '@hk/ui'

const STORAGE_KEY = 'hk-system-history-tabs'

export interface SystemHistoryTab {
    id: string
    title: string
    fullPath: string
}

const historyController = createHistoryTabsController(STORAGE_KEY)
const historyTabs = shallowRef<SystemHistoryTab[]>([])

function syncTabs() {
    historyTabs.value = historyController.tabs.value
        .filter((tab): tab is typeof tab & { path: string } => typeof tab.path === 'string')
        .map(tab => ({id: tab.id, title: tab.title, fullPath: tab.path}))
}

syncTabs()

export function clearSystemHistoryTabs() {
    historyController.clearTabs()
    historyTabs.value = []
}

export function getSystemHistoryTabId(route: Pick<RouteLocationNormalizedLoaded, 'name' | 'path'>) {
    return route.name ? `route:${String(route.name)}` : `path:${route.path}`
}

export function useSystemHistoryTabs() {
    function rememberRoute(route: RouteLocationNormalizedLoaded) {
        const title = String(route.meta.title || '').trim()
        if (!title) {
            return null
        }

        const tab: SystemHistoryTab & { path: string } = {
            id: getSystemHistoryTabId(route),
            title,
            fullPath: route.fullPath,
            path: route.fullPath
        }
        historyController.openTab(tab)
        // controller is the shared persistence boundary; mirror its value for the legacy API.
        syncTabs()
        return tab
    }

    function removeTab(tabId: string) {
        historyController.removeTab(tabId)
        syncTabs()
    }

    function retainTab(tabId: string) {
        historyController.retainTab(tabId)
        syncTabs()
    }

    function clearTabs() {
        historyController.clearTabs()
        historyTabs.value = []
    }

    return {
        tabs: readonly(historyTabs),
        rememberRoute,
        removeTab,
        retainTab,
        clearTabs
    }
}
