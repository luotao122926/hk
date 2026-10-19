/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataType} from '@hk/core';
import {reactive, watch} from 'vue';
import SystemDatePicker from './SystemDatePicker.vue';
import SystemBooleanSwitch from './SystemBooleanSwitch.vue';

const props = defineProps();
const emit = defineEmits();
const input = reactive({});
watch(() => props.definitions, (definitions) => {
    const names = new Set(definitions.map((definition) => definition.inputName));
    Object.keys(input).forEach((name) => {
        if (!names.has(name)) {
            delete input[name];
        }
    });
    definitions.forEach((definition) => {
        if (!(definition.inputName in input)) {
            input[definition.inputName] = definition.defaultValue ?? '';
        }
    });
}, {immediate: true, deep: true});

function updateInput(name, value) {
    input[name] = value;
}

function displayResult(value) {
    if (value === null || value === undefined) {
        return 'null';
    }
    return typeof value === 'object' ? JSON.stringify(value, null, 2) : String(value);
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
/** @type {__VLS_StyleScopedClasses['rule-test__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__inputs']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__inputs']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__result']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__result']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__inputs']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "rule-test"},
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{class: "rule-test__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{
        onClick: (...[$event]) => {
            __VLS_ctx.emit('test', {...__VLS_ctx.input});
            // @ts-ignore
            [emit, input,];
        }
    },
    disabled: (__VLS_ctx.loading),
    type: "button",
});
// @ts-ignore
[loading,];
(__VLS_ctx.loading ? '计算中...' : '执行测试');
// @ts-ignore
[loading,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "rule-test__inputs"},
});
for (const [definition] of __VLS_getVForSourceType((__VLS_ctx.definitions))) {
    // @ts-ignore
    [definitions,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        key: (definition.inputName),
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (definition.inputLabel || definition.inputName);
    if (definition.inputType === __VLS_ctx.DataType.BOOLEAN) {
        // @ts-ignore
        [DataType,];
        /** @type {[typeof SystemBooleanSwitch, ]} */
        ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemBooleanSwitch, new SystemBooleanSwitch({
            ...{'onChange': {}},
            activeValue: (true),
            'aria-label': (definition.inputLabel || definition.inputName),
            inactiveValue: (false),
            modelValue: __VLS_ctx.input[definition.inputName],
        }));
        const __VLS_1 = __VLS_0({
            ...{'onChange': {}},
            activeValue: (true),
            'aria-label': (definition.inputLabel || definition.inputName),
            inactiveValue: (false),
            modelValue: __VLS_ctx.input[definition.inputName],
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        let __VLS_3;
        let __VLS_4;
        const __VLS_5 = ({change: {}},
            {
                onChange: (...[$event]) => {
                    if (!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    __VLS_ctx.updateInput(definition.inputName, $event);
                    // @ts-ignore
                    [input, updateInput,];
                }
            });
        var __VLS_2;
    } else if (definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME) {
        // @ts-ignore
        [DataType, DataType,];
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_7 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onChange': {}},
            modelValue: __VLS_ctx.input[definition.inputName],
            type: (definition.inputType === __VLS_ctx.DataType.DATETIME ? 'datetime-local' : 'date'),
        }));
        const __VLS_8 = __VLS_7({
            ...{'onChange': {}},
            modelValue: __VLS_ctx.input[definition.inputName],
            type: (definition.inputType === __VLS_ctx.DataType.DATETIME ? 'datetime-local' : 'date'),
        }, ...__VLS_functionalComponentArgsRest(__VLS_7));
        let __VLS_10;
        let __VLS_11;
        const __VLS_12 = ({change: {}},
            {
                onChange: (...[$event]) => {
                    if (!!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    if (!(definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME))
                        return;
                    __VLS_ctx.updateInput(definition.inputName, $event);
                    // @ts-ignore
                    [input, DataType, updateInput,];
                }
            });
        var __VLS_9;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!!(definition.inputType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    if (!!(definition.inputType === __VLS_ctx.DataType.DATE || definition.inputType === __VLS_ctx.DataType.DATETIME))
                        return;
                    __VLS_ctx.updateInput(definition.inputName, $event.target.value);
                    // @ts-ignore
                    [updateInput,];
                }
            },
            type: (definition.inputType === __VLS_ctx.DataType.NUMBER ? 'number' : 'text'),
            value: __VLS_ctx.input[definition.inputName],
        });
        // @ts-ignore
        [input, DataType,];
    }
}
if (__VLS_ctx.errorMessage) {
    // @ts-ignore
    [errorMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "rule-test__error"},
    });
    (__VLS_ctx.errorMessage);
    // @ts-ignore
    [errorMessage,];
}
if (__VLS_ctx.result) {
    // @ts-ignore
    [result,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "rule-test__result"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
    (__VLS_ctx.displayResult(__VLS_ctx.result.result));
    // @ts-ignore
    [result, displayResult,];
    __VLS_asFunctionalElement(__VLS_elements.small, __VLS_elements.small)({});
    (__VLS_ctx.result.elapsedMillis);
    // @ts-ignore
    [result,];
}
/** @type {__VLS_StyleScopedClasses['rule-test']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__inputs']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__error']} */
;
/** @type {__VLS_StyleScopedClasses['rule-test__result']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
