/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onBeforeUnmount, onMounted, useTemplateRef} from 'vue';

const props = defineProps();
const emit = defineEmits();
const menu = useTemplateRef('menu');

function closeOutside(event) {
    if (props.open && !menu.value?.contains(event.target)) {
        emit('close');
    }
}

function closeEscape(event) {
    if (props.open && event.key === 'Escape') {
        emit('close');
    }
}

function closeViewport() {
    if (props.open) {
        emit('close');
    }
}

onMounted(() => {
    document.addEventListener('pointerdown', closeOutside);
    window.addEventListener('keydown', closeEscape);
    window.addEventListener('resize', closeViewport);
    window.addEventListener('scroll', closeViewport, true);
});
onBeforeUnmount(() => {
    document.removeEventListener('pointerdown', closeOutside);
    window.removeEventListener('keydown', closeEscape);
    window.removeEventListener('resize', closeViewport);
    window.removeEventListener('scroll', closeViewport, true);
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
/** @type {__VLS_StyleScopedClasses['platform-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-context-menu']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-context-menu']} */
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
        ...{class: "platform-page-context-menu"},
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
    });
    (__VLS_ctx.favorited ? '★' : '☆');
    // @ts-ignore
    [favorited,];
    (__VLS_ctx.favorited ? '取消收藏' : '添加到收藏夹');
    // @ts-ignore
    [favorited,];
}
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['platform-page-context-menu']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
