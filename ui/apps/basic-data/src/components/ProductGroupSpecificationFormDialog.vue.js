import {computed, reactive, watch} from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';

const {defineProps, defineEmits,} = {};
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    productGroupId: undefined, productGroupCode: '', productGroupName: '', specification: '',
    specificationData: '', status: '0', remark: ''
});
const productFamilySelectOptions = computed(() => props.productFamilies.map(productFamily => ({
    value: productFamily.id || 0,
    label: `${productFamily.productFamilyName}（${productFamily.productFamilyCode}）`
})));
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, productGroupId: undefined, productGroupCode: '', productGroupName: '', specification: '',
    specificationData: '', status: '0', remark: '', ...value
}), {immediate: true, deep: true});

function handleProductFamilyChange(value) {
    localModel.productGroupId = value == null || Array.isArray(value) ? undefined : Number(value);
    const productFamily = props.productFamilies.find(option => option.id === localModel.productGroupId);
    localModel.productGroupCode = productFamily?.productFamilyCode || '';
    localModel.productGroupName = productFamily?.productFamilyName || '';
}

function handleSubmit() {
    emit('submit', {...localModel});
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
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__footer']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-btn']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__full']} */
;
const __VLS_0 = BasicDataFormDialog || BasicDataFormDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{'onClose': {}}, ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "产品组规格",
}));
const __VLS_2 = __VLS_1({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "产品组规格",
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
const {default: __VLS_8} = __VLS_nonNull(__VLS_3.slots);
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "group-specification-dialog__grid system-dialog-grid"},
});
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = SystemSelectField;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    ...{'onUpdate:modelValue': {}},
    modelValue: (localModel.value.productGroupId),
    options: (__VLS_unwrap(productFamilySelectOptions, {})),
    placeholder: "请选择产品组",
}));
const __VLS_11 = __VLS_10({
    ...{'onUpdate:modelValue': {}},
    modelValue: (localModel.value.productGroupId),
    options: (__VLS_unwrap(productFamilySelectOptions, {})),
    placeholder: "请选择产品组",
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
let __VLS_14;
const __VLS_15 = {
    /** @type {typeof __VLS_14.'update:modelValue'} */
    'onUpdate:modelValue': (handleProductFamilyChange),
};
void __VLS_15;
var __VLS_12;
var __VLS_13;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (localModel.value.productGroupCode),
    disabled: true,
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    value: (localModel.value.productGroupName),
    disabled: true,
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "255",
    placeholder: "请输入规格名称",
});
(localModel.value.specification);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "group-specification-dialog__full"},
});
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__full']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.specificationData),
    maxlength: "10000",
    placeholder: "请输入规格数据，可使用 JSON 格式",
    rows: "6",
});
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_16 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_17 = __VLS_asFunctionalComponent1(__VLS_16, new __VLS_16({
    // @ts-ignore
    modelValue: (localModel.value.status),
}));
const __VLS_18 = __VLS_17({
    modelValue: (localModel.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_17));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "group-specification-dialog__full"},
});
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__full']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.remark),
    maxlength: "500",
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel, localModel, localModel, localModel, localModel, localModel, localModel, productFamilySelectOptions,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
