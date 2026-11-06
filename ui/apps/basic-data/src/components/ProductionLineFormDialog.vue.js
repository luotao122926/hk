import {reactive, watch} from 'vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';

const {defineProps, defineEmits,} = {};
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    lineCode: '', lineName: '', orgId: undefined, orgCode: '', orgName: '', status: '0', remark: ''
});
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined,
    lineCode: '',
    lineName: '',
    orgId: undefined,
    orgCode: '',
    orgName: '',
    status: '0',
    remark: '',
    ...value
}), {immediate: true, deep: true});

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
/** @type {__VLS_StyleScopedClasses['item-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__header']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__footer']} */
;
/** @type {__VLS_StyleScopedClasses['item-btn']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['item-dialog__full']} */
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
    eyebrow: "产线资料",
}));
const __VLS_2 = __VLS_1({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "产线资料",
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
    ...{class: "item-dialog__grid system-dialog-grid"},
});
/** @type {__VLS_StyleScopedClasses['item-dialog__grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "64",
    placeholder: "请输入产线编码",
});
(localModel.value.lineCode);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "100",
    placeholder: "请输入产线名称",
});
(localModel.value.lineName);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    min: "1",
    placeholder: "请输入组织ID",
    type: "number",
});
(localModel.value.orgId);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "64",
    placeholder: "请输入组织编码",
});
(localModel.value.orgCode);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "100",
    placeholder: "请输入组织名称",
});
(localModel.value.orgName);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    modelValue: (localModel.value.status),
}));
const __VLS_11 = __VLS_10({
    modelValue: (localModel.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{class: "item-dialog__full"},
});
/** @type {__VLS_StyleScopedClasses['item-dialog__full']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.remark),
    maxlength: "500",
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel, localModel, localModel, localModel, localModel, localModel, localModel,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
