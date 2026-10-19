/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed} from 'vue';

const props = defineProps();
const emit = defineEmits();
const numericValue = computed({
    get: () => props.modelValue ? Number(props.modelValue) : null,
    set: (value) => emit('update:modelValue', value == null ? '' : String(value))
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
/** @type {__VLS_StyleScopedClasses['job-schedule-config__number']} */
;
/** @type {__VLS_StyleScopedClasses['job-schedule-config__number']} */
;
if (__VLS_ctx.scheduleType === 'CRON') {
    // @ts-ignore
    [scheduleType,];
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onInput: (...[$event]) => {
                if (!(__VLS_ctx.scheduleType === 'CRON'))
                    return;
                __VLS_ctx.emit('update:modelValue', $event.target.value);
                // @ts-ignore
                [emit,];
            }
        },
        value: (__VLS_ctx.modelValue),
        autocomplete: "off",
        placeholder: "例如：0 * * * * ?",
        type: "text",
    });
    // @ts-ignore
    [modelValue,];
} else if (__VLS_ctx.scheduleType === 'FIX_RATE') {
    // @ts-ignore
    [scheduleType,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "job-schedule-config__number"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        min: "1",
        placeholder: "请输入执行间隔",
        step: "1",
        type: "number",
    });
    (__VLS_ctx.numericValue);
    // @ts-ignore
    [numericValue,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
} else {
    __VLS_asFunctionalElement(__VLS_elements.input)({
        disabled: true,
        type: "text",
        value: "无需配置",
    });
}
/** @type {__VLS_StyleScopedClasses['job-schedule-config__number']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
