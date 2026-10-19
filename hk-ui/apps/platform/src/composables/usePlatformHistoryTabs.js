import { computed, shallowRef } from 'vue';
import { createHistoryTabsController } from '@hk/ui';
const controller = createHistoryTabsController('hk-platform-history-tabs');
const activeId = shallowRef('');
function tabId(context) {
    return `platform:${context.systemId}:${context.menuId}:${context.pageId}`;
}
export function usePlatformHistoryTabs() {
    function openPage(context) {
        const tab = {
            id: tabId(context),
            key: `${context.systemId}:${context.menuId}:${context.pageId}`,
            title: context.title
        };
        controller.openTab(tab);
        activeId.value = tab.id;
        return tab;
    }
    function activate(tab) {
        activeId.value = tab.id;
    }
    function switchSystem() {
        activeId.value = '';
        controller.clearTabs();
    }
    return {
        tabs: controller.tabs,
        activeId: computed(() => activeId.value),
        openPage,
        activate,
        removeTab: controller.removeTab,
        retainTab: controller.retainTab,
        clearTabs: switchSystem
    };
}
