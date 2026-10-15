import { computed, onMounted, shallowRef, toRef, watch } from 'vue';
import { useTenantContext } from '@hk/core';
import PlatformSidebar from './PlatformSidebar.vue';
import PlatformPageContextMenu from './PlatformPageContextMenu.vue';
import PlatformPageContent from './PlatformPageContent.vue';
import PlatformTenantSelect from './PlatformTenantSelect.vue';
import { HistoryTabs, WorkspaceLayout } from '@hk/ui';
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
        showBlankPage.value = true;
    }
    void tenantContext.loadTenants().catch(() => undefined);
    void favorites.loadFavorites().catch(() => undefined);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['platform-header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-content']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__body']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state--loading']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state--loading']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state--loading']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state--loading']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-header__actions']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-content']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-header__actions']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__header']} */ ;
const __VLS_0 = {}.WorkspaceLayout;
/** @type {[typeof __VLS_components.WorkspaceLayout, typeof __VLS_components.WorkspaceLayout, ]} */ ;
// @ts-ignore
WorkspaceLayout;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    ...{ 'onLogout': {} },
    title: (__VLS_ctx.pageTitle),
    userAvatar: (__VLS_ctx.profile?.avatar),
    userHref: (__VLS_ctx.systemProfileHref),
    userId: (__VLS_ctx.profile?.userId),
    userLabel: (__VLS_ctx.profile?.nickName || __VLS_ctx.profile?.userName || '用户'),
}));
const __VLS_2 = __VLS_1({
    ...{ 'onLogout': {} },
    title: (__VLS_ctx.pageTitle),
    userAvatar: (__VLS_ctx.profile?.avatar),
    userHref: (__VLS_ctx.systemProfileHref),
    userId: (__VLS_ctx.profile?.userId),
    userLabel: (__VLS_ctx.profile?.nickName || __VLS_ctx.profile?.userName || '用户'),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_4;
let __VLS_5;
const __VLS_6 = ({ logout: {} },
    { onLogout: (...[$event]) => {
            __VLS_ctx.emit('logout');
            // @ts-ignore
            [pageTitle, profile, profile, profile, profile, systemProfileHref, emit,];
        } });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_3.slots;
{
    const { sidebar: __VLS_9 } = __VLS_3.slots;
    /** @type {[typeof PlatformSidebar, ]} */ ;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(PlatformSidebar, new PlatformSidebar({
        ...{ 'onSelectPage': {} },
        ...{ 'onFavoriteContextmenu': {} },
        ...{ 'onSelectFavorite': {} },
        ...{ 'onSelectSystem': {} },
        collapsed: (__VLS_ctx.sidebarCollapsed),
        favorites: (__VLS_ctx.favorites.favorites.value),
        favoritesLoading: (__VLS_ctx.favorites.loading.value),
        menus: (__VLS_ctx.navigation.menus.value),
        selectedPageId: (__VLS_ctx.navigation.selectedPageId.value),
        selectedSystemId: (__VLS_ctx.navigation.selectedSystemId.value),
        systems: (__VLS_ctx.navigation.systems.value),
    }));
    const __VLS_11 = __VLS_10({
        ...{ 'onSelectPage': {} },
        ...{ 'onFavoriteContextmenu': {} },
        ...{ 'onSelectFavorite': {} },
        ...{ 'onSelectSystem': {} },
        collapsed: (__VLS_ctx.sidebarCollapsed),
        favorites: (__VLS_ctx.favorites.favorites.value),
        favoritesLoading: (__VLS_ctx.favorites.loading.value),
        menus: (__VLS_ctx.navigation.menus.value),
        selectedPageId: (__VLS_ctx.navigation.selectedPageId.value),
        selectedSystemId: (__VLS_ctx.navigation.selectedSystemId.value),
        systems: (__VLS_ctx.navigation.systems.value),
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({ selectPage: {} },
        { onSelectPage: (__VLS_ctx.selectPage) });
    const __VLS_16 = ({ favoriteContextmenu: {} },
        { onFavoriteContextmenu: (__VLS_ctx.openFavoriteContextMenu) });
    const __VLS_17 = ({ selectFavorite: {} },
        { onSelectFavorite: (__VLS_ctx.selectFavorite) });
    const __VLS_18 = ({ selectSystem: {} },
        { onSelectSystem: (__VLS_ctx.handleSystemChange) });
    // @ts-ignore
    [sidebarCollapsed, favorites, favorites, navigation, navigation, navigation, navigation, selectPage, openFavoriteContextMenu, selectFavorite, handleSystemChange,];
    var __VLS_12;
}
{
    const { 'header-actions': __VLS_20 } = __VLS_3.slots;
    /** @type {[typeof PlatformTenantSelect, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(PlatformTenantSelect, new PlatformTenantSelect({
        ...{ 'onChange': {} },
        errorMessage: (__VLS_ctx.tenantContext.errorMessage.value),
        loading: (__VLS_ctx.tenantContext.loading.value),
        modelValue: (__VLS_ctx.tenantContext.currentTenantId.value),
        tenants: (__VLS_ctx.tenantContext.tenants.value),
    }));
    const __VLS_22 = __VLS_21({
        ...{ 'onChange': {} },
        errorMessage: (__VLS_ctx.tenantContext.errorMessage.value),
        loading: (__VLS_ctx.tenantContext.loading.value),
        modelValue: (__VLS_ctx.tenantContext.currentTenantId.value),
        tenants: (__VLS_ctx.tenantContext.tenants.value),
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    let __VLS_24;
    let __VLS_25;
    const __VLS_26 = ({ change: {} },
        { onChange: (__VLS_ctx.handleTenantChange) });
    // @ts-ignore
    [tenantContext, tenantContext, tenantContext, tenantContext, handleTenantChange,];
    var __VLS_23;
}
{
    const { tabs: __VLS_28 } = __VLS_3.slots;
    const __VLS_29 = {}.HistoryTabs;
    /** @type {[typeof __VLS_components.HistoryTabs, ]} */ ;
    // @ts-ignore
    HistoryTabs;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(__VLS_29, new __VLS_29({
        ...{ 'onAction': {} },
        ...{ 'onClose': {} },
        ...{ 'onHome': {} },
        ...{ 'onSelect': {} },
        activeId: (__VLS_ctx.history.activeId.value),
        tabs: (__VLS_ctx.history.tabs.value),
    }));
    const __VLS_31 = __VLS_30({
        ...{ 'onAction': {} },
        ...{ 'onClose': {} },
        ...{ 'onHome': {} },
        ...{ 'onSelect': {} },
        activeId: (__VLS_ctx.history.activeId.value),
        tabs: (__VLS_ctx.history.tabs.value),
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({ action: {} },
        { onAction: (__VLS_ctx.handleTabAction) });
    const __VLS_36 = ({ close: {} },
        { onClose: (__VLS_ctx.closeTab) });
    const __VLS_37 = ({ home: {} },
        { onHome: (__VLS_ctx.handleHistoryHome) });
    const __VLS_38 = ({ select: {} },
        { onSelect: (__VLS_ctx.selectTab) });
    // @ts-ignore
    [history, history, handleTabAction, closeTab, handleHistoryHome, selectTab,];
    var __VLS_32;
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "platform-content" },
});
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        'aria-live': "polite",
        ...{ class: "platform-state platform-state--loading" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
}
else if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "platform-state is-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
if (!__VLS_ctx.showBlankPage && __VLS_ctx.navigation.selectedItem.value && __VLS_ctx.hasMappedPage) {
    // @ts-ignore
    [navigation, showBlankPage, hasMappedPage,];
    /** @type {[typeof PlatformPageContent, ]} */ ;
    // @ts-ignore
    const __VLS_40 = __VLS_asFunctionalComponent(PlatformPageContent, new PlatformPageContent({
        key: (__VLS_ctx.selectedPageContextKey),
        menuId: (__VLS_ctx.navigation.selectedItem.value.menu.menuId),
        page: (__VLS_ctx.navigation.selectedItem.value.page),
        systemId: (__VLS_ctx.navigation.selectedSystem.value?.systemId),
    }));
    const __VLS_41 = __VLS_40({
        key: (__VLS_ctx.selectedPageContextKey),
        menuId: (__VLS_ctx.navigation.selectedItem.value.menu.menuId),
        page: (__VLS_ctx.navigation.selectedItem.value.page),
        systemId: (__VLS_ctx.navigation.selectedSystem.value?.systemId),
    }, ...__VLS_functionalComponentArgsRest(__VLS_40));
    // @ts-ignore
    [navigation, navigation, navigation, selectedPageContextKey,];
}
else if (!__VLS_ctx.showBlankPage && __VLS_ctx.navigation.selectedItem.value) {
    // @ts-ignore
    [navigation, showBlankPage,];
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        ...{ class: "platform-page" },
    });
    __VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
        ...{ class: "platform-page__header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    (__VLS_ctx.navigation.selectedItem.value.menu.name);
    // @ts-ignore
    [navigation,];
    __VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
    (__VLS_ctx.navigation.selectedItem.value.page.name);
    // @ts-ignore
    [navigation,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.navigation.selectedSystem.value?.name);
    // @ts-ignore
    [navigation,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "platform-page__body" },
    });
    /** @type {[typeof PlatformPageContent, ]} */ ;
    // @ts-ignore
    const __VLS_44 = __VLS_asFunctionalComponent(PlatformPageContent, new PlatformPageContent({
        key: (__VLS_ctx.selectedPageContextKey),
        menuId: (__VLS_ctx.navigation.selectedItem.value.menu.menuId),
        page: (__VLS_ctx.navigation.selectedItem.value.page),
        systemId: (__VLS_ctx.navigation.selectedSystem.value?.systemId),
    }));
    const __VLS_45 = __VLS_44({
        key: (__VLS_ctx.selectedPageContextKey),
        menuId: (__VLS_ctx.navigation.selectedItem.value.menu.menuId),
        page: (__VLS_ctx.navigation.selectedItem.value.page),
        systemId: (__VLS_ctx.navigation.selectedSystem.value?.systemId),
    }, ...__VLS_functionalComponentArgsRest(__VLS_44));
    // @ts-ignore
    [navigation, navigation, navigation, selectedPageContextKey,];
}
else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "platform-state" },
    });
}
/** @type {[typeof PlatformPageContextMenu, ]} */ ;
// @ts-ignore
const __VLS_48 = __VLS_asFunctionalComponent(PlatformPageContextMenu, new PlatformPageContextMenu({
    ...{ 'onAction': {} },
    ...{ 'onClose': {} },
    favorited: (Boolean(__VLS_ctx.favorites.findFavorite(__VLS_ctx.favoriteContext()))),
    loading: (Boolean(__VLS_ctx.favorites.mutatingKey.value)),
    open: (__VLS_ctx.contextMenu.open),
    x: (__VLS_ctx.contextMenu.x),
    y: (__VLS_ctx.contextMenu.y),
}));
const __VLS_49 = __VLS_48({
    ...{ 'onAction': {} },
    ...{ 'onClose': {} },
    favorited: (Boolean(__VLS_ctx.favorites.findFavorite(__VLS_ctx.favoriteContext()))),
    loading: (Boolean(__VLS_ctx.favorites.mutatingKey.value)),
    open: (__VLS_ctx.contextMenu.open),
    x: (__VLS_ctx.contextMenu.x),
    y: (__VLS_ctx.contextMenu.y),
}, ...__VLS_functionalComponentArgsRest(__VLS_48));
let __VLS_51;
let __VLS_52;
const __VLS_53 = ({ action: {} },
    { onAction: (__VLS_ctx.toggleFavorite) });
const __VLS_54 = ({ close: {} },
    { onClose: (__VLS_ctx.closeFavoriteContextMenu) });
// @ts-ignore
[favorites, favorites, favoriteContext, contextMenu, contextMenu, contextMenu, toggleFavorite, closeFavoriteContextMenu,];
var __VLS_50;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['platform-content']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state--loading']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state']} */ ;
/** @type {__VLS_StyleScopedClasses['is-error']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__header']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-page__body']} */ ;
/** @type {__VLS_StyleScopedClasses['platform-state']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
