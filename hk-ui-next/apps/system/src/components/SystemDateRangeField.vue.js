/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemDatePicker from './SystemDatePicker.vue';
const __VLS_props = withDefaults(defineProps(), {
    label: '时间范围',
    type: 'date'
});
const start = defineModel('start', { required: true });
const end = defineModel('end', { required: true });
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
const __VLS_defaults = {
    label: '时间范围',
    type: 'date'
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
/** @type {__VLS_StyleScopedClasses['system-date-range-field__control']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-range-field__control']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-range-field__separator']} */ ;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-date-range-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-date-range-field__label" },
});
(__VLS_ctx.label);
// @ts-ignore
[label,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-date-range-field__control" },
});
/** @type {[typeof SystemDatePicker, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
    modelValue: (__VLS_ctx.start),
    type: (__VLS_ctx.type),
    placeholder: "开始日期",
}));
const __VLS_1 = __VLS_0({
    modelValue: (__VLS_ctx.start),
    type: (__VLS_ctx.type),
    placeholder: "开始日期",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
// @ts-ignore
[start, type,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-date-range-field__separator" },
});
/** @type {[typeof SystemDatePicker, ]} */ ;
// @ts-ignore
const __VLS_4 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
    modelValue: (__VLS_ctx.end),
    type: (__VLS_ctx.type),
    placeholder: "结束日期",
}));
const __VLS_5 = __VLS_4({
    modelValue: (__VLS_ctx.end),
    type: (__VLS_ctx.type),
    placeholder: "结束日期",
}, ...__VLS_functionalComponentArgsRest(__VLS_4));
// @ts-ignore
[type, end,];
/** @type {__VLS_StyleScopedClasses['system-date-range-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-range-field__label']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-range-field__control']} */ ;
/** @type {__VLS_StyleScopedClasses['system-date-range-field__separator']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
