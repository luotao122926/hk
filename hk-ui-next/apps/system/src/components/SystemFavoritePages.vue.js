/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch } from 'vue';
import { RouterLink } from 'vue-router';
import SystemIcon from './SystemIcon.vue';
import { favoritePageLocation } from '../composables/useSystemFavorites';
const props = defineProps();
const emit = defineEmits();
const expanded = shallowRef(true);
const root = useTemplateRef('root');
const collapsedPanel = reactive({ open: false, left: 0, top: 0 });
let closeTimer;
function openCollapsedPanel() {
    if (!props.collapsed) {
        return;
    }
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    const rect = root.value?.getBoundingClientRect();
    if (!rect) {
        return;
    }
    collapsedPanel.left = Math.min(rect.right + 8, window.innerWidth - 230);
    collapsedPanel.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260));
    collapsedPanel.open = true;
}
function scheduleCloseCollapsedPanel() {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    closeTimer = setTimeout(() => {
        collapsedPanel.open = false;
    }, 120);
}
onBeforeUnmount(() => {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
});
watch(() => props.collapsed, (collapsed) => {
    if (!collapsed) {
        collapsedPanel.open = false;
    }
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
/** @type {__VLS_StyleScopedClasses['system-favorites__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__chevron']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__chevron']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__saved']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__page']} */ ;
/** @type {__VLS_StyleScopedClasses['router-link-active']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__title']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__count']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__chevron']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__text']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__saved']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['permission-sidebar']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__pages']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__chevron']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ onPointerenter: (__VLS_ctx.openCollapsedPanel) },
    ...{ onPointerleave: (__VLS_ctx.scheduleCloseCollapsedPanel) },
    ref: "root",
    ...{ class: "system-favorites" },
});
/** @type {typeof __VLS_ctx.root} */ ;
// @ts-ignore
[openCollapsedPanel, scheduleCloseCollapsedPanel, root,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (...[$event]) => {
            __VLS_ctx.expanded = !__VLS_ctx.expanded;
            // @ts-ignore
            [expanded, expanded,];
        } },
    'aria-expanded': (__VLS_ctx.expanded),
    title: (__VLS_ctx.collapsed ? '我的收藏' : undefined),
    ...{ class: "system-favorites__trigger" },
    type: "button",
});
// @ts-ignore
[expanded, collapsed,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "system-favorites__star" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-favorites__title" },
});
if (__VLS_ctx.favorites.length) {
    // @ts-ignore
    [favorites,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "system-favorites__count" },
    });
    (__VLS_ctx.favorites.length);
    // @ts-ignore
    [favorites,];
}
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: ({ 'is-collapsed': !__VLS_ctx.expanded }) },
    'aria-hidden': "true",
    ...{ class: "system-favorites__chevron" },
});
// @ts-ignore
[expanded,];
const __VLS_0 = {}.Transition;
/** @type {[typeof __VLS_components.Transition, typeof __VLS_components.Transition, ]} */ ;
// @ts-ignore
Transition;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    name: "permission-submenu",
    persisted: true,
}));
const __VLS_2 = __VLS_1({
    name: "permission-submenu",
    persisted: true,
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const { default: __VLS_4 } = __VLS_3.slots;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-favorites__pages" },
});
__VLS_asFunctionalDirective(__VLS_directives.vShow)(null, { ...__VLS_directiveBindingRestFields, value: (__VLS_ctx.expanded) }, null, null);
// @ts-ignore
[expanded,];
for (const [favorite] of __VLS_getVForSourceType((__VLS_ctx.favorites))) {
    // @ts-ignore
    [favorites,];
    const __VLS_5 = {}.RouterLink;
    /** @type {[typeof __VLS_components.RouterLink, typeof __VLS_components.RouterLink, ]} */ ;
    // @ts-ignore
    RouterLink;
    // @ts-ignore
    const __VLS_6 = __VLS_asFunctionalComponent(__VLS_5, new __VLS_5({
        ...{ 'onContextmenu': {} },
        key: (favorite.favoriteId),
        title: (__VLS_ctx.collapsed ? favorite.pageName : undefined),
        to: (__VLS_ctx.favoritePageLocation(favorite)),
        ...{ class: "system-favorites__page" },
    }));
    const __VLS_7 = __VLS_6({
        ...{ 'onContextmenu': {} },
        key: (favorite.favoriteId),
        title: (__VLS_ctx.collapsed ? favorite.pageName : undefined),
        to: (__VLS_ctx.favoritePageLocation(favorite)),
        ...{ class: "system-favorites__page" },
    }, ...__VLS_functionalComponentArgsRest(__VLS_6));
    let __VLS_9;
    let __VLS_10;
    const __VLS_11 = ({ contextmenu: {} },
        { onContextmenu: (...[$event]) => {
                __VLS_ctx.emit('contextmenu', $event, favorite);
                // @ts-ignore
                [collapsed, favoritePageLocation, emit,];
            } });
    const { default: __VLS_12 } = __VLS_8.slots;
    /** @type {[typeof SystemIcon, ]} */ ;
    // @ts-ignore
    const __VLS_13 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        ...{ class: "system-favorites__icon" },
    }));
    const __VLS_14 = __VLS_13({
        value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        ...{ class: "system-favorites__icon" },
    }, ...__VLS_functionalComponentArgsRest(__VLS_13));
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "system-favorites__text" },
    });
    (favorite.pageName);
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{ class: "system-favorites__saved" },
    });
    var __VLS_8;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-favorites__empty" },
    });
}
else if (!__VLS_ctx.favorites.length) {
    // @ts-ignore
    [favorites,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-favorites__empty" },
    });
}
var __VLS_3;
const __VLS_17 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */ ;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_18 = __VLS_asFunctionalComponent(__VLS_17, new __VLS_17({
    to: "body",
}));
const __VLS_19 = __VLS_18({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_18));
const { default: __VLS_21 } = __VLS_20.slots;
if (__VLS_ctx.collapsed && __VLS_ctx.collapsedPanel.open) {
    // @ts-ignore
    [collapsed, collapsedPanel,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ onPointerenter: (__VLS_ctx.openCollapsedPanel) },
        ...{ onPointerleave: (__VLS_ctx.scheduleCloseCollapsedPanel) },
        ...{ style: ({ left: `${__VLS_ctx.collapsedPanel.left}px`, top: `${__VLS_ctx.collapsedPanel.top}px` }) },
        ...{ class: "system-favorites-popover" },
    });
    // @ts-ignore
    [openCollapsedPanel, scheduleCloseCollapsedPanel, collapsedPanel, collapsedPanel,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-favorites-popover__title" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "system-favorites-popover__list" },
    });
    for (const [favorite] of __VLS_getVForSourceType((__VLS_ctx.favorites))) {
        // @ts-ignore
        [favorites,];
        const __VLS_22 = {}.RouterLink;
        /** @type {[typeof __VLS_components.RouterLink, typeof __VLS_components.RouterLink, ]} */ ;
        // @ts-ignore
        RouterLink;
        // @ts-ignore
        const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({
            ...{ 'onContextmenu': {} },
            key: (favorite.favoriteId),
            to: (__VLS_ctx.favoritePageLocation(favorite)),
            ...{ class: "system-favorites-popover__page" },
        }));
        const __VLS_24 = __VLS_23({
            ...{ 'onContextmenu': {} },
            key: (favorite.favoriteId),
            to: (__VLS_ctx.favoritePageLocation(favorite)),
            ...{ class: "system-favorites-popover__page" },
        }, ...__VLS_functionalComponentArgsRest(__VLS_23));
        let __VLS_26;
        let __VLS_27;
        const __VLS_28 = ({ contextmenu: {} },
            { onContextmenu: (...[$event]) => {
                    if (!(__VLS_ctx.collapsed && __VLS_ctx.collapsedPanel.open))
                        return;
                    __VLS_ctx.emit('contextmenu', $event, favorite);
                    // @ts-ignore
                    [favoritePageLocation, emit,];
                } });
        const { default: __VLS_29 } = __VLS_25.slots;
        /** @type {[typeof SystemIcon, ]} */ ;
        // @ts-ignore
        const __VLS_30 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
            value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        }));
        const __VLS_31 = __VLS_30({
            value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        }, ...__VLS_functionalComponentArgsRest(__VLS_30));
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (favorite.pageName);
        var __VLS_25;
    }
    if (__VLS_ctx.loading) {
        // @ts-ignore
        [loading,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "system-favorites-popover__empty" },
        });
    }
    else if (!__VLS_ctx.favorites.length) {
        // @ts-ignore
        [favorites,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            ...{ class: "system-favorites-popover__empty" },
        });
    }
}
var __VLS_20;
/** @type {__VLS_StyleScopedClasses['system-favorites']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__trigger']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__star']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__count']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__chevron']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__pages']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__icon']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__text']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__saved']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__list']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-favorites-popover__empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
