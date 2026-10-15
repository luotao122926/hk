/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from './SystemSelectField.vue';
import SystemBooleanSwitch from './SystemBooleanSwitch.vue';
import SystemButton from './SystemButton.vue';
import SystemDialog from './SystemDialog.vue';
import { reactive, shallowRef, watch } from 'vue';
const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    channelCode: '',
    apiCode: '',
    direction: 'OUTBOUND',
    operationType: 'PULL'
});
const headerParamsText = shallowRef('{}');
const bodyParamsText = shallowRef('{}');
const formError = shallowRef('');
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, value);
    headerParamsText.value = JSON.stringify(value.requestHeaderParams || {}, null, 2);
    bodyParamsText.value = JSON.stringify(value.requestBodyParams || {}, null, 2);
    formError.value = '';
}, { immediate: true, deep: true });
function parseObject(text, fieldName) {
    const value = JSON.parse(text || '{}');
    if (!value || Array.isArray(value) || typeof value !== 'object') {
        throw new Error(`${fieldName}必须是 JSON 对象`);
    }
    return value;
}
function handleSubmit() {
    formError.value = '';
    try {
        emit('submit', {
            ...localModel,
            requestHeaderParams: parseObject(headerParamsText.value, '请求头参数'),
            requestBodyParams: parseObject(bodyParamsText.value, '请求体参数')
        });
    }
    catch (error) {
        formError.value = error instanceof Error ? error.message : '请求参数格式不正确';
    }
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
/** @type {__VLS_StyleScopedClasses['dialog-header']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-close']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-btn']} */ ;
/** @type {__VLS_StyleScopedClasses['integration-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "系统接口",
    width: "min(900px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "系统接口",
    width: "min(900px, 100%)",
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid integration-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.channelCode),
    placeholder: "请输入系统编码",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.channelName),
    placeholder: "请输入系统名称",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.apiCode),
    placeholder: "请输入接口编码",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.apiName),
    placeholder: "请输入接口名称",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.direction),
    options: ([{ value: 'INBOUND', label: '第三方访问当前服务' }, { value: 'OUTBOUND', label: '当前服务访问第三方' }]),
    placeholder: "请选择",
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.direction),
    options: ([{ value: 'INBOUND', label: '第三方访问当前服务' }, { value: 'OUTBOUND', label: '当前服务访问第三方' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.operationType),
    options: ([{ value: 'PULL', label: '拉取' }, { value: 'PUSH', label: '推送' }]),
    placeholder: "请选择",
}));
const __VLS_14 = __VLS_13({
    modelValue: (__VLS_ctx.localModel.operationType),
    options: ([{ value: 'PULL', label: '拉取' }, { value: 'PUSH', label: '推送' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_17 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.requestMethod),
    options: ([{ value: 'GET', label: 'GET' }, { value: 'POST', label: 'POST' }, { value: 'PUT', label: 'PUT' }, { value: 'DELETE', label: 'DELETE' }]),
    placeholder: "请选择",
}));
const __VLS_18 = __VLS_17({
    modelValue: (__VLS_ctx.localModel.requestMethod),
    options: ([{ value: 'GET', label: 'GET' }, { value: 'POST', label: 'POST' }, { value: 'PUT', label: 'PUT' }, { value: 'DELETE', label: 'DELETE' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_17));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.localModel.sortOrder);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.baseUrl),
    placeholder: "https://api.example.com",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.requestPath),
    placeholder: "/api/data",
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.headerParamsText),
    rows: "5",
    spellcheck: "false",
});
// @ts-ignore
[headerParamsText,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.bodyParamsText),
    rows: "6",
    spellcheck: "false",
});
// @ts-ignore
[bodyParamsText,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_21 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.batchEnabled),
    activeValue: (true),
    inactiveValue: (false),
    'aria-label': "是否分批",
}));
const __VLS_22 = __VLS_21({
    modelValue: (__VLS_ctx.localModel.batchEnabled),
    activeValue: (true),
    inactiveValue: (false),
    'aria-label': "是否分批",
}, ...__VLS_functionalComponentArgsRest(__VLS_21));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_25 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.batchParamPosition),
    options: ([{ value: 'HEADER', label: '请求头' }, { value: 'QUERY', label: '查询参数' }, { value: 'BODY', label: '请求体' }]),
    placeholder: "请选择",
}));
const __VLS_26 = __VLS_25({
    modelValue: (__VLS_ctx.localModel.batchParamPosition),
    options: ([{ value: 'HEADER', label: '请求头' }, { value: 'QUERY', label: '查询参数' }, { value: 'BODY', label: '请求体' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_25));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.batchNoParam),
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    value: (__VLS_ctx.localModel.batchSizeParam),
    type: "text",
});
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.localModel.batchStartNo);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "1",
    type: "number",
});
(__VLS_ctx.localModel.batchSize);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "1",
    type: "number",
});
(__VLS_ctx.localModel.maxBatchCount);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "1",
    type: "number",
});
(__VLS_ctx.localModel.connectTimeout);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "1",
    type: "number",
});
(__VLS_ctx.localModel.readTimeout);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemBooleanSwitch, ]} */ ;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
    modelValue: (__VLS_ctx.localModel.enabled),
    activeValue: (true),
    inactiveValue: (false),
    activeLabel: "启用",
    'aria-label': "启用状态",
    inactiveLabel: "停用",
}));
const __VLS_30 = __VLS_29({
    modelValue: (__VLS_ctx.localModel.enabled),
    activeValue: (true),
    inactiveValue: (false),
    activeLabel: "启用",
    'aria-label': "启用状态",
    inactiveLabel: "停用",
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "dialog-field dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.localModel.remark),
    rows: "3",
});
// @ts-ignore
[localModel,];
if (__VLS_ctx.formError) {
    // @ts-ignore
    [formError,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-dialog-error" },
    });
    (__VLS_ctx.formError);
    // @ts-ignore
    [formError,];
}
{
    const { footer: __VLS_33 } = __VLS_2.slots;
    const [{ close, submit }] = __VLS_getSlotParameters(__VLS_33);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_35 = __VLS_34({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_37;
    let __VLS_38;
    const __VLS_39 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_40 } = __VLS_36.slots;
    var __VLS_36;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_42 = __VLS_41({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    let __VLS_44;
    let __VLS_45;
    const __VLS_46 = ({ click: {} },
        { onClick: (submit) });
    const { default: __VLS_47 } = __VLS_43.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
    var __VLS_43;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['integration-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
