/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataType} from '@hk/core';
import {SystemButton} from '@hk/ui';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue';

const props = defineProps();
const emit = defineEmits();

function update(key, value) {
    emit('update:modelValue', {...props.modelValue, [key]: value});
}

function object(key) {
    const value = props.modelValue[key];
    return value && typeof value === 'object' && !Array.isArray(value) ? value : {};
}

function rows(key) {
    return Array.isArray(props.modelValue[key]) ? props.modelValue[key] : [];
}

function updateRow(key, index, row) {
    update(key, rows(key).map((item, i) => i === index ? row : item));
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dialog-grid"},
});
for (const [field] of __VLS_getVForSourceType((__VLS_ctx.fields))) {
    // @ts-ignore
    [fields,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        key: (field.key),
        ...{class: "system-dialog-field"},
        ...{class: ({'workflow-data-input__wide': ['OBJECT', 'DATASET'].includes(field.dataType)})},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (field.label);
    if (field.required) {
        __VLS_asFunctionalElement(__VLS_elements.b, __VLS_elements.b)({});
    }
    if (field.dataType === 'OBJECT') {
        const __VLS_0 = {}.WorkflowDataInput;
        /** @type {[typeof __VLS_components.WorkflowDataInput, ]} */
        ;
        // @ts-ignore
        WorkflowDataInput;
        // @ts-ignore
        const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
            ...{'onUpdate:modelValue': {}},
            fields: (field.children),
            modelValue: (__VLS_ctx.object(field.key)),
            disabled: (__VLS_ctx.disabled),
        }));
        const __VLS_2 = __VLS_1({
            ...{'onUpdate:modelValue': {}},
            fields: (field.children),
            modelValue: (__VLS_ctx.object(field.key)),
            disabled: (__VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_1));
        let __VLS_4;
        let __VLS_5;
        const __VLS_6 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!(field.dataType === 'OBJECT'))
                        return;
                    __VLS_ctx.update(field.key, $event);
                    // @ts-ignore
                    [object, disabled, update,];
                }
            });
        var __VLS_3;
    } else if (field.dataType === 'DATASET') {
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-data-input__rows"},
        });
        for (const [row, index] of __VLS_getVForSourceType((__VLS_ctx.rows(field.key)))) {
            // @ts-ignore
            [rows,];
            __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
                key: (index),
                ...{class: "workflow-data-input__row"},
            });
            const __VLS_8 = {}.WorkflowDataInput;
            /** @type {[typeof __VLS_components.WorkflowDataInput, ]} */
            ;
            // @ts-ignore
            WorkflowDataInput;
            // @ts-ignore
            const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
                ...{'onUpdate:modelValue': {}},
                fields: (field.children),
                modelValue: (row),
                disabled: (__VLS_ctx.disabled),
            }));
            const __VLS_10 = __VLS_9({
                ...{'onUpdate:modelValue': {}},
                fields: (field.children),
                modelValue: (row),
                disabled: (__VLS_ctx.disabled),
            }, ...__VLS_functionalComponentArgsRest(__VLS_9));
            let __VLS_12;
            let __VLS_13;
            const __VLS_14 = ({'update:modelValue': {}},
                {
                    'onUpdate:modelValue': (...[$event]) => {
                        if (!!(field.dataType === 'OBJECT'))
                            return;
                        if (!(field.dataType === 'DATASET'))
                            return;
                        __VLS_ctx.updateRow(field.key, index, $event);
                        // @ts-ignore
                        [disabled, updateRow,];
                    }
                });
            var __VLS_11;
            const __VLS_16 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
            ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_17 = __VLS_asFunctionalComponent(__VLS_16, new __VLS_16({
                ...{'onClick': {}},
                dataButtonAccessIgnore: "true",
                variant: "danger",
                disabled: (__VLS_ctx.disabled),
            }));
            const __VLS_18 = __VLS_17({
                ...{'onClick': {}},
                dataButtonAccessIgnore: "true",
                variant: "danger",
                disabled: (__VLS_ctx.disabled),
            }, ...__VLS_functionalComponentArgsRest(__VLS_17));
            let __VLS_20;
            let __VLS_21;
            const __VLS_22 = ({click: {}},
                {
                    onClick: (...[$event]) => {
                        if (!!(field.dataType === 'OBJECT'))
                            return;
                        if (!(field.dataType === 'DATASET'))
                            return;
                        __VLS_ctx.update(field.key, __VLS_ctx.rows(field.key).filter((_, i) => i !== index));
                        // @ts-ignore
                        [disabled, update, rows,];
                    }
                });
            const {default: __VLS_23} = __VLS_19.slots;
            var __VLS_19;
        }
        const __VLS_24 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
        ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_25 = __VLS_asFunctionalComponent(__VLS_24, new __VLS_24({
            ...{'onClick': {}},
            dataButtonAccessIgnore: "true",
            variant: "secondary",
            disabled: (__VLS_ctx.disabled),
        }));
        const __VLS_26 = __VLS_25({
            ...{'onClick': {}},
            dataButtonAccessIgnore: "true",
            variant: "secondary",
            disabled: (__VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_25));
        let __VLS_28;
        let __VLS_29;
        const __VLS_30 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!!(field.dataType === 'OBJECT'))
                        return;
                    if (!(field.dataType === 'DATASET'))
                        return;
                    __VLS_ctx.update(field.key, [...__VLS_ctx.rows(field.key), {}]);
                    // @ts-ignore
                    [disabled, update, rows,];
                }
            });
        const {default: __VLS_31} = __VLS_27.slots;
        var __VLS_27;
    } else if (field.options.length) {
        /** @type {[typeof SystemSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_32 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{'onUpdate:modelValue': {}},
            modelValue: __VLS_ctx.modelValue[field.key],
            options: (field.options),
            multiple: (field.multiple),
            disabled: (__VLS_ctx.disabled),
        }));
        const __VLS_33 = __VLS_32({
            ...{'onUpdate:modelValue': {}},
            modelValue: __VLS_ctx.modelValue[field.key],
            options: (field.options),
            multiple: (field.multiple),
            disabled: (__VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_32));
        let __VLS_35;
        let __VLS_36;
        const __VLS_37 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === 'OBJECT'))
                        return;
                    if (!!(field.dataType === 'DATASET'))
                        return;
                    if (!(field.options.length))
                        return;
                    __VLS_ctx.update(field.key, $event);
                    // @ts-ignore
                    [disabled, update, modelValue,];
                }
            });
        var __VLS_34;
    } else if (new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(field.dataType)) {
        // @ts-ignore
        [DataType, DataType,];
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_39 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.modelValue[field.key] ?? '')),
            type: (field.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
            disabled: (__VLS_ctx.disabled),
        }));
        const __VLS_40 = __VLS_39({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.modelValue[field.key] ?? '')),
            type: (field.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
            disabled: (__VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_39));
        let __VLS_42;
        let __VLS_43;
        const __VLS_44 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === 'OBJECT'))
                        return;
                    if (!!(field.dataType === 'DATASET'))
                        return;
                    if (!!(field.options.length))
                        return;
                    if (!(new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(field.dataType)))
                        return;
                    __VLS_ctx.update(field.key, $event || null);
                    // @ts-ignore
                    [disabled, update, modelValue, DataType,];
                }
            });
        var __VLS_41;
    } else if (field.dataType === __VLS_ctx.DataType.BOOLEAN) {
        // @ts-ignore
        [DataType,];
        /** @type {[typeof SystemSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_46 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.modelValue[field.key] == null ? null : String(__VLS_ctx.modelValue[field.key])),
            options: ([{value: 'true', label: '是'}, {value: 'false', label: '否'}]),
            disabled: (__VLS_ctx.disabled),
        }));
        const __VLS_47 = __VLS_46({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.modelValue[field.key] == null ? null : String(__VLS_ctx.modelValue[field.key])),
            options: ([{value: 'true', label: '是'}, {value: 'false', label: '否'}]),
            disabled: (__VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_46));
        let __VLS_49;
        let __VLS_50;
        const __VLS_51 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === 'OBJECT'))
                        return;
                    if (!!(field.dataType === 'DATASET'))
                        return;
                    if (!!(field.options.length))
                        return;
                    if (!!(new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(field.dataType)))
                        return;
                    if (!(field.dataType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    __VLS_ctx.update(field.key, $event == null ? null : $event === 'true');
                    // @ts-ignore
                    [disabled, update, modelValue, modelValue,];
                }
            });
        var __VLS_48;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!!(field.dataType === 'OBJECT'))
                        return;
                    if (!!(field.dataType === 'DATASET'))
                        return;
                    if (!!(field.options.length))
                        return;
                    if (!!(new Set([__VLS_ctx.DataType.DATE, __VLS_ctx.DataType.DATETIME]).has(field.dataType)))
                        return;
                    if (!!(field.dataType === __VLS_ctx.DataType.BOOLEAN))
                        return;
                    __VLS_ctx.update(field.key, $event.target.value === '' ? null : field.dataType === __VLS_ctx.DataType.NUMBER ? Number($event.target.value) : $event.target.value);
                    // @ts-ignore
                    [update, DataType,];
                }
            },
            value: (__VLS_ctx.modelValue[field.key] ?? ''),
            type: (field.dataType === __VLS_ctx.DataType.NUMBER ? 'number' : 'text'),
            ...{class: "workflow-input"},
            disabled: (__VLS_ctx.disabled),
        });
        // @ts-ignore
        [disabled, modelValue, DataType,];
    }
}
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-data-input__wide']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-data-input__rows']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-data-input__row']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
