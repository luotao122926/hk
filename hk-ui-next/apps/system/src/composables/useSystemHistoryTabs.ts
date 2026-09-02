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
const historyTabs = shallowRef<SystemHistoryTab[]>([...historyController.tabs.value])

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
        if (!title) return null

        const tab: SystemHistoryTab = {
            id: getSystemHistoryTabId(route),
            title,
            fullPath: route.fullPath
        }
        historyController.openTab(tab)
        // controller is the shared persistence boundary; mirror its value for the legacy API.
        historyTabs.value = [...historyController.tabs.value]
        return tab
    }

    function removeTab(tabId: string) {
        historyController.removeTab(tabId)
        historyTabs.value = [...historyController.tabs.value]
    }

    function retainTab(tabId: string) {
        historyController.retainTab(tabId)
        historyTabs.value = [...historyController.tabs.value]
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
