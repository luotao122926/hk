/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {nextTick, useTemplateRef} from 'vue';

const expression = defineModel({required: true});
const __VLS_props = defineProps();
const emit = defineEmits();
const editorRef = useTemplateRef('editor');
const functions = [
    {label: 'round', value: 'round(, 2)'},
    {label: 'min', value: 'min(, )'},
    {label: 'max', value: 'max(, )'},
    {label: 'abs', value: 'abs()'}
];

async function insertText(text) {
    const editor = editorRef.value;
    const start = editor?.selectionStart ?? expression.value.length;
    const end = editor?.selectionEnd ?? expression.value.length;
    expression.value = `${expression.value.slice(0, start)}${text}${expression.value.slice(end)}`;
    await nextTick();
    editorRef.value?.focus();
    editorRef.value?.setSelectionRange(start + text.length, start + text.length);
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
/** @type {__VLS_StyleScopedClasses['rule-expression__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__validate']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__tokens']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__tokens']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "rule-expression"},
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{class: "rule-expression__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h3, __VLS_elements.h3)({});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{
        onClick: (...[$event]) => {
            __VLS_ctx.emit('validate');
            // @ts-ignore
            [emit,];
        }
    },
    disabled: (__VLS_ctx.validating),
    ...{class: "rule-expression__validate"},
    type: "button",
});
// @ts-ignore
[validating,];
(__VLS_ctx.validating ? '校验中...' : '校验公式');
// @ts-ignore
[validating,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "rule-expression__tokens"},
});
for (const [variable] of __VLS_getVForSourceType((__VLS_ctx.variables))) {
    // @ts-ignore
    [variables,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.insertText(variable);
                // @ts-ignore
                [insertText,];
            }
        },
        key: (variable),
        title: (`插入变量 ${variable}`),
        type: "button",
    });
    (variable);
}
for (const [item] of __VLS_getVForSourceType((__VLS_ctx.functions))) {
    // @ts-ignore
    [functions,];
    __VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
        ...{
            onClick: (...[$event]) => {
                __VLS_ctx.insertText(item.value);
                // @ts-ignore
                [insertText,];
            }
        },
        key: (item.label),
        title: (`插入函数 ${item.label}`),
        ...{class: "is-function"},
        type: "button",
    });
    (item.label);
}
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    ref: "editor",
    value: (__VLS_ctx.expression),
    placeholder: "quantity * unitPrice",
    rows: "4",
});
/** @type {typeof __VLS_ctx.editor} */
;
// @ts-ignore
[expression, editor,];
if (__VLS_ctx.validationMessage) {
    // @ts-ignore
    [validationMessage,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "rule-expression__success"},
    });
    (__VLS_ctx.validationMessage);
    // @ts-ignore
    [validationMessage,];
}
/** @type {__VLS_StyleScopedClasses['rule-expression']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__header']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__validate']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__tokens']} */
;
/** @type {__VLS_StyleScopedClasses['is-function']} */
;
/** @type {__VLS_StyleScopedClasses['rule-expression__success']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
