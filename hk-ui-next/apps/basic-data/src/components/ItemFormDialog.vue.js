import { computed, reactive, watch } from 'vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    materialCode: '', materialName: '', productGroupId: undefined, productGroupCode: '', productGroupName: '',
    manufacturingEnabled: '0', purchasingEnabled: '0', materialCategory: 'FINISHED', unit: '', grade: 0,
    packagingType: '', manufacturingCycle: 0, purchasingCycle: 0, keyMaterial: '0',
    customSpecEnabled: '0', status: '0', remark: ''
});
const productGroupSelectOptions = computed(() => props.productGroups.map(productGroup => ({
    value: productGroup.id || 0,
    label: `${productGroup.productGroupName}（${productGroup.productGroupCode}）`
})));
const materialCategoryOptions = [
    { value: 'FINISHED', label: '成品' },
    { value: 'SEMI_FINISHED', label: '半成品' },
    { value: 'RAW_MATERIAL', label: '原材料' }
];
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined,
    materialCode: '',
    materialName: '',
    productGroupId: undefined,
    productGroupCode: '',
    productGroupName: '',
    manufacturingEnabled: '0',
    purchasingEnabled: '0',
    materialCategory: 'FINISHED',
    unit: '',
    grade: 0,
    packagingType: '',
    manufacturingCycle: 0,
    purchasingCycle: 0,
    keyMaterial: '0',
    customSpecEnabled: '0',
    status: '0',
    remark: '',
    ...value
}), { immediate: true, deep: true });
function handleProductGroupChange(value) {
    localModel.productGroupId = value == null || Array.isArray(value) ? undefined : Number(value);
    const productGroup = props.productGroups.find(option => option.id === localModel.productGroupId);
    localModel.productGroupCode = productGroup?.productGroupCode || '';
    localModel.productGroupName = productGroup?.productGroupName || '';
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
/** @type {__VLS_StyleScopedClasses['material-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['material-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "物料主数据",
    width: "min(900px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "物料主数据",
    width: "min(900px, 100%)",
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
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({
    ...{ class: "material-dialog__section-title system-dialog-section-label" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "material-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入物料代码",
});
(__VLS_ctx.localModel.materialCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
    placeholder: "请输入物料名称",
});
(__VLS_ctx.localModel.materialName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.productGroupId),
    options: (__VLS_ctx.productGroupSelectOptions),
    placeholder: "请选择产品组",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.productGroupId),
    options: (__VLS_ctx.productGroupSelectOptions),
    placeholder: "请选择产品组",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (__VLS_ctx.handleProductGroupChange) });
// @ts-ignore
[localModel, productGroupSelectOptions, handleProductGroupChange,];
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
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.materialCategory),
    clearable: (false),
    options: (__VLS_ctx.materialCategoryOptions),
}));
const __VLS_17 = __VLS_16({
    modelValue: (__VLS_ctx.localModel.materialCategory),
    clearable: (false),
    options: (__VLS_ctx.materialCategoryOptions),
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
// @ts-ignore
[localModel, materialCategoryOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "32",
    placeholder: "例如：件、千克、米",
});
(__VLS_ctx.localModel.unit);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    step: "1",
    type: "number",
});
(__VLS_ctx.localModel.grade);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入包装类型",
});
(__VLS_ctx.localModel.packagingType);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({
    ...{ class: "material-dialog__section-title system-dialog-section-label" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "material-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    step: "1",
    type: "number",
});
(__VLS_ctx.localModel.manufacturingCycle);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    step: "1",
    type: "number",
});
(__VLS_ctx.localModel.purchasingCycle);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_20 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.manufacturingEnabled),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}));
const __VLS_21 = __VLS_20({
    modelValue: (__VLS_ctx.localModel.manufacturingEnabled),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}, ...__VLS_functionalComponentArgsRest(__VLS_20));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_24 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.purchasingEnabled),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}));
const __VLS_25 = __VLS_24({
    modelValue: (__VLS_ctx.localModel.purchasingEnabled),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}, ...__VLS_functionalComponentArgsRest(__VLS_24));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({
    ...{ class: "material-dialog__section-title system-dialog-section-label" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "material-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.keyMaterial),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}));
const __VLS_29 = __VLS_28({
    modelValue: (__VLS_ctx.localModel.keyMaterial),
    activeLabel: "是",
    activeValue: "1",
    inactiveLabel: "否",
    inactiveValue: "0",
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_32 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.customSpecEnabled),
    activeLabel: "已启用",
    activeValue: "1",
    inactiveLabel: "未启用",
    inactiveValue: "0",
}));
const __VLS_33 = __VLS_32({
    modelValue: (__VLS_ctx.localModel.customSpecEnabled),
    activeLabel: "已启用",
    activeValue: "1",
    inactiveLabel: "未启用",
    inactiveValue: "0",
}, ...__VLS_functionalComponentArgsRest(__VLS_32));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */ ;
// @ts-ignore
const __VLS_36 = __VLS_asFunctionalComponent(BasicDataStatusSwitch, new BasicDataStatusSwitch({
    modelValue: (__VLS_ctx.localModel.status),
}));
const __VLS_37 = __VLS_36({
    modelValue: (__VLS_ctx.localModel.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_36));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "material-dialog__full" },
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
/** @type {__VLS_StyleScopedClasses['material-dialog__section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section-label']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section-label']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__section-title']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-section-label']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['material-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
