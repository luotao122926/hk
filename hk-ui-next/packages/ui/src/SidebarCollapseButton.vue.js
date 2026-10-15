/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
const collapsed = defineModel('collapsed', { default: false });
const __VLS_props = withDefaults(defineProps(), {
    expandedLabel: '收拢左侧菜单',
    collapsedLabel: '展开左侧菜单'
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaultModels = {
    'collapsed': false,
};
const __VLS_modelEmit = defineEmits();
const __VLS_defaults = {
    expandedLabel: '收拢左侧菜单',
    collapsedLabel: '展开左侧菜单'
};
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
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */ ;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */ ;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */ ;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */ ;
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (...[$event]) => {
            __VLS_ctx.collapsed = !__VLS_ctx.collapsed;
            // @ts-ignore
            [collapsed, collapsed,];
        } },
    'aria-label': (__VLS_ctx.collapsed ? __VLS_ctx.collapsedLabel : __VLS_ctx.expandedLabel),
    title: (__VLS_ctx.collapsed ? __VLS_ctx.collapsedLabel : __VLS_ctx.expandedLabel),
    ...{ class: "sidebar-collapse-button" },
    type: "button",
});
// @ts-ignore
[collapsed, collapsed, collapsedLabel, collapsedLabel, expandedLabel, expandedLabel,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: ({ 'is-collapsed': __VLS_ctx.collapsed }) },
    'aria-hidden': "true",
});
// @ts-ignore
[collapsed,];
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */ ;
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
