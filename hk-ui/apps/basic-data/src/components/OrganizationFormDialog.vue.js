import { computed, reactive, watch } from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const { defineProps, defineEmits, } = {};
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    orgCode: '',
    orgName: '',
    parentOrgCode: '',
    orgLevel: 1,
    enabledFlag: '是',
    status: '0',
    remark: ''
});
const parentOptions = computed(() => props.options.filter(option => option.id !== localModel.id));
const parentSelectOptions = computed(() => [
    { value: '', label: '根组织' },
    ...parentOptions.value.map(option => ({ value: option.orgCode, label: `${option.orgName}（${option.orgCode}）` }))
]);
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, orgCode: '', orgName: '', parentId: 0, status: '0', remark: '', ...value
}), { immediate: true, deep: true });
function handleSubmit() {
    emit('submit', { ...localModel });
}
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
// @ts-ignore
__VLS_withDotValue(localModel, {});
void {};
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
const __VLS_0 = BasicDataFormDialog || BasicDataFormDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{ 'onClose': {} }, ...{ 'onSubmit': {} }, errorMessage: (__VLS_ctx.errorMessage), loading: (__VLS_ctx.loading), open: (__VLS_ctx.open), title: (__VLS_ctx.title), eyebrow: "组织资料",
}));
const __VLS_2 = __VLS_1({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "组织资料",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
const __VLS_6 = {
    /** @type {typeof __VLS_5.close} */
    onClose: // @ts-ignore
    (...[$event]) => {
        void $event;
        return (__VLS_unwrap(emit, {})('close'));
        // @ts-ignore
        [errorMessage, loading, open, title, emit,];
    },
};
void __VLS_6;
const __VLS_7 = {
    /** @type {typeof __VLS_5.submit} */
    onSubmit: (handleSubmit),
};
void __VLS_7;
const { default: __VLS_8 } = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{ class: "organization-dialog__grid system-dialog-grid" },
});
/** @type {__VLS_StyleScopedClasses['organization-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    'data-column-code': "orgCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "20",
    placeholder: "请输入组织代码",
});
(localModel.value.orgCode);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    'data-column-code': "orgName",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "50",
    placeholder: "请输入组织名称",
});
(localModel.value.orgName);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    'data-column-code': "parentOrgCode",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = SystemSelectField;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    modelValue: (localModel.value.parentOrgCode), clearable: (false), options: (__VLS_unwrap(parentSelectOptions, {})),
}));
const __VLS_11 = __VLS_10({
    modelValue: (localModel.value.parentOrgCode),
    clearable: (false),
    options: (__VLS_unwrap(parentSelectOptions, {})),
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    'data-column-code': "orgLevel",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    max: "99",
    min: "1",
    step: "1",
    type: "number",
});
(localModel.value.orgLevel);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    'data-column-code': "enabledFlag",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_14 = SystemSelectField;
// @ts-ignore
const __VLS_15 = __VLS_asFunctionalComponent1(__VLS_14, new __VLS_14({
    // @ts-ignore
    modelValue: (localModel.value.enabledFlag), clearable: (false), options: ([{ value: '是', label: '是' }, { value: '否', label: '否' }]),
}));
const __VLS_16 = __VLS_15({
    modelValue: (localModel.value.enabledFlag),
    clearable: (false),
    options: ([{ value: '是', label: '是' }, { value: '否', label: '否' }]),
}, ...__VLS_functionalComponentArgsRest(__VLS_15));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_19 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_20 = __VLS_asFunctionalComponent1(__VLS_19, new __VLS_19({
    // @ts-ignore
    modelValue: (localModel.value.status),
}));
const __VLS_21 = __VLS_20({
    modelValue: (localModel.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_20));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "organization-dialog__full" },
});
/** @type {__VLS_StyleScopedClasses['organization-dialog__full']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.remark),
    maxlength: "500",
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel, localModel, localModel, localModel, localModel, localModel, localModel, parentSelectOptions,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
