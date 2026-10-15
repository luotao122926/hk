import { computed, reactive, watch } from 'vue';
import SystemDialog from './SystemDialog.vue';
import SystemSelectField from './SystemSelectField.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    tenantId: undefined,
    tenantCode: '',
    tenantName: '',
    dataSourceKey: '',
    orderNum: 0,
    status: '0',
    remark: ''
});
const dataSourceSelectOptions = computed(() => props.dataSourceOptions.map((item) => ({
    value: item.dataSourceKey,
    label: item.dataSourceKey
})));
const statusOptions = [
    { value: '0', label: '启用' },
    { value: '1', label: '停用' }
];
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        tenantId: undefined,
        tenantCode: '',
        tenantName: '',
        dataSourceKey: '',
        orderNum: 0,
        status: '0',
        remark: '',
        ...value
    });
}, { immediate: true, deep: true });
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
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "租户管理",
    width: "min(720px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "租户管理",
    width: "min(720px, 100%)",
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.tenantCode),
    ...{ class: "system-input" },
    placeholder: "请输入租户编码",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.tenantName),
    ...{ class: "system-input" },
    placeholder: "请输入租户名称",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.dataSourceKey),
    disabled: (__VLS_ctx.optionsLoading),
    options: (__VLS_ctx.dataSourceSelectOptions),
    placeholder: (__VLS_ctx.optionsLoading ? '数据源加载中...' : '请选择数据源键'),
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.dataSourceKey),
    disabled: (__VLS_ctx.optionsLoading),
    options: (__VLS_ctx.dataSourceSelectOptions),
    placeholder: (__VLS_ctx.optionsLoading ? '数据源加载中...' : '请选择数据源键'),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel, optionsLoading, optionsLoading, dataSourceSelectOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{ class: "system-input" },
    min: "0",
    placeholder: "请输入显示顺序",
    type: "number",
});
(__VLS_ctx.localModel.orderNum);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.status),
    options: (__VLS_ctx.statusOptions),
    placeholder: "请选择状态",
}));
const __VLS_14 = __VLS_13({
    modelValue: (__VLS_ctx.localModel.status),
    options: (__VLS_ctx.statusOptions),
    placeholder: "请选择状态",
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
// @ts-ignore
[localModel, statusOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.localModel.remark),
    ...{ class: "system-textarea" },
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel,];
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-input']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-textarea']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
