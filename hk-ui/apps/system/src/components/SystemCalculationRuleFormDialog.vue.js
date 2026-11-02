import {DataType} from '@hk/core';
import {computed, reactive, watch} from 'vue';
import CalculationRuleExpressionEditor from './CalculationRuleExpressionEditor.vue';
import CalculationRuleInputTable from './CalculationRuleInputTable.vue';
import CalculationRuleTestPanel from './CalculationRuleTestPanel.vue';
import SystemDialog from './SystemDialog.vue';
import SystemSelectField from './SystemSelectField.vue';

const props = defineProps();
const emit = defineEmits();
const localModel = reactive({
    ruleCode: '',
    ruleName: '',
    expression: '',
    inputDefinitions: [],
    resultType: DataType.NUMBER,
    decimalScale: 2,
    status: '0',
    remark: ''
});
const definitions = reactive({value: []});
const variableNames = computed(() => definitions.value.map((definition) => definition.inputName).filter(Boolean));
watch(() => props.modelValue, (value) => {
    Object.assign(localModel, {
        ruleId: undefined,
        ruleCode: '',
        ruleName: '',
        expression: '',
        inputDefinitions: [],
        resultType: DataType.NUMBER,
        decimalScale: 2,
        status: '0',
        remark: '',
        ...value
    });
    localModel.decimalScale = localModel.resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null;
    definitions.value = value.inputDefinitions?.map((definition) => ({...definition})) ?? [];
}, {immediate: true, deep: true});
watch(() => definitions.value, (value) => {
    localModel.inputDefinitions = value.map((definition) => ({...definition}));
}, {deep: true});
watch(() => localModel.resultType, (resultType) => {
    localModel.decimalScale = resultType === DataType.NUMBER ? (localModel.decimalScale ?? 2) : null;
});

function payload() {
    return {...localModel, inputDefinitions: definitions.value.map((definition) => ({...definition}))};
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
/** @type {__VLS_StyleScopedClasses['rule-section']} */
;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "计算规则",
    width: "min(1080px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "计算规则",
    width: "min(1080px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        }
    });
const __VLS_6 = ({submit: {}},
    {
        onSubmit: (...[$event]) => {
            __VLS_ctx.emit('submit', __VLS_ctx.payload());
            // @ts-ignore
            [emit, payload,];
        }
    });
var __VLS_7 = {};
const {default: __VLS_8} = __VLS_2.slots;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "calculation-rule-dialog__body"},
});
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "system-dialog-error"},
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "rule-section"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-grid"},
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{class: "system-input"},
    maxlength: "100",
    placeholder: "ORDER_AMOUNT",
});
(__VLS_ctx.localModel.ruleCode);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    ...{class: "system-input"},
    maxlength: "100",
    placeholder: "订单金额计算",
});
(__VLS_ctx.localModel.ruleName);
// @ts-ignore
[localModel,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.resultType),
    clearable: (false),
    options: ([{value: __VLS_ctx.DataType.NUMBER, label: '数字'}, {
        value: __VLS_ctx.DataType.STRING,
        label: '字符串'
    }, {value: __VLS_ctx.DataType.BOOLEAN, label: '布尔值'}]),
}));
const __VLS_10 = __VLS_9({
    modelValue: (__VLS_ctx.localModel.resultType),
    clearable: (false),
    options: ([{value: __VLS_ctx.DataType.NUMBER, label: '数字'}, {
        value: __VLS_ctx.DataType.STRING,
        label: '字符串'
    }, {value: __VLS_ctx.DataType.BOOLEAN, label: '布尔值'}]),
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
// @ts-ignore
[localModel, DataType, DataType, DataType,];
if (__VLS_ctx.localModel.resultType === __VLS_ctx.DataType.NUMBER) {
    // @ts-ignore
    [localModel, DataType,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "system-dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{class: "system-input"},
        max: "10",
        min: "0",
        placeholder: "请输入0到10之间的整数",
        step: "1",
        type: "number",
    });
    (__VLS_ctx.localModel.decimalScale);
    // @ts-ignore
    [localModel,];
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_13 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.localModel.status),
    clearable: (false),
    options: ([{value: '0', label: '启用'}, {value: '1', label: '停用'}]),
}));
const __VLS_14 = __VLS_13({
    modelValue: (__VLS_ctx.localModel.status),
    clearable: (false),
    options: ([{value: '0', label: '启用'}, {value: '1', label: '停用'}]),
}, ...__VLS_functionalComponentArgsRest(__VLS_13));
// @ts-ignore
[localModel,];
/** @type {[typeof CalculationRuleInputTable, ]} */
;
// @ts-ignore
const __VLS_17 = __VLS_asFunctionalComponent(CalculationRuleInputTable, new CalculationRuleInputTable({
    modelValue: (__VLS_ctx.definitions.value),
}));
const __VLS_18 = __VLS_17({
    modelValue: (__VLS_ctx.definitions.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_17));
// @ts-ignore
[definitions,];
/** @type {[typeof CalculationRuleExpressionEditor, ]} */
;
// @ts-ignore
const __VLS_21 = __VLS_asFunctionalComponent(CalculationRuleExpressionEditor, new CalculationRuleExpressionEditor({
    ...{'onValidate': {}},
    modelValue: (__VLS_ctx.localModel.expression),
    validating: (__VLS_ctx.validating),
    validationMessage: (__VLS_ctx.validationMessage),
    variables: (__VLS_ctx.variableNames),
}));
const __VLS_22 = __VLS_21({
    ...{'onValidate': {}},
    modelValue: (__VLS_ctx.localModel.expression),
    validating: (__VLS_ctx.validating),
    validationMessage: (__VLS_ctx.validationMessage),
    variables: (__VLS_ctx.variableNames),
}, ...__VLS_functionalComponentArgsRest(__VLS_21));
let __VLS_24;
let __VLS_25;
const __VLS_26 = ({validate: {}},
    {
        onValidate: (...[$event]) => {
            __VLS_ctx.emit('validate', __VLS_ctx.payload());
            // @ts-ignore
            [emit, payload, localModel, validating, validationMessage, variableNames,];
        }
    });
var __VLS_23;
/** @type {[typeof CalculationRuleTestPanel, ]} */
;
// @ts-ignore
const __VLS_28 = __VLS_asFunctionalComponent(CalculationRuleTestPanel, new CalculationRuleTestPanel({
    ...{'onTest': {}},
    definitions: (__VLS_ctx.definitions.value),
    errorMessage: (__VLS_ctx.testError),
    loading: (__VLS_ctx.testing),
    result: (__VLS_ctx.testResult),
}));
const __VLS_29 = __VLS_28({
    ...{'onTest': {}},
    definitions: (__VLS_ctx.definitions.value),
    errorMessage: (__VLS_ctx.testError),
    loading: (__VLS_ctx.testing),
    result: (__VLS_ctx.testResult),
}, ...__VLS_functionalComponentArgsRest(__VLS_28));
let __VLS_31;
let __VLS_32;
const __VLS_33 = ({test: {}},
    {
        onTest: (...[$event]) => {
            __VLS_ctx.emit('test', {rule: __VLS_ctx.payload(), input: $event});
            // @ts-ignore
            [emit, payload, definitions, testError, testing, testResult,];
        }
    });
var __VLS_30;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.localModel.remark),
    ...{class: "system-textarea"},
    maxlength: "500",
    placeholder: "请输入备注",
    rows: "3",
});
// @ts-ignore
[localModel,];
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['calculation-rule-dialog__body']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */
;
/** @type {__VLS_StyleScopedClasses['rule-section']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-input']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-input']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-input']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-textarea']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
