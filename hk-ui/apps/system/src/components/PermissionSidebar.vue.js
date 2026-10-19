/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, nextTick, onBeforeUnmount, onMounted, reactive, shallowRef} from 'vue';
import {RouterLink, useRouter} from 'vue-router';
import {SidebarCollapseButton, usePermissionSidebarTree} from '@hk/ui';
import SystemIcon from './SystemIcon.vue';
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation';
import SystemFavoritePages from './SystemFavoritePages.vue';
import SystemPageContextMenu from './SystemPageContextMenu.vue';
import {useSystemFavorites} from '../composables/useSystemFavorites';
import SystemPageSearch from './SystemPageSearch.vue';
import {getNavigationFavorites} from '../../../shared/pageNavigationResources';

const {menus, selectedSystem, isActive, load} = usePermissionNavigation();
const router = useRouter();
const collapsed = defineModel('collapsed', {default: false});
const {
    favorites,
    loading: favoritesLoading,
    loadFavorites,
    findFavorite,
    addFavorite,
    removeFavorite,
    mutatingKey
} = useSystemFavorites();
const {
    visibleMenus,
    isMenuCollapsed,
    toggleMenu,
    isPageCollapsed,
    togglePage,
    expandSearchItem
} = usePermissionSidebarTree({menus, collapsed});
const contextMenu = reactive({open: false, x: 0, y: 0, systemId: '', menuId: '', pageId: ''});
const locatedPageId = shallowRef('');
let locateTimer = null;

function pageContext(systemId, menuId, pageId) {
    return {systemId, menuId, pageId};
}

function isFavorite(systemId, menuId, pageId) {
    return Boolean(findFavorite(pageContext(systemId, menuId, pageId)));
}

function openPageContextMenu(event, systemId, menuId, pageId) {
    event.preventDefault();
    const menuWidth = 190;
    const menuHeight = 54;
    contextMenu.x = Math.max(8, Math.min(event.clientX, window.innerWidth - menuWidth - 8));
    contextMenu.y = Math.max(8, Math.min(event.clientY, window.innerHeight - menuHeight - 8));
    contextMenu.systemId = String(systemId);
    contextMenu.menuId = String(menuId);
    contextMenu.pageId = String(pageId);
    contextMenu.open = true;
}

function closePageContextMenu() {
    contextMenu.open = false;
}

function currentContext() {
    return pageContext(contextMenu.systemId, contextMenu.menuId, contextMenu.pageId);
}

async function toggleFavoriteFromContext() {
    const context = currentContext();
    try {
        if (isFavorite(context.systemId, context.menuId, context.pageId)) {
            await removeFavorite(context);
        } else {
            await addFavorite(context);
        }
        closePageContextMenu();
    } catch {
        return;
    }
}

function handleFavoriteContextMenu(event, favorite) {
    openPageContextMenu(event, favorite.systemId, favorite.menuId, favorite.pageId);
}

async function selectSearchResult(item) {
    expandSearchItem(item);
    locatedPageId.value = String(item.page.pageId);
    await router.push(permissionPageLocation(item));
    await nextTick();
    const target = Array.from(document.querySelectorAll('[data-page-id]')).find(element => element.dataset.menuId === String(item.menu.menuId)
        && element.dataset.pageId === String(item.page.pageId));
    target?.scrollIntoView({behavior: 'smooth', block: 'center'});
    if (locateTimer !== null) {
        window.clearTimeout(locateTimer);
    }
    locateTimer = window.setTimeout(() => {
        locatedPageId.value = '';
        locateTimer = null;
    }, 1600);
}

