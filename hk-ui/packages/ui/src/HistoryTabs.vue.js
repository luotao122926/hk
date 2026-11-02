import {computed, nextTick, onBeforeUnmount, onMounted, shallowRef, useTemplateRef, watch} from 'vue';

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
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {homeLabel: '返回首页'};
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
__VLS_asFunctionalElement(__VLS_elements.nav, __VLS_elements.nav)({
    'aria-label': "访问历史页面",
    ...{class: "hk-history-tabs"},
});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{
        onClick: (...[$event]) => {
            __VLS_ctx.emit('home');
            // @ts-ignore
            [emit,];
        }
    },
    'aria-label': (__VLS_ctx.homeLabel),
    ...{class: "hk-history-tabs__home"},
    type: "button",
});
// @ts-ignore
[homeLabel,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ref: "list",
    ...{class: "hk-history-tabs__list"},
    role: "tablist",
});
/** @type {typeof __VLS_ctx.list} */
;
// @ts-ignore
[list,];
for (const [tab] of __VLS_getVForSourceType((__VLS_ctx.tabs))) {
    // @ts-ignore
    [tabs,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{
            onContextmenu: (...[$event]) => {
                __VLS_ctx.openMenu($event, tab);
                // @ts-ignore
                [openMenu,];
            }
        },
        key: (tab.id),
        ...{class: ({'is-active': tab.id === __VLS_ctx.activeId})},
        'data-tab-id': (tab.id),
        ...{class: "hk-history-tabs__item"},
    });
    // @ts-ignore
    [activeId,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('select', tab);
                // @ts-ignore
                [emit,];
            }
        },
        'aria-selected': (tab.id === __VLS_ctx.activeId),
        ...{class: "hk-history-tabs__tab"},
        role: "tab",
        type: "button",
    });
    // @ts-ignore
    [activeId,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "hk-history-tabs__title"},
    });
    (tab.title);
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.emit('close', tab);
                // @ts-ignore
                [emit,];
            }
        },
        'aria-label': (`关闭${tab.title}`),
        ...{class: "hk-history-tabs__close"},
        type: "button",
    });
}
const __VLS_0 = {}.Teleport;
/** @type {[typeof __VLS_components.Teleport, typeof __VLS_components.Teleport, ]} */
;
// @ts-ignore
Teleport;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    to: "body",
}));
const __VLS_2 = __VLS_1({
    to: "body",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const {default: __VLS_4} = __VLS_3.slots;
if (__VLS_ctx.menu) {
    // @ts-ignore
    [menu,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{
            onClick: () => {
            }
        },
        ...{
            onContextmenu: () => {
            }
        },
        ...{style: ({left: `${__VLS_ctx.context.x}px`, top: `${__VLS_ctx.context.y}px`})},
        ...{class: "hk-history-tabs__menu"},
    });
    // @ts-ignore
    [context, context,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.menu))
                    return;
                __VLS_ctx.run('refresh');
                // @ts-ignore
                [run,];
            }
        },
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.menu))
                    return;
                __VLS_ctx.run('close-current');
                // @ts-ignore
                [run,];
            }
        },
        type: "button",
    });
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.menu))
                    return;
                __VLS_ctx.run('close-others');
                // @ts-ignore
                [run,];
            }
        },
        disabled: (__VLS_ctx.tabs.length <= 1),
        type: "button",
    });
    // @ts-ignore
    [tabs,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.menu))
                    return;
                __VLS_ctx.run('close-all');
                // @ts-ignore
                [run,];
            }
        },
        type: "button",
    });
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__home']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__list']} */
;
/** @type {__VLS_StyleScopedClasses['is-active']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__item']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__tab']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__title']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__close']} */
;
/** @type {__VLS_StyleScopedClasses['hk-history-tabs__menu']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
