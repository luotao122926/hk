/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
const __VLS_props = defineProps();
const emit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['system-tree-toggle']} */
;
/** @type {__VLS_StyleScopedClasses['system-tree-toggle']} */
;
/** @type {__VLS_StyleScopedClasses['system-tree-toggle']} */
;
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{
        onClick: (...[$event]) => {
            __VLS_ctx.emit('toggle');
            // @ts-ignore
            [emit,];
        }
    },
    'aria-expanded': (__VLS_ctx.expanded),
    'aria-label': (`${__VLS_ctx.expanded ? '收起' : '展开'}${__VLS_ctx.label}`),
    ...{class: "system-tree-toggle"},
    type: "button",
});
// @ts-ignore
[expanded, expanded, label,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{class: "system-tree-toggle__symbol"},
});
(__VLS_ctx.expanded ? '−' : '+');
// @ts-ignore
[expanded,];
/** @type {__VLS_StyleScopedClasses['system-tree-toggle']} */
;
/** @type {__VLS_StyleScopedClasses['system-tree-toggle__symbol']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
