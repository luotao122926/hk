import {readonly, shallowRef} from 'vue'
import type {RouteLocationNormalizedLoaded} from 'vue-router'

const STORAGE_KEY = 'hk-system-history-tabs'

export interface SystemHistoryTab {
    id: string
    title: string
    fullPath: string
}

function readStoredTabs(): SystemHistoryTab[] {
    try {
        const storedValue = sessionStorage.getItem(STORAGE_KEY)
        if (!storedValue) return []
        const parsedValue = JSON.parse(storedValue)
        if (!Array.isArray(parsedValue)) return []
        return parsedValue.filter((item): item is SystemHistoryTab => (
            typeof item?.id === 'string'
            && typeof item?.title === 'string'
            && typeof item?.fullPath === 'string'
        ))
    } catch {
        return []
    }
}

const historyTabs = shallowRef<SystemHistoryTab[]>(readStoredTabs())

function persistTabs() {
    try {
        sessionStorage.setItem(STORAGE_KEY, JSON.stringify(historyTabs.value))
    } catch {
        // The tab bar remains usable when browser storage is unavailable.
    }
}

export function clearSystemHistoryTabs() {
    historyTabs.value = []
    persistTabs()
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
        const currentIndex = historyTabs.value.findIndex((item) => item.id === tab.id)
        const nextTabs = [...historyTabs.value]
        if (currentIndex >= 0) {
            nextTabs.splice(currentIndex, 1, tab)
        } else {
            nextTabs.push(tab)
        }
        historyTabs.value = nextTabs
        persistTabs()
        return tab
    }

    function removeTab(tabId: string) {
        historyTabs.value = historyTabs.value.filter((item) => item.id !== tabId)
        persistTabs()
    }

    function retainTab(tabId: string) {
        historyTabs.value = historyTabs.value.filter((item) => item.id === tabId)
        persistTabs()
    }

    function clearTabs() {
        clearSystemHistoryTabs()
    }

    return {
        tabs: readonly(historyTabs),
        rememberRoute,
        removeTab,
        retainTab,
        clearTabs
    }
}
