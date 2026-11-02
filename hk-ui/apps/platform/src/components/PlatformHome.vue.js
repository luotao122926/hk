import { computed, onMounted, shallowRef, toRef, watch } from 'vue';
import { useTenantContext } from '@hk/core';
import { usePlatformNavigation } from '../composables/usePlatformNavigation';
import { usePlatformHistoryTabs } from '../composables/usePlatformHistoryTabs';
import { usePlatformFavorites } from '../composables/usePlatformFavorites';
import { hasPageComponent } from '../../../shared/pageComponentRegistry';
const SIDEBAR_COLLAPSED_KEY = 'hk-platform-sidebar-collapsed';
const props = defineProps();
const emit = defineEmits();
const navigation = usePlatformNavigation(toRef(props, 'permissionResource'));
const tenantContext = useTenantContext();
const favorites = usePlatformFavorites();
const history = usePlatformHistoryTabs();
const showBlankPage = shallowRef(false);
const sidebarCollapsed = shallowRef(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === 'true');
const contextMenu = shallowRef({ open: false, x: 0, y: 0, systemId: '', menuId: '', pageId: '' });
const pageTitle = computed(() => navigation.selectedItem.value?.page.name
    || navigation.selectedSystem.value?.name
    || '业务工作台');
const hasMappedPage = computed(() => Boolean(navigation.selectedItem.value && hasPageComponent(navigation.selectedItem.value.page)));
const systemProfileHref = computed(() => `${(import.meta.env.VITE_SYSTEM_APP_ORIGIN || '/hk/system').replace(/\/$/, '')}/profile/info`);
const selectedPageContextKey = computed(() => {
    const selectedItem = navigation.selectedItem.value;
    if (!selectedItem) {
        return 'empty';
    }
    return [
        navigation.selectedSystem.value?.systemId,
        selectedItem.menu.menuId,
        selectedItem.page.pageId
    ].map(value => String(value || '')).join(':');
});
function isBrowserReload() {
    const entry = performance.getEntriesByType('navigation')[0];
    return entry?.type === 'reload';
}
function handleTenantChange(tenantId) {
    if (tenantContext.selectTenant(tenantId)) {
        window.location.reload();
    }
}
function favoriteContext() {
    return {
        systemId: contextMenu.value.systemId,
        menuId: contextMenu.value.menuId,
        pageId: contextMenu.value.pageId
    };
}
function openFavoriteContextMenu(event, page) {
    contextMenu.value = {
        open: true,
        x: Math.max(8, Math.min(event.clientX, window.innerWidth - 184)),
        y: Math.max(8, Math.min(event.clientY, window.innerHeight - 52)),
        systemId: String(page.systemId),
        menuId: String(page.menuId),
        pageId: String(page.pageId)
    };
}
function closeFavoriteContextMenu() {
    contextMenu.value = { ...contextMenu.value, open: false };
}
async function toggleFavorite() {
    try {
        await favorites.toggleFavorite(favoriteContext());
    }
    finally {
        closeFavoriteContextMenu();
    }
}
function selectFavorite(favorite) {
    showBlankPage.value = false;
    navigation.selectPageContext(favorite.systemId, favorite.menuId, favorite.pageId);
    history.openPage({
        systemId: favorite.systemId,
        menuId: favorite.menuId,
        pageId: favorite.pageId,
        title: favorite.pageName
    });
}
function selectPage(menu, page) {
    showBlankPage.value = false;
    navigation.selectPage(menu, page);
    history.openPage({
        systemId: navigation.selectedSystem.value?.systemId || '',
        menuId: menu.menuId,
        pageId: page.pageId,
        title: page.name
    });
}
function selectTab(tab) {
    showBlankPage.value = false;
    const [systemId, menuId, pageId] = String(tab.key || '').split(':');
    navigation.selectPageContext(systemId, menuId, pageId);
    history.activate(tab);
}
function closeTab(tab) {
    history.removeTab(tab.id);
    if (tab.id === history.activeId.value) {
        const replacement = history.tabs.value.at(-1);
        if (replacement) {
            selectTab(replacement);
            return;
        }
        // The last tab was closed: leave the closed page and show the platform
        // home state without selecting a page that would be remembered again.
        showBlankPage.value = true;
    }
}
function handleTabAction(action, tab) {
    if (action === 'close-current' && tab) {
        closeTab(tab);
    }
    else if (action === 'close-others' && tab) {
        history.retainTab(tab.id);
        history.activate(tab);
    }
    else if (action === 'close-all') {
        history.clearTabs();
        showBlankPage.value = true;
    }
}
function handleSystemChange(systemId) {
    showBlankPage.value = false;
    history.clearTabs();
    navigation.selectSystem(systemId);
}
function handleHistoryHome() {
    const systemId = navigation.selectedSystem.value?.systemId;
    if (systemId == null) {
        return;
    }
    showBlankPage.value = false;
    navigation.selectSystem(systemId);
}
watch(sidebarCollapsed, (collapsed) => {
    localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(collapsed));
});
watch(() => navigation.selectedItem.value, (item) => {
    if (!item || showBlankPage.value) {
        return;
    }
    history.openPage({
        systemId: navigation.selectedSystem.value?.systemId || '',
        menuId: item.menu.menuId,
        pageId: item.page.pageId,
        title: item.page.name
    });
}, { flush: 'post' });
onMounted(() => {
    if (isBrowserReload()) {
        history.clearTabs();
    }
    const item = navigation.selectedItem.value;
    if (item) {
        // 刷新只清理历史标签，当前已授权路由作为本次访问重新打开。
        history.openPage({
            systemId: item.system.systemId,
            menuId: item.menu.menuId,
            pageId: item.page.pageId,
            title: item.page.name
        });
    }
    void tenantContext.loadTenants().catch(() => undefined);
    void favorites.loadFavorites().catch(() => undefined);
});
