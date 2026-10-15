import { computed, reactive, watch } from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({ orgCode: '', orgName: '', parentId: 0, status: '0', remark: '' });
const parentOptions = computed(() => props.options.filter(option => option.id !== localModel.id));
const parentSelectOptions = computed(() => [
    { value: 0, label: '根组织' },
    ...parentOptions.value.map(option => ({ value: option.id || 0, label: `${option.orgName}（${option.orgCode}）` }))
]);
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, orgCode: '', orgName: '', parentId: 0, status: '0', remark: '', ...value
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
/** @type {__VLS_StyleScopedClasses['organization-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "组织资料",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "组织资料",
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
    ...{ class: "organization-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入组织代码",
});
(__VLS_ctx.localModel.orgCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
    placeholder: "请输入组织名称",
});
(__VLS_ctx.localModel.orgName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.parentId),
    clearable: (false),
    options: (__VLS_ctx.parentSelectOptions),
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.parentId),
    clearable: (false),
    options: (__VLS_ctx.parentSelectOptions),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel, parentSelectOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */ ;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(BasicDataStatusSwitch, new BasicDataStatusSwitch({
    modelValue: (__VLS_ctx.localModel.status),
}));
const __VLS_14 = __VLS_13({
    modelValue: (__VLS_ctx.localModel.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "organization-dialog__full" },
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
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['organization-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
