/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { shallowRef, watch } from 'vue';
import { SystemButton } from '@hk/ui';
import SystemDialog from '../../../system/src/components/SystemDialog.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
const props = withDefaults(defineProps(), { options: () => [], loading: false, confirmText: '进入设计' });
const emit = defineEmits();
const selectedDefinitionId = shallowRef(null);
const errorMessage = shallowRef('');
function confirm() {
    if (selectedDefinitionId.value === null) {
        errorMessage.value = '请选择流程定义';
        return;
    }
    emit('confirm', selectedDefinitionId.value);
}
watch(() => props.open, open => {
    if (!open) {
        return;
    }
    selectedDefinitionId.value = null;
    errorMessage.value = '';
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = { options: () => [], loading: false, confirmText: '进入设计' };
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    width: "min(560px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    width: "min(560px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.confirm) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[confirm,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid system-dialog-grid--single" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.selectedDefinitionId),
    disabled: (__VLS_ctx.loading),
    options: (__VLS_ctx.options),
    placeholder: "请选择流程定义",
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.selectedDefinitionId),
    disabled: (__VLS_ctx.loading),
    options: (__VLS_ctx.options),
    placeholder: "请选择流程定义",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[selectedDefinitionId, loading, options,];
if (!__VLS_ctx.loading && __VLS_ctx.options.length === 0) {
    // @ts-ignore
    [loading, options,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-dialog-empty" },
    });
}
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-dialog-error" },
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
{
    const { footer: __VLS_13 } = __VLS_2.slots;
    const __VLS_14 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(__VLS_14, new __VLS_14({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.emit('close');
                // @ts-ignore
                [emit,];
            } });
    const { default: __VLS_21 } = __VLS_17.slots;
    var __VLS_17;
    const __VLS_22 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || __VLS_ctx.selectedDefinitionId === null || __VLS_ctx.options.length === 0),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_24 = __VLS_23({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || __VLS_ctx.selectedDefinitionId === null || __VLS_ctx.options.length === 0),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({ click: {} },
        { onClick: (__VLS_ctx.confirm) });
    const { default: __VLS_29 } = __VLS_25.slots;
    // @ts-ignore
    [confirm, selectedDefinitionId, loading, options,];
    (__VLS_ctx.confirmText);
    // @ts-ignore
    [confirmText,];
    var __VLS_25;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid--single']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