const visibleFavorites = computed(() => getNavigationFavorites(favorites.value, menus.value).filter((item) => String(item.systemId) === String(selectedSystem.value?.systemId)));
onMounted(() => {
    void Promise.allSettled([load(), loadFavorites()]);
});
onBeforeUnmount(() => {
    if (locateTimer !== null) {
        window.clearTimeout(locateTimer);
    }
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaultModels = {
    'collapsed': false,
};
const __VLS_modelEmit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['permission-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__icon']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page--active']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__icon']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['permission-submenu-enter-active']} */
;
/** @type {__VLS_StyleScopedClasses['permission-submenu-leave-active']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-submenu-enter-from']} */
;
/** @type {__VLS_StyleScopedClasses['permission-submenu-leave-to']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page-row--located']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__header']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__title']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__text']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__pages']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page-row']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
__VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
    ...{class: ({'is-collapsed': __VLS_ctx.collapsed})},
    ...{class: "permission-sidebar"},
});
// @ts-ignore
[collapsed,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "permission-sidebar__header"},
});
if (__VLS_ctx.collapsed) {
    // @ts-ignore
    [collapsed,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "permission-sidebar__mark"},
    });
} else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "permission-sidebar__system-name"},
    });
    (__VLS_ctx.selectedSystem?.name || '系统管理');
    // @ts-ignore
    [selectedSystem,];
}
const __VLS_0 = {}.SidebarCollapseButton;
/** @type {[typeof __VLS_components.SidebarCollapseButton, ]} */
;
// @ts-ignore
SidebarCollapseButton;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    collapsed: (__VLS_ctx.collapsed),
}));
const __VLS_2 = __VLS_1({
    collapsed: (__VLS_ctx.collapsed),
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
// @ts-ignore
[collapsed,];
/** @type {[typeof SystemPageSearch, ]} */
;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent(SystemPageSearch, new SystemPageSearch({
    ...{'onSelect': {}},
    collapsed: (__VLS_ctx.collapsed),
    menus: (__VLS_ctx.menus),
    system: (__VLS_ctx.selectedSystem),
}));
const __VLS_6 = __VLS_5({
    ...{'onSelect': {}},
    collapsed: (__VLS_ctx.collapsed),
    menus: (__VLS_ctx.menus),
    system: (__VLS_ctx.selectedSystem),
}, ...__VLS_functionalComponentArgsRest(__VLS_5));
let __VLS_8;
let __VLS_9;
const __VLS_10 = ({select: {}},
    {onSelect: (__VLS_ctx.selectSearchResult)});
// @ts-ignore
[collapsed, selectedSystem, menus, selectSearchResult,];
var __VLS_7;
__VLS_asFunctionalElement(__VLS_elements.nav, __VLS_elements.nav)({
    'aria-label': "系统菜单",
    ...{class: "permission-sidebar__nav"},
});
/** @type {[typeof SystemFavoritePages, ]} */
;
// @ts-ignore
const __VLS_12 = __VLS_asFunctionalComponent(SystemFavoritePages, new SystemFavoritePages({
    ...{'onContextmenu': {}},
    collapsed: (__VLS_ctx.collapsed),
    favorites: (__VLS_ctx.visibleFavorites),
    loading: (__VLS_ctx.favoritesLoading),
}));
const __VLS_13 = __VLS_12({
    ...{'onContextmenu': {}},
    collapsed: (__VLS_ctx.collapsed),
    favorites: (__VLS_ctx.visibleFavorites),
    loading: (__VLS_ctx.favoritesLoading),
}, ...__VLS_functionalComponentArgsRest(__VLS_12));
let __VLS_15;
let __VLS_16;
const __VLS_17 = ({contextmenu: {}},
    {onContextmenu: (__VLS_ctx.handleFavoriteContextMenu)});
// @ts-ignore
[collapsed, visibleFavorites, favoritesLoading, handleFavoriteContextMenu,];
var __VLS_14;
for (const [entry] of __VLS_getVForSourceType((__VLS_ctx.visibleMenus))) {
    // @ts-ignore
    [visibleMenus,];
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        key: (entry.menu.menuId),
        ...{style: ({'--permission-menu-depth': entry.depth})},
        ...{class: "permission-menu"},
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.toggleMenu(entry.menu);
                // @ts-ignore
                [toggleMenu,];
            }
        },
        'aria-expanded': (!__VLS_ctx.isMenuCollapsed(entry.menu)),
        title: (__VLS_ctx.collapsed ? entry.menu.name : undefined),
        ...{class: "permission-menu__trigger"},
        type: "button",
    });
    // @ts-ignore
    [collapsed, isMenuCollapsed,];
    /** @type {[typeof SystemIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (entry.menu.icon || entry.menu.path || entry.menu.name),
        ...{class: "permission-menu__icon"},
    }));
    const __VLS_20 = __VLS_19({
        value: (entry.menu.icon || entry.menu.path || entry.menu.name),
        ...{class: "permission-menu__icon"},
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "permission-menu__title"},
    });
    (entry.menu.name);
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: ({'is-collapsed': __VLS_ctx.isMenuCollapsed(entry.menu)})},
        ...{class: "permission-menu__chevron"},
    });
    // @ts-ignore
    [isMenuCollapsed,];
    const __VLS_23 = {}.Transition;
    /** @type {[typeof __VLS_components.Transition, typeof __VLS_components.Transition, ]} */
    ;
    // @ts-ignore
    Transition;
    // @ts-ignore
    const __VLS_24 = __VLS_asFunctionalComponent(__VLS_23, new __VLS_23({
        name: "permission-submenu",
        persisted: true,
    }));
    const __VLS_25 = __VLS_24({
        name: "permission-submenu",
        persisted: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_24));
    const {default: __VLS_27} = __VLS_26.slots;
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "permission-menu__pages"},
    });
    __VLS_asFunctionalDirective(__VLS_directives.vShow)(null, {
        ...__VLS_directiveBindingRestFields,
        value: (!__VLS_ctx.collapsed && !__VLS_ctx.isMenuCollapsed(entry.menu))
    }, null, null);
    // @ts-ignore
    [collapsed, isMenuCollapsed,];
    for (const [item] of __VLS_getVForSourceType((entry.pages))) {
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            key: (item.page.pageId),
            ...{
                class: ({
                    'permission-page-row--child': item.depth > 0,
                    'permission-page-row--located': __VLS_ctx.locatedPageId === String(item.page.pageId)
                })
            },
            'data-menu-id': (entry.menu.menuId),
            'data-page-id': (item.page.pageId),
            ...{style: ({'--permission-page-depth': item.depth})},
            ...{class: "permission-page-row"},
        });
        // @ts-ignore
        [locatedPageId,];
        const __VLS_28 = {}.RouterLink;
        /** @type {[typeof __VLS_components.RouterLink, typeof __VLS_components.RouterLink, ]} */
        ;
        // @ts-ignore
        RouterLink;
        // @ts-ignore
        const __VLS_29 = __VLS_asFunctionalComponent(__VLS_28, new __VLS_28({
            ...{'onContextmenu': {}},
            ...{
                class: ({
                    'permission-page--active': __VLS_ctx.isActive(item.page)
                })
            },
            title: (__VLS_ctx.collapsed ? item.page.name : undefined),
            to: (__VLS_ctx.permissionPageLocation({
                system: __VLS_ctx.selectedSystem,
                menu: entry.menu,
                page: item.page
            })),
            ...{class: "permission-page"},
        }));
        const __VLS_30 = __VLS_29({
            ...{'onContextmenu': {}},
            ...{
                class: ({
                    'permission-page--active': __VLS_ctx.isActive(item.page)
                })
            },
            title: (__VLS_ctx.collapsed ? item.page.name : undefined),
            to: (__VLS_ctx.permissionPageLocation({
                system: __VLS_ctx.selectedSystem,
                menu: entry.menu,
                page: item.page
            })),
            ...{class: "permission-page"},
        }, ...__VLS_functionalComponentArgsRest(__VLS_29));
        let __VLS_32;
        let __VLS_33;
        const __VLS_34 = ({contextmenu: {}},
            {
                onContextmenu: (...[$event]) => {
                    __VLS_ctx.openPageContextMenu($event, __VLS_ctx.selectedSystem.systemId, entry.menu.menuId, item.page.pageId);
                    // @ts-ignore
                    [collapsed, selectedSystem, selectedSystem, isActive, permissionPageLocation, openPageContextMenu,];
                }
            });
        const {default: __VLS_35} = __VLS_31.slots;
        /** @type {[typeof SystemIcon, ]} */
        ;
        // @ts-ignore
        const __VLS_36 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
            value: (item.page.icon || item.page.path || item.page.name),
            ...{class: "permission-page__icon"},
        }));
        const __VLS_37 = __VLS_36({
            value: (item.page.icon || item.page.path || item.page.name),
            ...{class: "permission-page__icon"},
        }, ...__VLS_functionalComponentArgsRest(__VLS_36));
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "permission-page__text"},
        });
        (item.page.name);
        var __VLS_31;
        if (item.hasChildren) {
            __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
                ...{
                    onClick: (...[$event]) => {
                        if (!(item.hasChildren))
                            return;
                        __VLS_ctx.togglePage(item.page);
                        // @ts-ignore
                        [togglePage,];
                    }
                },
                'aria-expanded': (!__VLS_ctx.isPageCollapsed(item.page)),
                'aria-label': (__VLS_ctx.isPageCollapsed(item.page) ? `展开${item.page.name}` : `收拢${item.page.name}`),
                title: (__VLS_ctx.isPageCollapsed(item.page) ? '展开子页面' : '收拢子页面'),
                ...{class: "permission-page__toggle"},
                type: "button",
            });
            // @ts-ignore
            [isPageCollapsed, isPageCollapsed, isPageCollapsed,];
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{class: ({'is-collapsed': __VLS_ctx.isPageCollapsed(item.page)})},
                'aria-hidden': "true",
            });
            // @ts-ignore
            [isPageCollapsed,];
        }
    }
    var __VLS_26;
}
if (!__VLS_ctx.visibleMenus.length) {
    // @ts-ignore
    [visibleMenus,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "permission-sidebar__empty"},
    });
}
/** @type {[typeof SystemPageContextMenu, ]} */
;
// @ts-ignore
const __VLS_40 = __VLS_asFunctionalComponent(SystemPageContextMenu, new SystemPageContextMenu({
    ...{'onAction': {}},
    ...{'onClose': {}},
    favorited: (__VLS_ctx.isFavorite(__VLS_ctx.contextMenu.systemId, __VLS_ctx.contextMenu.menuId, __VLS_ctx.contextMenu.pageId)),
    loading: (__VLS_ctx.mutatingKey === `${__VLS_ctx.contextMenu.systemId}:${__VLS_ctx.contextMenu.menuId}:${__VLS_ctx.contextMenu.pageId}`),
    open: (__VLS_ctx.contextMenu.open),
    x: (__VLS_ctx.contextMenu.x),
    y: (__VLS_ctx.contextMenu.y),
}));
const __VLS_41 = __VLS_40({
    ...{'onAction': {}},
    ...{'onClose': {}},
    favorited: (__VLS_ctx.isFavorite(__VLS_ctx.contextMenu.systemId, __VLS_ctx.contextMenu.menuId, __VLS_ctx.contextMenu.pageId)),
    loading: (__VLS_ctx.mutatingKey === `${__VLS_ctx.contextMenu.systemId}:${__VLS_ctx.contextMenu.menuId}:${__VLS_ctx.contextMenu.pageId}`),
    open: (__VLS_ctx.contextMenu.open),
    x: (__VLS_ctx.contextMenu.x),
    y: (__VLS_ctx.contextMenu.y),
}, ...__VLS_functionalComponentArgsRest(__VLS_40));
let __VLS_43;
let __VLS_44;
const __VLS_45 = ({action: {}},
    {onAction: (__VLS_ctx.toggleFavoriteFromContext)});
const __VLS_46 = ({close: {}},
    {onClose: (__VLS_ctx.closePageContextMenu)});
// @ts-ignore
[isFavorite, contextMenu, contextMenu, contextMenu, contextMenu, contextMenu, contextMenu, contextMenu, contextMenu, contextMenu, mutatingKey, toggleFavoriteFromContext, closePageContextMenu,];
var __VLS_42;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__header']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__mark']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__system-name']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__nav']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__icon']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__title']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['permission-menu__pages']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page-row--child']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page-row--located']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page-row']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page--active']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__icon']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__text']} */
;
/** @type {__VLS_StyleScopedClasses['permission-page__toggle']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['permission-sidebar__empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
