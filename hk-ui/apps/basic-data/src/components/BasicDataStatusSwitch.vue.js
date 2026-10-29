/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';

const {defineModel,} = {};
const model = defineModel({required: true});
let __VLS_modelEmit;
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
const __VLS_0 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    modelValue: (__VLS_unwrap(model, {})),
    activeLabel: "启用",
    activeValue: "0",
    'aria-label': "状态",
    inactiveLabel: "停用",
    inactiveValue: "1",
}));
const __VLS_2 = __VLS_1({
    modelValue: (__VLS_unwrap(model, {})),
    activeLabel: "启用",
    activeValue: "0",
    'aria-label': "状态",
    inactiveLabel: "停用",
    inactiveValue: "1",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
// @ts-ignore
[model,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
