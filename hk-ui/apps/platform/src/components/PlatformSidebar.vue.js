/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed} from 'vue';
import {SidebarCollapseButton, usePermissionSidebarTree} from '@hk/ui';
import PlatformIcon from './PlatformIcon.vue';
import PlatformFavorites from './PlatformFavorites.vue';
import PlatformPageSearch from './PlatformPageSearch.vue';
import {getNavigationFavorites} from '../../../shared/pageNavigationResources';

const props = defineProps();
const emit = defineEmits();
const collapsed = defineModel('collapsed', {default: false});
const selectedSystem = computed(() => props.systems.find((item) => String(item.systemId) === props.selectedSystemId));
const navigationFavorites = computed(() => getNavigationFavorites(props.favorites, props.menus));
const {visibleMenus, isMenuCollapsed, toggleMenu, expandSearchItem} = usePermissionSidebarTree({
    menus: computed(() => props.menus),
    collapsed
});

function selectSearchResult(item) {
    expandSearchItem(item);
    emit('selectPage', item.menu, item.page);
}

function emitFavoriteContextmenu(event, favorite) {
    emit('favoriteContextmenu', event, favorite);
}

function emitPageContextmenu(event, menu, page) {
    if (!selectedSystem.value) {
        return;
    }
    emit('favoriteContextmenu', event, {
        favoriteId: '',
        systemId: selectedSystem.value.systemId,
        systemName: selectedSystem.value.name,
        systemType: '1',
        menuId: menu.menuId,
        menuName: menu.name,
        pageId: page.pageId,
        pageName: page.name
    });
}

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
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-submenu-enter-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-submenu-leave-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-submenu-enter-from']} */
;
/** @type {__VLS_StyleScopedClasses['platform-submenu-leave-to']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__header']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__title']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link__text']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
__VLS_asFunctionalElement(__VLS_elements.aside, __VLS_elements.aside)({
    ...{class: ({'is-collapsed': __VLS_ctx.collapsed})},
    ...{class: "platform-sidebar"},
});
// @ts-ignore
[collapsed,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "platform-sidebar__header"},
});
if (__VLS_ctx.collapsed) {
    // @ts-ignore
    [collapsed,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "platform-sidebar__mark"},
    });
} else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "platform-sidebar__system-name"},
    });
    (__VLS_ctx.selectedSystem?.name || '业务管理平台');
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
/** @type {[typeof PlatformPageSearch, ]} */
;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent(PlatformPageSearch, new PlatformPageSearch({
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
    'aria-label': "业务菜单",
    ...{class: "platform-sidebar__nav"},
});
/** @type {[typeof PlatformFavorites, ]} */
;
// @ts-ignore
const __VLS_12 = __VLS_asFunctionalComponent(PlatformFavorites, new PlatformFavorites({
    ...{'onContextmenu': {}},
    ...{'onSelect': {}},
    collapsed: (__VLS_ctx.collapsed),
    favorites: (__VLS_ctx.navigationFavorites),
    loading: (__VLS_ctx.favoritesLoading),
    selectedSystemId: (__VLS_ctx.selectedSystemId),
}));
const __VLS_13 = __VLS_12({
    ...{'onContextmenu': {}},
    ...{'onSelect': {}},
    collapsed: (__VLS_ctx.collapsed),
    favorites: (__VLS_ctx.navigationFavorites),
    loading: (__VLS_ctx.favoritesLoading),
    selectedSystemId: (__VLS_ctx.selectedSystemId),
}, ...__VLS_functionalComponentArgsRest(__VLS_12));
let __VLS_15;
let __VLS_16;
const __VLS_17 = ({contextmenu: {}},
    {onContextmenu: (__VLS_ctx.emitFavoriteContextmenu)});
const __VLS_18 = ({select: {}},
    {
        onSelect: (...[$event]) => {
            __VLS_ctx.emit('selectFavorite', $event);
            // @ts-ignore
            [collapsed, navigationFavorites, favoritesLoading, selectedSystemId, emitFavoriteContextmenu, emit,];
        }
    });
var __VLS_14;
for (const [entry] of __VLS_getVForSourceType((__VLS_ctx.visibleMenus))) {
    // @ts-ignore
    [visibleMenus,];
    __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
        key: (entry.menu.menuId),
        ...{style: ({'--platform-menu-depth': entry.depth})},
        ...{class: "platform-menu"},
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
        ...{class: "platform-menu__trigger"},
        type: "button",
    });
    // @ts-ignore
    [collapsed, isMenuCollapsed,];
    /** @type {[typeof PlatformIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_20 = __VLS_asFunctionalComponent(PlatformIcon, new PlatformIcon({
        value: (entry.menu.icon || entry.menu.path || entry.menu.name),
    }));
    const __VLS_21 = __VLS_20({
        value: (entry.menu.icon || entry.menu.path || entry.menu.name),
    }, ...__VLS_functionalComponentArgsRest(__VLS_20));
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "platform-menu__title"},
    });
    (entry.menu.name);
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: ({'is-collapsed': __VLS_ctx.isMenuCollapsed(entry.menu)})},
        'aria-hidden': "true",
        ...{class: "platform-menu__chevron"},
    });
    // @ts-ignore
    [isMenuCollapsed,];
    __VLS_asFunctionalElement(__VLS_elements.svg, __VLS_elements.svg)({
        viewBox: "0 0 24 24",
    });
    __VLS_asFunctionalElement(__VLS_elements.path)({
        d: "m6 9 6 6 6-6",
    });
    const __VLS_24 = {}.Transition;
    /** @type {[typeof __VLS_components.Transition, typeof __VLS_components.Transition, ]} */
    ;
    // @ts-ignore
    Transition;
    // @ts-ignore
    const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
        name: "platform-submenu",
        persisted: true,
    }));
    const __VLS_26 = __VLS_25({
        name: "platform-submenu",
        persisted: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_25));
    const {default: __VLS_28} = __VLS_27.slots;
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "platform-menu__pages"},
    });
    __VLS_asFunctionalDirective(__VLS_directives.vShow)(null, {
        ...__VLS_directiveBindingRestFields,
        value: (!__VLS_ctx.collapsed && !__VLS_ctx.isMenuCollapsed(entry.menu))
    }, null, null);
    // @ts-ignore
    [collapsed, isMenuCollapsed,];
    for (const [item] of __VLS_getVForSourceType((entry.pages))) {
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    __VLS_ctx.emit('selectPage', entry.menu, item.page);
                    // @ts-ignore
                    [emit,];
                }
            },
            ...{
                onContextmenu: (...[$event]) => {
                    __VLS_ctx.emitPageContextmenu($event, entry.menu, item.page);
                    // @ts-ignore
                    [emitPageContextmenu,];
                }
            },
            key: (item.page.pageId),
            ...{class: ({'is-active': String(item.page.pageId) === __VLS_ctx.selectedPageId})},
            ...{style: ({'--platform-page-depth': item.depth})},
            title: (__VLS_ctx.collapsed ? item.page.name : undefined),
            ...{class: "platform-page-link"},
            type: "button",
        });
        // @ts-ignore
        [collapsed, selectedPageId,];
        /** @type {[typeof PlatformIcon, ]} */
        ;
        // @ts-ignore
        const __VLS_29 = __VLS_asFunctionalComponent(PlatformIcon, new PlatformIcon({
            value: (item.page.icon || item.page.path || item.page.name),
            ...{class: "platform-page-link__icon"},
        }));
        const __VLS_30 = __VLS_29({
            value: (item.page.icon || item.page.path || item.page.name),
            ...{class: "platform-page-link__icon"},
        }, ...__VLS_functionalComponentArgsRest(__VLS_29));
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "platform-page-link__text"},
        });
        (item.page.name);
    }
    var __VLS_27;
}
if (!__VLS_ctx.menus.length) {
    // @ts-ignore
    [menus,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "platform-sidebar__empty"},
    });
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    'aria-label': "可访问系统",
    ...{class: "platform-systems"},
});
for (const [system] of __VLS_getVForSourceType((__VLS_ctx.systems))) {
    // @ts-ignore
    [systems,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('selectSystem', system.systemId);
                // @ts-ignore
                [emit,];
            }
        },
        key: (system.systemId),
        ...{class: ({'is-active': String(system.systemId) === __VLS_ctx.selectedSystemId})},
        title: (system.name),
        type: "button",
    });
    // @ts-ignore
    [selectedSystemId,];
    /** @type {[typeof PlatformIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_33 = __VLS_asFunctionalComponent(PlatformIcon, new PlatformIcon({
        value: (system.icon || system.code || system.name),
    }));
    const __VLS_34 = __VLS_33({
        value: (system.icon || system.code || system.name),
    }, ...__VLS_functionalComponentArgsRest(__VLS_33));
    __VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
    (system.code);
}
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__header']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__mark']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__system-name']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__nav']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__title']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__chevron']} */
;
/** @type {__VLS_StyleScopedClasses['platform-menu__pages']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link__icon']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-link__text']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar__empty']} */
;
/** @type {__VLS_StyleScopedClasses['platform-systems']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
