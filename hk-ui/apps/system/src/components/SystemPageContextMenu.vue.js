/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onBeforeUnmount, onMounted, useTemplateRef} from 'vue';

const props = defineProps();
const emit = defineEmits();
const menu = useTemplateRef('menu');

function closeOnOutsidePointer(event) {
    if (!props.open || menu.value?.contains(event.target)) {
        return;
    }
    emit('close');
}

function closeOnEscape(event) {
    if (props.open && event.key === 'Escape') {
        emit('close');
    }
}

function closeOnViewportChange() {
    if (props.open) {
        emit('close');
    }
}

onMounted(() => {
    document.addEventListener('pointerdown', closeOnOutsidePointer);
    window.addEventListener('keydown', closeOnEscape);
    window.addEventListener('resize', closeOnViewportChange);
    window.addEventListener('scroll', closeOnViewportChange, true);
});
onBeforeUnmount(() => {
    document.removeEventListener('pointerdown', closeOnOutsidePointer);
    window.removeEventListener('keydown', closeOnEscape);
    window.removeEventListener('resize', closeOnViewportChange);
    window.removeEventListener('scroll', closeOnViewportChange, true);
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
/** @type {__VLS_StyleScopedClasses['system-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-page-context-menu']} */
;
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
if (__VLS_ctx.open) {
    // @ts-ignore
    [open,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{
            onContextmenu: () => {
            }
        },
        ...{
            onPointerdown: () => {
            }
        },
        ref: "menu",
        ...{style: ({left: `${__VLS_ctx.x}px`, top: `${__VLS_ctx.y}px`})},
        ...{class: "system-page-context-menu"},
        role: "menu",
    });
    /** @type {typeof __VLS_ctx.menu} */
    ;
    // @ts-ignore
    [x, y, menu,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                if (!(__VLS_ctx.open))
                    return;
                __VLS_ctx.emit('action');
                // @ts-ignore
                [emit,];
            }
        },
        disabled: (__VLS_ctx.loading),
        role: "menuitem",
        type: "button",
    });
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        'aria-hidden': "true",
        ...{class: "system-page-context-menu__icon"},
    });
    (__VLS_ctx.favorited ? '★' : '☆');
    // @ts-ignore
    [favorited,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.favorited ? '取消收藏' : '添加到收藏夹');
    // @ts-ignore
    [favorited,];
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['system-page-context-menu__icon']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
