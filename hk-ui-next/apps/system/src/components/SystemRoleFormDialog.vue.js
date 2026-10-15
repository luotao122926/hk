/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from './SystemSelectField.vue';
import SystemDialog from './SystemDialog.vue';
import SystemButton from './SystemButton.vue';
import { reactive, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    roleId: undefined,
    roleName: '',
    roleKey: '',
    roleSort: 0,
    status: '0',
    remark: ''
});
watch(() => props.modelValue, (value) => {
    form.roleId = value.roleId;
    form.roleName = value.roleName || '';
    form.roleKey = value.roleKey || '';
    form.roleSort = value.roleSort ?? 0;
    form.status = value.status || '0';
    form.remark = value.remark || '';
}, { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', {
        ...form,
        roleName: form.roleName.trim(),
        roleKey: form.roleKey.trim(),
        remark: form.remark?.trim()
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
    title: (__VLS_ctx.title),
    eyebrow: "角色管理",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "角色管理",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.form.roleName),
    placeholder: "请输入角色名称",
    type: "text",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.form.roleKey),
    placeholder: "请输入权限字符",
    type: "text",
});
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.form.roleSort);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea, __VLS_elements.textarea)({
    value: (__VLS_ctx.form.remark),
    placeholder: "请输入备注",
    rows: "4",
});
// @ts-ignore
[form,];
{
    const { footer: __VLS_13 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_13);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_14 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_15 = __VLS_14({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_14));
    let __VLS_17;
    let __VLS_18;
    const __VLS_19 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_20 } = __VLS_16.slots;
    var __VLS_16;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_22 = __VLS_21({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    let __VLS_24;
    let __VLS_25;
    const __VLS_26 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_27 } = __VLS_23.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '提交中...' : '提交');
    // @ts-ignore
    [loading,];
    var __VLS_23;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
