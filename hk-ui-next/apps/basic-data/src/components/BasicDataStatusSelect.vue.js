/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
const model = defineModel({ required: true });
const props = withDefaults(defineProps(), {
    allLabel: '全部',
    enabledLabel: '启用',
    disabledLabel: '停用',
    includeAll: true
});
const options = computed(() => [
    ...(props.includeAll ? [{ value: '', label: props.allLabel }] : []),
    { value: '0', label: props.enabledLabel },
    { value: '1', label: props.disabledLabel }
]);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
const __VLS_defaults = {
    allLabel: '全部',
    enabledLabel: '启用',
    disabledLabel: '停用',
    includeAll: true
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
    clearable: (__VLS_ctx.includeAll),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.includeAll ? __VLS_ctx.allLabel : '请选择状态'),
}));
const __VLS_1 = __VLS_0({
    modelValue: (__VLS_ctx.model),
    clearable: (__VLS_ctx.includeAll),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.includeAll ? __VLS_ctx.allLabel : '请选择状态'),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
var __VLS_3 = {};
// @ts-ignore
[model, includeAll, includeAll, options, allLabel,];
var __VLS_2;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
