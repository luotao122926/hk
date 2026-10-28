import { computed, reactive, watch } from 'vue';
import SystemDatePicker from '../../../system/src/components/SystemDatePicker.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import SystemBooleanSwitch from '../../../system/src/components/SystemBooleanSwitch.vue';
import BasicDataStatusSwitch from './BasicDataStatusSwitch.vue';
import BasicDataFormDialog from './BasicDataFormDialog.vue';
const { defineProps, defineEmits, } = {};
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    primaryItemCode: '', substituteItemCode: '', altPriority: 1, drawQty: 1,
    dmdUsageRule: '', effectiveFrom: '', effectiveTo: '', enabledFlag: '是', subExtraCost: null,
    status: '0', remark: ''
});
const itemOptions = computed(() => props.items.map(item => ({
    value: item.itemCode, label: `${item.itemName}（${item.itemCode}）`
})));
const substituteOptions = computed(() => itemOptions.value.filter(item => item.value !== localModel.primaryItemCode));
watch(() => props.modelValue, value => Object.assign(localModel, {
    id: undefined, primaryItemCode: '', substituteItemCode: '', altPriority: 1, drawQty: 1,
    dmdUsageRule: '', effectiveFrom: '', effectiveTo: '', enabledFlag: '是', subExtraCost: null,
    status: '0', remark: '', ...value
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
const __VLS_0 = BasicDataFormDialog || BasicDataFormDialog;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
    // @ts-ignore
    ...{ 'onClose': {} }, ...{ 'onSubmit': {} }, errorMessage: (__VLS_ctx.errorMessage), loading: (__VLS_ctx.loading), open: (__VLS_ctx.open), title: (__VLS_ctx.title), eyebrow: "替代料数据",
}));
const __VLS_2 = __VLS_1({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "替代料数据",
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
    ...{ class: "system-dialog-grid" },
});
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "primaryItemCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_9 = SystemSelectField;
// @ts-ignore
const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
    // @ts-ignore
    modelValue: (localModel.value.primaryItemCode), options: (__VLS_unwrap(itemOptions, {})), placeholder: "请选择主物料",
}));
const __VLS_11 = __VLS_10({
    modelValue: (localModel.value.primaryItemCode),
    options: (__VLS_unwrap(itemOptions, {})),
    placeholder: "请选择主物料",
}, ...__VLS_functionalComponentArgsRest(__VLS_10));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "substituteItemCode",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_14 = SystemSelectField;
// @ts-ignore
const __VLS_15 = __VLS_asFunctionalComponent1(__VLS_14, new __VLS_14({
    // @ts-ignore
    modelValue: (localModel.value.substituteItemCode), options: (__VLS_unwrap(substituteOptions, {})), placeholder: "请选择替代物料",
}));
const __VLS_16 = __VLS_15({
    modelValue: (localModel.value.substituteItemCode),
    options: (__VLS_unwrap(substituteOptions, {})),
    placeholder: "请选择替代物料",
}, ...__VLS_functionalComponentArgsRest(__VLS_15));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "altPriority",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    max: "99",
    min: "0",
    step: "1",
    type: "number",
});
(localModel.value.altPriority);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "drawQty",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    max: "99999.9999",
    min: "0.0001",
    step: "0.0001",
    type: "number",
});
(localModel.value.drawQty);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "dmdUsageRule",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    maxlength: "20",
    placeholder: "请输入需求用法编码",
});
(localModel.value.dmdUsageRule);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "subExtraCost",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.input)({
    placeholder: "可为空",
    step: "0.0001",
    type: "number",
});
(localModel.value.subExtraCost);
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "effectiveFrom",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_19 = SystemDatePicker;
// @ts-ignore
const __VLS_20 = __VLS_asFunctionalComponent1(__VLS_19, new __VLS_19({
    // @ts-ignore
    modelValue: (localModel.value.effectiveFrom), type: "date",
}));
const __VLS_21 = __VLS_20({
    modelValue: (localModel.value.effectiveFrom),
    type: "date",
}, ...__VLS_functionalComponentArgsRest(__VLS_20));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "effectiveTo",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_24 = SystemDatePicker;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent1(__VLS_24, new __VLS_24({
    // @ts-ignore
    modelValue: (localModel.value.effectiveTo), type: "date",
}));
const __VLS_26 = __VLS_25({
    modelValue: (localModel.value.effectiveTo),
    type: "date",
}, ...__VLS_functionalComponentArgsRest(__VLS_25));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "enabledFlag",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_29 = SystemBooleanSwitch;
// @ts-ignore
const __VLS_30 = __VLS_asFunctionalComponent1(__VLS_29, new __VLS_29({
    // @ts-ignore
    modelValue: (localModel.value.enabledFlag), activeValue: "是", inactiveValue: "否",
}));
const __VLS_31 = __VLS_30({
    modelValue: (localModel.value.enabledFlag),
    activeValue: "是",
    inactiveValue: "否",
}, ...__VLS_functionalComponentArgsRest(__VLS_30));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "status",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
const __VLS_34 = BasicDataStatusSwitch;
// @ts-ignore
const __VLS_35 = __VLS_asFunctionalComponent1(__VLS_34, new __VLS_34({
    // @ts-ignore
    modelValue: (localModel.value.status),
}));
const __VLS_36 = __VLS_35({
    modelValue: (localModel.value.status),
}, ...__VLS_functionalComponentArgsRest(__VLS_35));
__VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "remark",
});
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
__VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({});
__VLS_asFunctionalElement1(__VLS_intrinsics.textarea)({
    value: (localModel.value.remark),
    maxlength: "500",
    rows: "3",
});
// @ts-ignore
[localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, localModel, itemOptions, substituteOptions,];
var __VLS_3;
var __VLS_4;
// @ts-ignore
[];
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
