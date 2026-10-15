import { computed, shallowRef, watch } from 'vue';
import SystemDialog from './SystemDialog.vue';
import SystemButton from './SystemButton.vue';
import SystemSelectField from './SystemSelectField.vue';
const props = defineProps();
const emit = defineEmits();
const targetSystemId = shallowRef('');
const targetMenuId = shallowRef('');
const sourceSystemName = computed(() => props.systems.find((system) => String(system.systemId) === String(props.sourceSystemId))?.systemName || '-');
const canSubmit = computed(() => targetSystemId.value !== '' && targetMenuId.value !== '');
watch(() => props.open, (open) => {
    if (open) {
        targetSystemId.value = '';
        targetMenuId.value = '';
    }
});
function handleSystemChange(value) {
    const systemId = Array.isArray(value) ? null : value;
    targetSystemId.value = systemId ?? '';
    targetMenuId.value = '';
    emit('systemChange', systemId);
}
function handleSubmit() {
    if (!canSubmit.value) {
        return;
    }
    emit('submit', {
        targetSystemId: targetSystemId.value,
        targetMenuId: targetMenuId.value
    });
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    confirmText: "确定复制",
    eyebrow: "页面管理",
    title: "复制页面关联",
    width: "min(560px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    confirmText: "确定复制",
    eyebrow: "页面管理",
    title: "复制页面关联",
    width: "min(560px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid system-dialog-grid--single" },
});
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
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.pageName),
    ...{ class: "system-input" },
    disabled: true,
    type: "text",
});
// @ts-ignore
[pageName,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.sourceSystemName),
    ...{ class: "system-input" },
    disabled: true,
    type: "text",
});
// @ts-ignore
[sourceSystemName,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.targetSystemId),
    options: (__VLS_ctx.systems),
    optionLabel: "systemName",
    optionValue: "systemId",
    placeholder: "请选择目标系统",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.targetSystemId),
    options: (__VLS_ctx.systems),
    optionLabel: "systemName",
    optionValue: "systemId",
    placeholder: "请选择目标系统",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ change: {} },
    { onChange: (__VLS_ctx.handleSystemChange) });
// @ts-ignore
[targetSystemId, systems, handleSystemChange,];
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.targetMenuId),
    disabled: (__VLS_ctx.targetSystemId === '' || __VLS_ctx.menus.length === 0),
    options: (__VLS_ctx.menus),
    placeholder: (__VLS_ctx.targetSystemId === '' ? '请先选择目标系统' : __VLS_ctx.menus.length ? '请选择目标菜单' : '当前系统暂无菜单'),
    optionLabel: "label",
    optionValue: "value",
}));
const __VLS_17 = __VLS_16({
    modelValue: (__VLS_ctx.targetMenuId),
    disabled: (__VLS_ctx.targetSystemId === '' || __VLS_ctx.menus.length === 0),
    options: (__VLS_ctx.menus),
    placeholder: (__VLS_ctx.targetSystemId === '' ? '请先选择目标系统' : __VLS_ctx.menus.length ? '请选择目标菜单' : '当前系统暂无菜单'),
    optionLabel: "label",
    optionValue: "value",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
// @ts-ignore
[targetSystemId, targetSystemId, targetMenuId, menus, menus, menus,];
{
    const { footer: __VLS_20 } = __VLS_2.slots;
    const [{ close }] = __VLS_getSlotParameters(__VLS_20);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        variant: "ghost",
    }));
    const __VLS_22 = __VLS_21({
        ...{ 'onClick': {} },
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    let __VLS_24;
    let __VLS_25;
    const __VLS_26 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_27 } = __VLS_23.slots;
    var __VLS_23;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_28 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || !__VLS_ctx.canSubmit),
        variant: "primary",
    }));
    const __VLS_29 = __VLS_28({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading || !__VLS_ctx.canSubmit),
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_28));
    let __VLS_31;
    let __VLS_32;
    const __VLS_33 = ({ click: {} },
        { onClick: (__VLS_ctx.handleSubmit) });
    const { default: __VLS_34 } = __VLS_30.slots;
    // @ts-ignore
    [loading, handleSubmit, canSubmit,];
    (__VLS_ctx.loading ? '复制中...' : '确定复制');
    // @ts-ignore
    [loading,];
    var __VLS_30;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid--single']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
