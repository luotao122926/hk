import { computed, reactive, watch } from 'vue';
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    itemId: undefined, itemCode: '', itemName: '', substituteItemId: undefined,
    substituteItemCode: '', substituteItemName: '', effectiveTime: '', status: '0', remark: ''
});
const substituteOptions = computed(() => props.items.filter(item => item.id !== localModel.itemId));
const itemSelectOptions = computed(() => props.items.map(item => ({
    value: item.id || 0,
    label: `${item.materialName}（${item.materialCode}）`
})));
const substituteSelectOptions = computed(() => substituteOptions.value.map(item => ({
    value: item.id || 0,
    label: `${item.materialName}（${item.materialCode}）`
})));
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, itemId: undefined, itemCode: '', itemName: '', substituteItemId: undefined,
    substituteItemCode: '', substituteItemName: '', status: '0', remark: '', ...value,
    effectiveTime: toInputTime(value.effectiveTime)
}), { immediate: true, deep: true });
function toInputTime(value) {
    if (!value) {
        return '';
    }
    return value.replace(' ', 'T').slice(0, 16);
}
function toApiTime(value) {
    if (!value) {
        return '';
    }
    const normalized = value.replace('T', ' ');
    return normalized.length === 16 ? `${normalized}:00` : normalized;
}
function handleItemChange(value) {
    localModel.itemId = value == null || Array.isArray(value) ? undefined : Number(value);
    const item = props.items.find(option => option.id === localModel.itemId);
    localModel.itemCode = item?.materialCode || '';
    localModel.itemName = item?.materialName || '';
    if (localModel.itemId === localModel.substituteItemId) {
        localModel.substituteItemId = undefined;
        localModel.substituteItemCode = '';
        localModel.substituteItemName = '';
    }
}
function handleSubstituteChange(value) {
    localModel.substituteItemId = value == null || Array.isArray(value) ? undefined : Number(value);
    const item = props.items.find(option => option.id === localModel.substituteItemId);
    localModel.substituteItemCode = item?.materialCode || '';
    localModel.substituteItemName = item?.materialName || '';
}
function handleSubmit() {
    emit('submit', { ...localModel, effectiveTime: toApiTime(localModel.effectiveTime) });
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
/** @type {__VLS_StyleScopedClasses['substitute-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__header']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__footer']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "物料替代料",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "物料替代料",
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
    ...{ class: "substitute-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.itemId),
    options: (__VLS_ctx.itemSelectOptions),
    placeholder: "请选择物料",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.itemId),
    options: (__VLS_ctx.itemSelectOptions),
    placeholder: "请选择物料",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (__VLS_ctx.handleItemChange) });
// @ts-ignore
[localModel, itemSelectOptions, handleItemChange,];
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.substituteItemId),
    options: (__VLS_ctx.substituteSelectOptions),
    placeholder: "请选择替代料",
}));
const __VLS_17 = __VLS_16({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.localModel.substituteItemId),
    options: (__VLS_ctx.substituteSelectOptions),
    placeholder: "请选择替代料",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_19;
let __VLS_20;
const __VLS_21 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (__VLS_ctx.handleSubstituteChange) });
// @ts-ignore
[localModel, substituteSelectOptions, handleSubstituteChange,];
var __VLS_18;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.itemCode),
    disabled: true,
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.substituteItemCode),
    disabled: true,
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemDatePicker, ]} */ ;
// @ts-ignore
const __VLS_23 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
    modelValue: (__VLS_ctx.localModel.effectiveTime),
    type: "datetime-local",
}));
const __VLS_24 = __VLS_23({
    modelValue: (__VLS_ctx.localModel.effectiveTime),
    type: "datetime-local",
}, ...__VLS_functionalComponentArgsRest(__VLS_23));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof BasicDataStatusSwitch, ]} */ ;
// @ts-ignore
const __VLS_27 = __VLS_asFunctionalComponent(BasicDataStatusSwitch, new BasicDataStatusSwitch({
    modelValue: (__VLS_ctx.localModel.status),
}));
const __VLS_28 = __VLS_27({
    modelValue: (__VLS_ctx.localModel.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_27));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "substitute-dialog__full" },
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
/** @type {__VLS_StyleScopedClasses['substitute-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['substitute-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
