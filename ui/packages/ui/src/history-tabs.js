import { readonly, shallowRef } from 'vue';
function storageAvailable() {
    return typeof sessionStorage !== 'undefined';
}
export function createHistoryTabsController(storageKey) {
    const tabs = shallowRef([]);
    // History tabs belong to the current page lifecycle. Do not restore tabs
    // after a browser refresh or a new login session.
    try {
        if (storageAvailable()) {
            sessionStorage.removeItem(storageKey);
        }
    }
    catch {
        tabs.value = [];
    }
    function persist() {
        try {
            if (storageAvailable()) {
                sessionStorage.setItem(storageKey, JSON.stringify(tabs.value));
            }
        }
        catch {
            // 存储不可用时保留内存中的页签状态。
        }
    }
    function openTab(tab) {
        const next = [...tabs.value];
        const index = next.findIndex(item => item.id === tab.id);
        if (index >= 0) {
            next.splice(index, 1, tab);
        }
        else {
            next.push(tab);
        }
        tabs.value = next;
        persist();
    }
    function removeTab(id) {
        tabs.value = tabs.value.filter(tab => tab.id !== id);
        persist();
    }
    function retainTab(id) {
        tabs.value = tabs.value.filter(tab => tab.id === id);
        persist();
    }
    function clearTabs() {
        tabs.value = [];
        persist();
    }
    return { tabs: readonly(tabs), openTab, removeTab, retainTab, clearTabs };
}
