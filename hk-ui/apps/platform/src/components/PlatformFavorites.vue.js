/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, onBeforeUnmount, reactive, shallowRef, useTemplateRef, watch} from 'vue';
import PlatformIcon from './PlatformIcon.vue';

const props = defineProps();
const emit = defineEmits();
const expanded = shallowRef(true);
const root = useTemplateRef('root');
const popover = reactive({open: false, left: 0, top: 0});
let closeTimer;
const visibleFavorites = computed(() => {
    return props.favorites.filter(item => String(item.systemId) === props.selectedSystemId);
});

function openPopover() {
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
    popover.left = Math.min(rect.right + 8, window.innerWidth - 230);
    popover.top = Math.max(8, Math.min(rect.top, window.innerHeight - 260));
    popover.open = true;
}

function scheduleClose() {
    if (closeTimer) {
        clearTimeout(closeTimer);
    }
    closeTimer = setTimeout(() => {
        popover.open = false;
    }, 120);
}

watch(() => props.collapsed, collapsed => {
    if (!collapsed) {
        popover.open = false;
    }
});
onBeforeUnmount(() => {
    if (closeTimer) {
        clearTimeout(closeTimer);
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
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites-popover']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites-popover']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites-popover']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites-popover']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['platform-sidebar']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{onPointerenter: (__VLS_ctx.openPopover)},
    ...{onPointerleave: (__VLS_ctx.scheduleClose)},
    ref: "root",
    ...{class: "platform-favorites"},
});
/** @type {typeof __VLS_ctx.root} */
;
// @ts-ignore
[openPopover, scheduleClose, root,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{
        onClick: (...[$event]) => {
            __VLS_ctx.expanded = !__VLS_ctx.expanded;
            // @ts-ignore
            [expanded, expanded,];
        }
    },
    'aria-expanded': (__VLS_ctx.expanded),
    title: (__VLS_ctx.collapsed ? '我的收藏' : undefined),
    ...{class: "platform-favorites__trigger"},
    type: "button",
});
// @ts-ignore
[expanded, collapsed,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
__VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
(__VLS_ctx.visibleFavorites.length);
// @ts-ignore
[visibleFavorites,];
__VLS_asFunctionalElement(__VLS_elements.i, __VLS_elements.i)({
    ...{class: ({'is-collapsed': !__VLS_ctx.expanded})},
    'aria-hidden': "true",
});
// @ts-ignore
[expanded,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "platform-favorites__pages"},
});
__VLS_asFunctionalDirective(__VLS_directives.vShow)(null, {
    ...__VLS_directiveBindingRestFields,
    value: (__VLS_ctx.expanded)
}, null, null);
// @ts-ignore
[expanded,];
for (const [favorite] of __VLS_getVForSourceType((__VLS_ctx.visibleFavorites))) {
    // @ts-ignore
    [visibleFavorites,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('select', favorite);
                // @ts-ignore
                [emit,];
            }
        },
        ...{
            onContextmenu: (...[$event]) => {
                __VLS_ctx.emit('contextmenu', $event, favorite);
                // @ts-ignore
                [emit,];
            }
        },
        key: (favorite.favoriteId),
        type: "button",
    });
    /** @type {[typeof PlatformIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(PlatformIcon, new PlatformIcon({
        value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
    }));
    const __VLS_1 = __VLS_0({
        value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (favorite.pageName);
    __VLS_asFunctionalElement(__VLS_elements.b, __VLS_elements.b)({
        'aria-hidden': "true",
    });
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
} else if (!__VLS_ctx.visibleFavorites.length) {
    // @ts-ignore
    [visibleFavorites,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
}
const __VLS_4 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */
;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_5 = __VLS_asFunctionalComponent(__VLS_4, new __VLS_4({
    to: "body",
}));
const __VLS_6 = __VLS_5({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_5));
const {default: __VLS_8} = __VLS_7.slots;
if (__VLS_ctx.collapsed && __VLS_ctx.popover.open) {
    // @ts-ignore
    [collapsed, popover,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{onPointerenter: (__VLS_ctx.openPopover)},
        ...{onPointerleave: (__VLS_ctx.scheduleClose)},
        ...{style: ({left: `${__VLS_ctx.popover.left}px`, top: `${__VLS_ctx.popover.top}px`})},
        ...{class: "platform-favorites-popover"},
    });
    // @ts-ignore
    [openPopover, scheduleClose, popover, popover,];
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    for (const [favorite] of __VLS_getVForSourceType((__VLS_ctx.visibleFavorites))) {
        // @ts-ignore
        [visibleFavorites,];
        __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
            ...{
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.collapsed && __VLS_ctx.popover.open))
                        return;
                    __VLS_ctx.emit('select', favorite);
                    // @ts-ignore
                    [emit,];
                }
            },
            ...{
                onContextmenu: (...[$event]) => {
                    if (!(__VLS_ctx.collapsed && __VLS_ctx.popover.open))
                        return;
                    __VLS_ctx.emit('contextmenu', $event, favorite);
                    // @ts-ignore
                    [emit,];
                }
            },
            key: (favorite.favoriteId),
            type: "button",
        });
        /** @type {[typeof PlatformIcon, ]} */
        ;
        // @ts-ignore
        const __VLS_9 = __VLS_asFunctionalComponent(PlatformIcon, new PlatformIcon({
            value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        }));
        const __VLS_10 = __VLS_9({
            value: (favorite.pageIcon || favorite.pagePath || favorite.pageName),
        }, ...__VLS_functionalComponentArgsRest(__VLS_9));
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (favorite.pageName);
    }
    if (__VLS_ctx.loading) {
        // @ts-ignore
        [loading,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    } else if (!__VLS_ctx.visibleFavorites.length) {
        // @ts-ignore
        [visibleFavorites,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
    }
}
var __VLS_7;
/** @type {__VLS_StyleScopedClasses['platform-favorites']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__trigger']} */
;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites__pages']} */
;
/** @type {__VLS_StyleScopedClasses['platform-favorites-popover']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
