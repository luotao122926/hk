/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import SystemSelectField from './SystemSelectField.vue';
const props = defineProps();
const emit = defineEmits();
const options = computed(() => props.tenants.map((tenant) => ({
    value: tenant.tenantId,
    label: `${tenant.tenantName} (${tenant.tenantCode})`
})));
function handleChange(value) {
    if (value == null || Array.isArray(value)) {
        return;
    }
    emit('change', value);
}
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
/** @type {__VLS_StyleScopedClasses['tenant-context-select']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "tenant-context-select" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "tenant-context-select__label" },
});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    clearable: (false),
    disabled: (__VLS_ctx.loading || !__VLS_ctx.options.length),
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.loading ? '租户加载中...' : '暂无可访问租户'),
}));
const __VLS_1 = __VLS_0({
    ...{ 'onChange': {} },
    clearable: (false),
    disabled: (__VLS_ctx.loading || !__VLS_ctx.options.length),
    modelValue: (__VLS_ctx.modelValue),
    options: (__VLS_ctx.options),
    placeholder: (__VLS_ctx.loading ? '租户加载中...' : '暂无可访问租户'),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ change: {} },
    { onChange: (__VLS_ctx.handleChange) });
// @ts-ignore
[loading, loading, options, options, modelValue, handleChange,];
var __VLS_2;
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "tenant-context-select__error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
/** @type {__VLS_StyleScopedClasses['tenant-context-select']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-context-select__label']} */ ;
/** @type {__VLS_StyleScopedClasses['tenant-context-select__error']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
