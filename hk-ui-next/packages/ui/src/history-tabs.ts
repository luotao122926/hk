import {readonly, shallowRef, type Ref} from 'vue'

export interface HistoryTab {
    id: string
    title: string
    /** 页面上下文标识，业务平台使用 systemId:menuId:pageId。 */
    key?: string
    path?: string
}

export type HistoryTabAction = 'refresh' | 'close-current' | 'close-others' | 'close-all'

export interface HistoryTabsController {
    tabs: Readonly<Ref<readonly HistoryTab[]>>
    openTab: (tab: HistoryTab) => void
    removeTab: (id: string) => void
    retainTab: (id: string) => void
    clearTabs: () => void
}

function storageAvailable() {
    return typeof sessionStorage !== 'undefined'
}

export function createHistoryTabsController(storageKey: string): HistoryTabsController {
    const tabs = shallowRef<HistoryTab[]>([])

    try {
        const stored = storageAvailable() ? sessionStorage.getItem(storageKey) : null
        const parsed = stored ? JSON.parse(stored) : []
        if (Array.isArray(parsed)) {
            tabs.value = parsed.filter((item): item is HistoryTab =>
                typeof item?.id === 'string' && typeof item?.title === 'string'
                && (item.path === undefined || typeof item.path === 'string')
                && (item.key === undefined || typeof item.key === 'string'))
        }
    } catch {
        tabs.value = []
    }

    function persist() {
        try {
            if (storageAvailable()) sessionStorage.setItem(storageKey, JSON.stringify(tabs.value))
        } catch {
            // 存储不可用时保留内存中的页签状态。
        }
    }

    function openTab(tab: HistoryTab) {
        const next = [...tabs.value]
        const index = next.findIndex(item => item.id === tab.id)
        if (index >= 0) next.splice(index, 1, tab)
        else next.push(tab)
        tabs.value = next
        persist()
    }

    function removeTab(id: string) {
        tabs.value = tabs.value.filter(tab => tab.id !== id)
        persist()
    }

    function retainTab(id: string) {
        tabs.value = tabs.value.filter(tab => tab.id === id)
        persist()
    }

    function clearTabs() {
        tabs.value = []
        persist()
    }

    return {tabs: readonly(tabs), openTab, removeTab, retainTab, clearTabs}
}
