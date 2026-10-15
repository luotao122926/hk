/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import WorkflowDefinitionIcon from './WorkflowDefinitionIcon.vue';
import { workflowIconOptions } from '../utils/workflow-start-catalog';
const model = defineModel();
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
/** @type {__VLS_StyleScopedClasses['workflow-icon-field__choice']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-icon-field" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-icon-field__choice" },
});
/** @type {[typeof WorkflowDefinitionIcon, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(WorkflowDefinitionIcon, new WorkflowDefinitionIcon({
    value: (__VLS_ctx.model),
}));
const __VLS_1 = __VLS_0({
    value: (__VLS_ctx.model),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
// @ts-ignore
[model,];
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_4 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.workflowIconOptions.some(option => option.value === __VLS_ctx.model) ? __VLS_ctx.model : null),
    options: (__VLS_ctx.workflowIconOptions),
    placeholder: "选择内置图标",
}));
const __VLS_5 = __VLS_4({
    ...{ 'onUpdate:modelValue': {} },
    modelValue: (__VLS_ctx.workflowIconOptions.some(option => option.value === __VLS_ctx.model) ? __VLS_ctx.model : null),
    options: (__VLS_ctx.workflowIconOptions),
    placeholder: "选择内置图标",
}, ...__VLS_functionalComponentArgsRest(__VLS_4));
let __VLS_7;
let __VLS_8;
const __VLS_9 = ({ 'update:modelValue': {} },
    { 'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.model = String($event || '');
            // @ts-ignore
            [model, model, model, workflowIconOptions, workflowIconOptions,];
        } });
var __VLS_6;
__VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
    ...{ class: "workflow-input" },
    maxlength: "512",
    'aria-label': "自定义流程图标",
    placeholder: "也可填写 emoji 或图片地址",
});
(__VLS_ctx.model);
// @ts-ignore
[model,];
/** @type {__VLS_StyleScopedClasses['workflow-icon-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-icon-field__choice']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
