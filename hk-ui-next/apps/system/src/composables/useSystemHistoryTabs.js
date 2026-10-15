import { readonly, shallowRef } from 'vue';
import { createHistoryTabsController } from '@hk/ui';
const STORAGE_KEY = 'hk-system-history-tabs';
const historyController = createHistoryTabsController(STORAGE_KEY);
const historyTabs = shallowRef([]);
function syncTabs() {
    historyTabs.value = historyController.tabs.value
        .filter((tab) => typeof tab.path === 'string')
        .map(tab => ({ id: tab.id, title: tab.title, fullPath: tab.path }));
}
syncTabs();
export function clearSystemHistoryTabs() {
    historyController.clearTabs();
    historyTabs.value = [];
}
export function getSystemHistoryTabId(route) {
    return route.name ? `route:${String(route.name)}` : `path:${route.path}`;
}
export function useSystemHistoryTabs() {
    function rememberRoute(route) {
        const title = String(route.meta.title || '').trim();
        if (!title) {
            return null;
        }
        const tab = {
            id: getSystemHistoryTabId(route),
            title,
            fullPath: route.fullPath,
            path: route.fullPath
        };
        historyController.openTab(tab);
        // controller is the shared persistence boundary; mirror its value for the legacy API.
        syncTabs();
        return tab;
    }
    function removeTab(tabId) {
        historyController.removeTab(tabId);
        syncTabs();
    }
    function retainTab(tabId) {
        historyController.retainTab(tabId);
        syncTabs();
    }
    function clearTabs() {
        historyController.clearTabs();
        historyTabs.value = [];
    }
    return {
        tabs: readonly(historyTabs),
        rememberRoute,
        removeTab,
        retainTab,
        clearTabs
    };
}
