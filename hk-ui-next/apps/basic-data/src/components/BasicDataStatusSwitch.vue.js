/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';
const model = defineModel({ required: true });
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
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
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.model),
    activeLabel: "启用",
    activeValue: "0",
    'aria-label': "状态",
    inactiveLabel: "停用",
    inactiveValue: "1",
}));
const __VLS_1 = __VLS_0({
    modelValue: (__VLS_ctx.model),
    activeLabel: "启用",
    activeValue: "0",
    'aria-label': "状态",
    inactiveLabel: "停用",
    inactiveValue: "1",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
var __VLS_3 = {};
// @ts-ignore
[model,];
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
