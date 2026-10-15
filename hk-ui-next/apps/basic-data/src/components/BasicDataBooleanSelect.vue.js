/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
const model = defineModel({ required: true });
const props = withDefaults(defineProps(), {
    allLabel: '全部',
    trueLabel: '是',
    falseLabel: '否'
});
const options = [
    { value: '', label: props.allLabel },
    { value: '1', label: props.trueLabel },
    { value: '0', label: props.falseLabel }
];
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
const __VLS_defaults = {
    allLabel: '全部',
    trueLabel: '是',
    falseLabel: '否'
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
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.model),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.allLabel),
}));
const __VLS_1 = __VLS_0({
    modelValue: (__VLS_ctx.model),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.allLabel),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
var __VLS_3 = {};
// @ts-ignore
[model, options, allLabel,];
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
