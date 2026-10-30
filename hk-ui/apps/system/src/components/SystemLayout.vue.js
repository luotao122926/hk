import { computed, provide, reactive, shallowRef, watch } from 'vue';
import { useRoute } from 'vue-router';
import { getPermissionContext, getUserProfile, usePagePermissions } from '@hk/core';
import { logout } from '@hk/core/auth';
import { clearSystemHistoryTabs, getSystemHistoryTabId } from '../composables/useSystemHistoryTabs';
import { SYSTEM_BUTTON_ACCESS_KEY } from '../directives/systemButtonAccess';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { resolveAssociationColumnCodes } from '../composables/systemAssociationColumns';
const SIDEBAR_COLLAPSED_KEY = 'hk-system-sidebar-collapsed';
const route = useRoute();
const profile = getUserProfile();
const profileHref = `${import.meta.env.BASE_URL.replace(/\/$/, '')}/profile/info`;
const pagePermissions = usePagePermissions();
const pageTitle = computed(() => route.meta.title || '系统工作台');
const sidebarCollapsed = shallowRef(localStorage.getItem(SIDEBAR_COLLAPSED_KEY) === 'true');
const routeViewVersions = reactive({});
const routeViewKey = computed(() => {
    const tabId = getSystemHistoryTabId(route);
    return `${route.path}:${routeViewVersions[tabId] || 0}`;
});
const showAssociationColumnsInTable = computed(() => ['buttons', 'columns'].includes(String(route.name || '')));
const associationColumnCodes = computed(() => resolveAssociationColumnCodes(pagePermissions.columns.value, route.name));
const columnAccess = computed(() => ({
    columns: pagePermissions.columns.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.columnUnrestricted.value,
    showAssociationColumnsInTable: showAssociationColumnsInTable.value,
    associationColumnCodes: associationColumnCodes.value
}));
const buttonAccess = computed(() => ({
    buttonIds: pagePermissions.buttonIds.value,
    buttons: pagePermissions.buttons.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.unrestricted.value
}));
provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess);
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
    columns: pagePermissions.columns.value,
    columnCodes: pagePermissions.columnCodes.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.columnUnrestricted.value,
    showAssociationColumnsInTable: showAssociationColumnsInTable.value,
    associationColumnCodes: associationColumnCodes.value
})));
watch(() => route.fullPath, () => {
    const context = getPermissionContext();
    void pagePermissions.load({
        systemId: context.systemId == null ? undefined : String(context.systemId),
        menuId: context.menuId == null ? undefined : String(context.menuId),
        pageId: context.pageId == null ? undefined : String(context.pageId)
    });
}, { immediate: true });
watch(sidebarCollapsed, (collapsed) => {
    localStorage.setItem(SIDEBAR_COLLAPSED_KEY, String(collapsed));
});
function invalidateRouteViews(tabIds) {
    tabIds.forEach((tabId) => {
        routeViewVersions[tabId] = (routeViewVersions[tabId] || 0) + 1;
    });
}
function handleTableSortChange(event) {
    const table = event.target instanceof HTMLTableElement ? event.target : null;
    const pageRoot = table?.closest('.hk-shell') || document.querySelector('.system-content');
    const searchButtons = Array.from(pageRoot?.querySelectorAll('[data-button-name="查询"]') || [])
        .filter(button => !button.disabled && button.offsetParent !== null && button.getAttribute('aria-hidden') !== 'true');
    const precedingButtons = table
        ? searchButtons.filter(button => Boolean(button.compareDocumentPosition(table) & Node.DOCUMENT_POSITION_FOLLOWING))
        : searchButtons;
    const searchButton = precedingButtons.at(-1) || searchButtons[0];
    if (searchButton) {
        searchButton.click();
        return;
    }
    invalidateRouteViews([getSystemHistoryTabId(route)]);
}
function getAuthLoginUrl() {
    const authAppOrigin = import.meta.env.VITE_AUTH_APP_ORIGIN || '/hk/auth';
    return `${authAppOrigin.replace(/\/$/, '')}/login`;
}
async function handleLogout() {
    try {
        await logout();
    }
    finally {
        clearSystemHistoryTabs();
        window.location.replace(getAuthLoginUrl());
    }
}
