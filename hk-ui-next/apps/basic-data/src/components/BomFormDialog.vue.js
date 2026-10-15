import { reactive, watch } from 'vue';
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    materialCode: '', materialName: '', parentMaterialCode: '', parentMaterialName: '',
    quantity: 1, virtualPart: '0', version: '', status: '0', remark: ''
});
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, materialCode: '', materialName: '', parentMaterialCode: '', parentMaterialName: '',
    quantity: 1, virtualPart: '0', version: '', status: '0', remark: '', ...value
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
/** @type {__VLS_StyleScopedClasses['bom-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['bom-dialog__full']} */ ;
/** @type {[typeof BasicDataFormDialog, typeof BasicDataFormDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(BasicDataFormDialog, new BasicDataFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "标准BOM数据",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "标准BOM数据",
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
    ...{ class: "bom-dialog__grid system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入父件编码",
});
(__VLS_ctx.localModel.parentMaterialCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "100",
    placeholder: "请输入父件名称",
});
(__VLS_ctx.localModel.parentMaterialName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入物料编码",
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
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0.000001",
    step: "0.000001",
    type: "number",
});
(__VLS_ctx.localModel.quantity);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
    placeholder: "请输入版本号",
});
(__VLS_ctx.localModel.version);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.virtualPart),
    activeLabel: "是",
    activeValue: "1",
    'aria-label': "是否虚拟件",
    inactiveLabel: "否",
    inactiveValue: "0",
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.virtualPart),
    activeLabel: "是",
    activeValue: "1",
    'aria-label': "是否虚拟件",
    inactiveLabel: "否",
    inactiveValue: "0",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel,];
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
    ...{ class: "bom-dialog__full" },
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
/** @type {__VLS_StyleScopedClasses['bom-dialog__grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['bom-dialog__full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
