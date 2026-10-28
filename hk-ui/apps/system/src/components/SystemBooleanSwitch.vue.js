/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import { computed } from 'vue';
const { defineProps, defineEmits, withDefaults, } = {};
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
const __VLS_defaults = {
    activeLabel: '是',
    inactiveLabel: '否',
    disabled: false,
    ariaLabel: '是否开启'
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
void {};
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
__VLS_asFunctionalElement1(__VLS_intrinsics.button, __VLS_intrinsics.button)({
    ...{ onClick: (toggle) },
    'aria-checked': (__VLS_unwrap(active, {})),
    'aria-label': (`${__VLS_ctx.ariaLabel}，当前${__VLS_unwrap(currentLabel, {})}`),
    ...{ class: ({ 'is-active': __VLS_unwrap(active, {}) }) },
    disabled: (__VLS_ctx.disabled),
    ...{ class: "system-boolean-switch" },
    role: "switch",
    type: "button",
});
/** @type {__VLS_StyleScopedClasses['is-active']} */ ;
/** @type {__VLS_StyleScopedClasses['system-boolean-switch']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    ...{ class: "system-boolean-switch__label" },
});
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__label']} */ ;
(__VLS_unwrap(currentLabel, {}));
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
    'aria-hidden': "true",
    ...{ class: "system-boolean-switch__thumb" },
});
/** @type {__VLS_StyleScopedClasses['system-boolean-switch__thumb']} */ ;
// @ts-ignore
[active, active, ariaLabel, currentLabel, currentLabel, disabled,];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
