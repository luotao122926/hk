/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
const {defineProps, withDefaults, defineModel,} = {};
const collapsed = defineModel('collapsed', {default: false});
const __VLS_props = withDefaults(defineProps(), {
    expandedLabel: '收拢左侧菜单',
    collapsedLabel: '展开左侧菜单'
});
const __VLS_defaultModels = {
    'collapsed': false,
};
void __VLS_defaultModels;
let __VLS_modelEmit;
const __VLS_defaults = {
    expandedLabel: '收拢左侧菜单',
    collapsedLabel: '展开左侧菜单'
};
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
__VLS_withDotValue(collapsed, {});
void {};
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */
;
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
    ...{
        onClick: // @ts-ignore
            (...[$event]) => {
                void $event;
                return (collapsed.value = !collapsed.value);
                // @ts-ignore
                [collapsed, collapsed,];
            }
    },
    'aria-label': (collapsed.value ? __VLS_ctx.collapsedLabel : __VLS_ctx.expandedLabel),
    title: (collapsed.value ? __VLS_ctx.collapsedLabel : __VLS_ctx.expandedLabel),
    ...{class: "sidebar-collapse-button"},
    type: "button",
});
/** @type {__VLS_StyleScopedClasses['sidebar-collapse-button']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ...{class: ({'is-collapsed': collapsed.value})},
    'aria-hidden': "true",
});
/** @type {__VLS_StyleScopedClasses['is-collapsed']} */
;
// @ts-ignore
[collapsed, collapsed, collapsed, collapsedLabel, collapsedLabel, expandedLabel, expandedLabel,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
