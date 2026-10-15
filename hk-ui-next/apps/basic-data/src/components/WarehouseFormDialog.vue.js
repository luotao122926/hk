import { computed, reactive, watch } from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    warehouseCode: '', warehouseName: '', orgId: undefined, orgCode: '', orgName: '',
    warehouseAddress: '', status: '0', remark: ''
});
const organizationSelectOptions = computed(() => props.organizations.map(organization => ({
    value: organization.id || 0,
    label: `${organization.orgName}（${organization.orgCode}）`
})));
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined,
    warehouseCode: '',
    warehouseName: '',
    orgId: undefined,
    orgCode: '',
    orgName: '',
    warehouseAddress: '',
    status: '0',
    remark: '',
    ...value
}), { immediate: true, deep: true });
function handleOrganizationChange(value) {
    localModel.orgId = value == null || Array.isArray(value) ? undefined : Number(value);
    const organization = props.organizations.find(option => option.id === localModel.orgId);
    localModel.orgCode = organization?.orgCode || '';
    localModel.orgName = organization?.orgName || '';
}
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
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "仓库资料",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "仓库资料",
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
    ...{ class: "warehouse-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入仓库代码",
});
(__VLS_ctx.localModel.warehouseCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
    placeholder: "请输入仓库名称",
});
(__VLS_ctx.localModel.warehouseName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.orgId),
    options: (__VLS_ctx.organizationSelectOptions),
    placeholder: "请选择所属组织",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.orgId),
    options: (__VLS_ctx.organizationSelectOptions),
    placeholder: "请选择所属组织",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (__VLS_ctx.handleOrganizationChange) });
// @ts-ignore
[localModel, organizationSelectOptions, handleOrganizationChange,];
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.orgCode),
    disabled: true,
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "warehouse-dialog__full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "255",
    placeholder: "请输入仓库地址",
});
(__VLS_ctx.localModel.warehouseAddress);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(BasicDataStatusSwitch, new BasicDataStatusSwitch({
    modelValue: (__VLS_ctx.localModel.status),
}));
const __VLS_17 = __VLS_16({
    modelValue: (__VLS_ctx.localModel.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "warehouse-dialog__full" },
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
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__full']} */ ;
/** @type {__VLS_StyleScopedClasses['warehouse-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
