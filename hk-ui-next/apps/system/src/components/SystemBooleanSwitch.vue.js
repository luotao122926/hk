/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
const props = withDefaults(defineProps(), {
    activeLabel: '是',
    inactiveLabel: '否',
    disabled: false,
    ariaLabel: '是否开启'
});
const emit = defineEmits();
const active = computed(() => String(props.modelValue) === String(props.activeValue));
const currentLabel = computed(() => active.value ? props.activeLabel : props.inactiveLabel);
function toggle() {
    if (props.disabled) {
        return;
    }
    const value = active.value ? props.inactiveValue : props.activeValue;
    emit('update:modelValue', value);
    emit('change', value);
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {
    activeLabel: '是',
    inactiveLabel: '否',
    disabled: false,
    ariaLabel: '是否开启'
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
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__label']} */ ;
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__thumb']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__thumb']} */ ;
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (__VLS_ctx.toggle) },
    'aria-checked': (__VLS_ctx.active),
    'aria-label': (`${__VLS_ctx.ariaLabel}，当前${__VLS_ctx.currentLabel}`),
    ...{ class: ({ 'is-active': __VLS_ctx.active }) },
    disabled: (__VLS_ctx.disabled),
    ...{ class: "system-boolean-switch" },
    role: "switch",
    type: "button",
});
// @ts-ignore
[toggle, active, active, ariaLabel, currentLabel, disabled,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "system-boolean-switch__label" },
});
(__VLS_ctx.currentLabel);
// @ts-ignore
[currentLabel,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    'aria-hidden': "true",
    ...{ class: "system-boolean-switch__thumb" },
});
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__label']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__thumb']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
