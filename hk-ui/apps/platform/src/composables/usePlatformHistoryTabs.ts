import {computed, shallowRef} from 'vue'
import {createHistoryTabsController, type HistoryTab} from '@hk/ui'

export interface PlatformTabContext {
    systemId: string | number
    menuId: string | number
    pageId: string | number
    title: string
}

const controller = createHistoryTabsController('hk-platform-history-tabs')
const activeId = shallowRef('')

function tabId(context: Pick<PlatformTabContext, 'systemId' | 'menuId' | 'pageId'>) {
    return `platform:${context.systemId}:${context.menuId}:${context.pageId}`
}

export function usePlatformHistoryTabs() {
    function openPage(context: PlatformTabContext) {
        const tab: HistoryTab = {
            id: tabId(context),
            key: `${context.systemId}:${context.menuId}:${context.pageId}`,
            title: context.title
        }
        controller.openTab(tab)
        activeId.value = tab.id
        return tab
    }

    function activate(tab: HistoryTab) {
        activeId.value = tab.id
    }

    function switchSystem() {
        activeId.value = ''
        controller.clearTabs()
    }

    return {
        tabs: controller.tabs,
        activeId: computed(() => activeId.value),
        openPage,
        activate,
        removeTab: controller.removeTab,
        retainTab: controller.retainTab,
        clearTabs: switchSystem
    }
}
