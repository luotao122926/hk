import {computed, reactive, watch} from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';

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
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "产品组规格",
}));
const __VLS_1 = __VLS_0({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "产品组规格",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [errorMessage, loading, open, title, emit,];
        }
    });
const __VLS_6 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handleSubmit)});
var __VLS_7 = {};
const {default: __VLS_8} = __VLS_2.slots;
// @ts-ignore
[handleSubmit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "group-specification-dialog__grid system-dialog-grid"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.localModel.productGroupId),
    options: (__VLS_ctx.productFamilySelectOptions),
    placeholder: "请选择产品组",
}));
const __VLS_10 = __VLS_9({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.localModel.productGroupId),
    options: (__VLS_ctx.productFamilySelectOptions),
    placeholder: "请选择产品组",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({'update:modelValue': {}},
    {'onUpdate:modelValue': (__VLS_ctx.handleProductFamilyChange)});
// @ts-ignore
[localModel, productFamilySelectOptions, handleProductFamilyChange,];
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.productGroupCode),
    disabled: true,
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.productGroupName),
    disabled: true,
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "255",
    placeholder: "请输入规格名称",
});
(__VLS_ctx.localModel.specification);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "group-specification-dialog__full"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.localModel.specificationData),
    maxlength: "10000",
    placeholder: "请输入规格数据，可使用 JSON 格式",
    rows: "6",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */
;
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
    ...{class: "group-specification-dialog__full"},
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
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__full']} */
;
/** @type {__VLS_StyleScopedClasses['group-specification-dialog__full']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
