/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataType} from '@hk/core';
import SystemDatePicker from './SystemDatePicker.vue';
import SystemSelectField from './SystemSelectField.vue';

const definitions = defineModel({required: true});
const typeOptions = [
    {value: DataType.NUMBER, label: '数字'},
    {value: DataType.STRING, label: '字符串'},
    {value: DataType.BOOLEAN, label: '布尔值'},
    {value: DataType.DATE, label: '日期'},
    {value: DataType.DATETIME, label: '日期时间'}
];

function addDefinition() {
    definitions.value = [
        ...definitions.value,
        {inputName: '', inputLabel: '', inputType: DataType.NUMBER, decimalScale: 2, required: true, defaultValue: null}
    ];
}

function removeDefinition(index) {
    definitions.value = definitions.value.filter((_, currentIndex) => currentIndex !== index);
}

function updateDefinition(index, patch) {
    definitions.value = definitions.value.map((definition, currentIndex) => currentIndex === index ? {...definition, ...patch} : definition);
}

function updateType(index, value) {
    const inputType = String(value || DataType.STRING);
    updateDefinition(index, {
        inputType,
        decimalScale: inputType === DataType.NUMBER ? 2 : null,
        defaultValue: null
    });
}

function updateDecimalScale(index, value) {
    updateDefinition(index, {decimalScale: value === '' ? null : Number(value)});
}

function updateDefaultValue(index, value) {
    updateDefinition(index, {defaultValue: value === '' ? null : value});
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_modelEmit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['rule-section__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "rule-section"},
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{class: "rule-section__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{onClick: (__VLS_ctx.addDefinition)},
    ...{class: "rule-inline-btn"},
    type: "button",
});
// @ts-ignore
[addDefinition,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "rule-input-table-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "rule-input-table"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [definition, index] of __VLS_getVForSourceType((__VLS_ctx.definitions))) {
    // @ts-ignore
    [definitions,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (index),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onInput: (...[$event]) => {
                __VLS_ctx.updateDefinition(index, {inputName: $event.target.value});
                // @ts-ignore
                [updateDefinition,];
            }
        },
        value: (definition.inputName),
        maxlength: "100",
        placeholder: "quantity",
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onInput: (...[$event]) => {
                __VLS_ctx.updateDefinition(index, {inputLabel: $event.target.value});
                // @ts-ignore
                [updateDefinition,];
            }
        },
        value: (definition.inputLabel),
        maxlength: "100",
        placeholder: "数量",
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{'onChange': {}},
        clearable: (false),
        modelValue: (definition.inputType),
        options: (__VLS_ctx.typeOptions),
    }));
    const __VLS_1 = __VLS_0({
        ...{'onChange': {}},
        clearable: (false),
        modelValue: (definition.inputType),
        options: (__VLS_ctx.typeOptions),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({change: {}},
        {
            onChange: (...[$event]) => {
                __VLS_ctx.updateType(index, $event);
                // @ts-ignore
                [typeOptions, updateType,];
            }
        });
    var __VLS_2;
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    if (definition.inputType === __VLS_ctx.DataType.NUMBER) {
        // @ts-ignore
        [DataType,];
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!(definition.inputType === __VLS_ctx.DataType.NUMBER))
                        return;
                    __VLS_ctx.updateDecimalScale(index, $event.target.value);
                    // @ts-ignore
                    [updateDecimalScale,];
                }
            },
            value: (definition.decimalScale ?? 2),
            max: "10",
            min: "0",
            placeholder: "0-10",
            step: "1",
            type: "number",
        });
    } else {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "rule-input-not-applicable"},
        });
    }
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "rule-checkbox"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                __VLS_ctx.updateDefinition(index, {required: $event.target.checked});
                // @ts-ignore
                [updateDefinition,];
            }
        },
        checked: (definition.required),
        type: "checkbox",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (definition.required ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    if (definition.inputType === __VLS_ctx.DataType.BOOLEAN) {
        // @ts-ignore
        [DataType,];
        /** @type {[typeof SystemSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_7 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{'onChange': {}},
            modelValue: definition.defaultValue,
            options: ([{value: '', label: '无'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]),
        }));
        const __VLS_8 = __VLS_7({
            ...{'onChange': {}},
            modelValue: definition.defaultValue,
            options: ([{value: '', label: '无'}, {value: 'true', label: '是'}, {value: 'false', label: '否'}]),
        }, ...__VLS_functionalComponentArgsRest(__VLS_7));
        let __VLS_10;
        let __VLS_11;
        const __VLS_12 = ({change: {}},
            {
                onChange: (...[$event]) => {
                    if (!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    __VLS_ctx.updateDefaultValue(index, $event);
                    // @ts-ignore
                    [updateDefaultValue,];
                }
            });
        var __VLS_9;
    } else if (definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME) {
        // @ts-ignore
        [DataType, DataType,];
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_14 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onChange': {}},
            modelValue: definition.defaultValue,
            type: (definition.inputType === __VLS_ctx.DataType.DATETIME ? 'datetime-local' : 'date'),
        }));
        const __VLS_15 = __VLS_14({
            ...{'onChange': {}},
            modelValue: definition.defaultValue,
            type: (definition.inputType === __VLS_ctx.DataType.DATETIME ? 'datetime-local' : 'date'),
        }, ...__VLS_functionalComponentArgsRest(__VLS_14));
        let __VLS_17;
        let __VLS_18;
        const __VLS_19 = ({change: {}},
            {
                onChange: (...[$event]) => {
                    if (!!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    if (!(definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME))
                        return;
                    __VLS_ctx.updateDefaultValue(index, $event);
                    // @ts-ignore
                    [DataType, updateDefaultValue,];
                }
            });
        var __VLS_16;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    if (!!(definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME))
                        return;
                    __VLS_ctx.updateDefaultValue(index, $event.target.value);
                    // @ts-ignore
                    [updateDefaultValue,];
                }
            },
            type: (definition.inputType === __VLS_ctx.DataType.NUMBER ? 'number' : 'text'),
            value: (definition.defaultValue ?? ''),
            placeholder: "可选",
        });
        // @ts-ignore
        [DataType,];
    }
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.removeDefinition(index);
                // @ts-ignore
                [removeDefinition,];
            }
        },
        ...{class: "rule-delete-btn"},
        title: "删除参数",
        type: "button",
    });
}
if (__VLS_ctx.definitions.length === 0) {
    // @ts-ignore
    [definitions,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "rule-input-empty"},
    });
}
/** @type {__VLS_StyleScopedClasses['rule-section']} */
;
/** @type {__VLS_StyleScopedClasses['rule-section__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-inline-btn']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-table']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-not-applicable']} */
;
/** @type {__VLS_StyleScopedClasses['rule-checkbox']} */
;
/** @type {__VLS_StyleScopedClasses['rule-delete-btn']} */
;
/** @type {__VLS_StyleScopedClasses['rule-input-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
