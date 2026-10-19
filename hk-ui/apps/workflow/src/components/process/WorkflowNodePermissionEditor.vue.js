/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';

const props = defineProps();
const permissions = [
    {value: 'VISIBLE', label: '只读'},
    {value: 'HIDDEN', label: '隐藏'}
];

function update(key, value) {
    props.node.fieldPermissions = {...props.node.fieldPermissions, [key]: value};
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['workflow-permission-editor__row']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-permission-editor"},
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
for (const [field] of __VLS_getVForSourceType((__VLS_ctx.fields))) {
    // @ts-ignore
    [fields,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        key: (field.key),
        ...{class: "workflow-permission-editor__row"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (field.label);
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{'onChange': {}},
        modelValue: (__VLS_ctx.node.fieldPermissions?.[field.key] || 'VISIBLE'),
        options: (__VLS_ctx.permissions),
        optionValue: "value",
        optionLabel: "label",
    }));
    const __VLS_1 = __VLS_0({
        ...{'onChange': {}},
        modelValue: (__VLS_ctx.node.fieldPermissions?.[field.key] || 'VISIBLE'),
        options: (__VLS_ctx.permissions),
        optionValue: "value",
        optionLabel: "label",
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({change: {}},
        {
            onChange: (...[$event]) => {
                __VLS_ctx.update(field.key, String($event));
                // @ts-ignore
                [node, permissions, update,];
            }
        });
    var __VLS_2;
}
/** @type {__VLS_StyleScopedClasses['workflow-permission-editor']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-permission-editor__row']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};
