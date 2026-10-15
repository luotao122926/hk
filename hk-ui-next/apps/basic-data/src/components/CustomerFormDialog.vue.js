import { reactive, watch } from 'vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    customerCode: '', customerName: '', customerLevel: '', contactPhone: '',
    address: '', status: '0', remark: ''
});
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, customerCode: '', customerName: '', customerLevel: '', contactPhone: '',
    address: '', status: '0', remark: '', ...value
}), { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', { ...localModel });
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
/** @type {__VLS_StyleScopedClasses['customer-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "客户资料",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "客户资料",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [errorMessage, loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "customer-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入客户编码",
});
(__VLS_ctx.localModel.customerCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
    placeholder: "请输入客户名称",
});
(__VLS_ctx.localModel.customerName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "20",
    placeholder: "请输入客户等级",
});
(__VLS_ctx.localModel.customerLevel);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    inputmode: "tel",
    maxlength: "32",
    placeholder: "例如 +86-13800138000",
});
(__VLS_ctx.localModel.contactPhone);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "customer-dialog__full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "500",
    placeholder: "请输入客户地址",
});
(__VLS_ctx.localModel.address);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(BasicDataStatusSwitch, new BasicDataStatusSwitch({
    modelValue: (__VLS_ctx.localModel.status),
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "customer-dialog__full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.localModel.remark),
    maxlength: "500",
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel,];
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['customer-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__full']} */ ;
/** @type {__VLS_StyleScopedClasses['customer-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
