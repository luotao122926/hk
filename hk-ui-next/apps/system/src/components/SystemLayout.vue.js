/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, provide, reactive, shallowRef, watch } from 'vue';
import { RouterView, useRoute } from 'vue-router';
import { getPermissionContext, getUserProfile, usePagePermissions } from '@hk/core';
import { logout } from '@hk/core/auth';
import PermissionSidebar from './PermissionSidebar.vue';
import SystemHistoryTabs from './SystemHistoryTabs.vue';
import { clearSystemHistoryTabs, getSystemHistoryTabId } from '../composables/useSystemHistoryTabs';
import { vSystemTableTruncate } from '../directives/systemTableTruncate';
import { vSystemTableLayout } from '../directives/systemTableLayout';
import { vSystemTableSort } from '../directives/systemTableSort';
import { vSystemColumnAccess } from '../directives/systemColumnAccess';
import { SYSTEM_BUTTON_ACCESS_KEY, vSystemButtonAccess } from '../directives/systemButtonAccess';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { resolveAssociationColumnCodes } from '../composables/systemAssociationColumns';
import { WorkspaceLayout } from '@hk/ui';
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
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-shell']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-shell']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-shell']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-layout']} */ ;
/** @type {__VLS_StyleScopedClasses['system-layout']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-main']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header']} */ ;
/** @type {__VLS_StyleScopedClasses['system-header__actions']} */ ;
const __VLS_0 = {}.WorkspaceLayout;
/** @type {[typeof __VLS_components.WorkspaceLayout, typeof __VLS_components.WorkspaceLayout, ]} */ ;
// @ts-ignore
WorkspaceLayout;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    ...{ 'onLogout': {} },
    title: (__VLS_ctx.pageTitle),
    userAvatar: (__VLS_ctx.profile?.avatar),
    userHref: (__VLS_ctx.profileHref),
    userId: (__VLS_ctx.profile?.userId),
    userLabel: (__VLS_ctx.profile?.nickName || __VLS_ctx.profile?.userName || '用户'),
}));
const __VLS_2 = __VLS_1({
    ...{ 'onLogout': {} },
    title: (__VLS_ctx.pageTitle),
    userAvatar: (__VLS_ctx.profile?.avatar),
    userHref: (__VLS_ctx.profileHref),
    userId: (__VLS_ctx.profile?.userId),
    userLabel: (__VLS_ctx.profile?.nickName || __VLS_ctx.profile?.userName || '用户'),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_4;
let __VLS_5;
const __VLS_6 = ({ logout: {} },
    { onLogout: (__VLS_ctx.handleLogout) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_3.slots;
// @ts-ignore
[pageTitle, profile, profile, profile, profile, profileHref, handleLogout,];
{
    const { sidebar: __VLS_9 } = __VLS_3.slots;
    /** @type {[typeof PermissionSidebar, ]} */ ;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(PermissionSidebar, new PermissionSidebar({
        collapsed: (__VLS_ctx.sidebarCollapsed),
    }));
    const __VLS_11 = __VLS_10({
        collapsed: (__VLS_ctx.sidebarCollapsed),
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    // @ts-ignore
    [sidebarCollapsed,];
}
{
    const { tabs: __VLS_14 } = __VLS_3.slots;
    /** @type {[typeof SystemHistoryTabs, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemHistoryTabs, new SystemHistoryTabs({
        ...{ 'onInvalidate': {} },
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onInvalidate': {} },
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ invalidate: {} },
        { onInvalidate: (__VLS_ctx.invalidateRouteViews) });
    // @ts-ignore
    [invalidateRouteViews,];
    var __VLS_17;
}
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{ onSystemTableSortChange: (__VLS_ctx.handleTableSortChange) },
    ...{ class: "system-content" },
});
__VLS_asFunctionalDirective(__VLS_directives.vSystemButtonAccess)(null, { ...__VLS_directiveBindingRestFields, value: (__VLS_ctx.buttonAccess) }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemColumnAccess)(null, { ...__VLS_directiveBindingRestFields, value: (__VLS_ctx.columnAccess) }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableLayout)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableSort)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableTruncate)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
// @ts-ignore
[handleTableSortChange, vSystemButtonAccess, buttonAccess, vSystemColumnAccess, columnAccess, vSystemTableLayout, vSystemTableSort, vSystemTableTruncate,];
const __VLS_22 = {}.RouterView;
/** @type {[typeof __VLS_components.RouterView, typeof __VLS_components.RouterView, ]} */ ;
// @ts-ignore
RouterView;
// @ts-ignore
const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({}));
const __VLS_24 = __VLS_23({}, ...__VLS_functionalComponentArgsRest(__VLS_23));
{
    const { default: __VLS_26 } = __VLS_25.slots;
    const [{ Component }] = __VLS_getSlotParameters(__VLS_26);
    const __VLS_27 = {}.Transition;
    /** @type {[typeof __VLS_components.Transition, typeof __VLS_components.Transition, ]} */ ;
    // @ts-ignore
    Transition;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent(__VLS_27, new __VLS_27({
        mode: "out-in",
        name: "system-page",
    }));
    const __VLS_29 = __VLS_28({
        mode: "out-in",
        name: "system-page",
    }, ...__VLS_functionalComponentArgsRest(__VLS_28));
    const { default: __VLS_31 } = __VLS_30.slots;
    const __VLS_32 = {}.KeepAlive;
    /** @type {[typeof __VLS_components.KeepAlive, typeof __VLS_components.KeepAlive, ]} */ ;
    // @ts-ignore
    KeepAlive;
    // @ts-ignore
    const __VLS_33 = __VLS_asFunctionalComponent(__VLS_32, new __VLS_32({
        max: (50),
    }));
    const __VLS_34 = __VLS_33({
        max: (50),
    }, ...__VLS_functionalComponentArgsRest(__VLS_33));
    const { default: __VLS_36 } = __VLS_35.slots;
    const __VLS_37 = ((Component));
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(__VLS_37, new __VLS_37({
        key: (__VLS_ctx.routeViewKey),
    }));
    const __VLS_39 = __VLS_38({
        key: (__VLS_ctx.routeViewKey),
    }, ...__VLS_functionalComponentArgsRest(__VLS_38));
    // @ts-ignore
    [routeViewKey,];
    var __VLS_35;
    var __VLS_30;
    __VLS_25.slots['' /* empty slot name completion */];
}
var __VLS_25;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
