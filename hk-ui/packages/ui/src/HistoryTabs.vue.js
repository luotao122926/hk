/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue';

const {defineProps, defineEmits, withDefaults,} = {};
const props = withDefaults(defineProps(), {homeLabel: '返回首页'});
const emit = defineEmits();
const list = useTemplateRef('list');
const menu = computed(() => context.value.open);
const context = shallowRef({open: false, x: 0, y: 0, tabId: ''});

function findTab() {
    return props.tabs.find(tab => tab.id === context.value.tabId);
}

function closeMenu() {
    context.value = {...context.value, open: false};
}

function openMenu(event, tab) {
    const width = 176;
    context.value = {
        open: true,
        x: Math.max(8, Math.min(event.clientX, innerWidth - width - 8)),
        y: Math.max(8, Math.min(event.clientY, innerHeight - 170)),
        tabId: tab.id
    };
}

function run(action) {
    const tab = findTab();
    closeMenu();
    emit('action', action, tab);
}

function scrollActive() {
    nextTick(() => Array.from(list.value?.querySelectorAll('[data-tab-id]') || [])
        .find(element => element.dataset.tabId === props.activeId)
        ?.scrollIntoView({block: 'nearest', inline: 'nearest'}));
}

function escape(event) {
    if (event.key === 'Escape') {
        closeMenu();
    }
}

watch(() => props.activeId, scrollActive, {immediate: true});
onMounted(() => {
    document.addEventListener('click', closeMenu);
    window.addEventListener('keydown', escape);
});
onBeforeUnmount(() => {
    document.removeEventListener('click', closeMenu);
    window.removeEventListener('keydown', escape);
});
const __VLS_defaults = {homeLabel: '返回首页'};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(menu, {});
// @ts-ignore
__VLS_withDotValue(context, {});
void {};
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__list']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__tab']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__home']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__tab']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__menu']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__menu']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__menu']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__home']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__tab']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.nav, __VLS_intrinsics.nav)({
    'aria-label': "访问历史页面",
    ...{class: "hk-history-tabs"},
});
/** @type {__VLS_StyleScopedClasses['hk-history-tabs']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
    ...{
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                return (__VLS_unwrap(emit, {})('home'));
                // @ts-ignore
                [emit,];
            }
    },
    'aria-label': (__VLS_ctx.homeLabel),
    ...{class: "hk-history-tabs__home"},
    type: "button",
});
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__home']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ref: "list",
    ...{class: "hk-history-tabs__list"},
    role: "tablist",
});
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__list']} */
;
const __VLS_0 = __VLS_tryAsConstant((__VLS_ctx.tabs));
for (const [tab] of __VLS_vFor(__VLS_nonNull(__VLS_0))) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{
            onContextmenu: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    return (openMenu($event, tab));
                    // @ts-ignore
                    [homeLabel, tabs,];
                }
        },
        key: (tab.id),
        ...{class: ({'is-active': tab.id === __VLS_ctx.activeId})},
        'data-tab-id': (tab.id),
        ...{class: "hk-history-tabs__item"},
    });
    /** @type {__VLS_StyleScopedClasses['is-active']} */
    ;
    /** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    return (__VLS_unwrap(emit, {})('select', tab));
                    // @ts-ignore
                    [emit, activeId,];
                }
        },
        'aria-selected': (tab.id === __VLS_ctx.activeId),
        ...{class: "hk-history-tabs__tab"},
        role: "tab",
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['hk-history-tabs__tab']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "hk-history-tabs__title"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-history-tabs__title']} */
    ;
    (tab.title);
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    return (__VLS_unwrap(emit, {})('close', tab));
                    // @ts-ignore
                    [emit, activeId,];
                }
        },
        'aria-label': (`关闭${tab.title}`),
        ...{class: "hk-history-tabs__close"},
        type: "button",
    });
    /** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
    ;
    // @ts-ignore
    [];
}
let __VLS_1;
/** @ts-ignore @type { | typeof __VLS_components.Teleport | typeof __VLS_components.Teleport} */
Teleport;
// @ts-ignore
const __VLS_2 = __VLS_asFunctionalComponent1(__VLS_1, new __VLS_1({
    // @ts-ignore
    to: "body",
}));
const __VLS_3 = __VLS_2({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_2));
const {default: __VLS_6} = __VLS_nonNull(__VLS_4.slots);
if (menu.value) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
        ...{
            onClick: () => {
            }
        },
        ...{
            onContextmenu: () => {
            }
        },
        ...{style: ({left: `${context.value.x}px`, top: `${context.value.y}px`})},
        ...{class: "hk-history-tabs__menu"},
    });
    /** @type {__VLS_StyleScopedClasses['hk-history-tabs__menu']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(menu.value))
                        throw 0;
                    return (run('refresh'));
                    // @ts-ignore
                    [menu, context, context,];
                }
        },
        type: "button",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(menu.value))
                        throw 0;
                    return (run('close-current'));
                    // @ts-ignore
                    [];
                }
        },
        type: "button",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(menu.value))
                        throw 0;
                    return (run('close-others'));
                    // @ts-ignore
                    [];
                }
        },
        disabled: (__VLS_ctx.tabs.length <= 1),
        type: "button",
    });
    __VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
        ...{
            onClick: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    if (!(menu.value))
                        throw 0;
                    return (run('close-all'));
                    // @ts-ignore
                    [tabs,];
                }
        },
        type: "button",
    });
}
// @ts-ignore
[];
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
