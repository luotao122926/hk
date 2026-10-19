import {DataType, parseArrayOptions} from '@hk/core';
import {computed} from 'vue';
import SystemSelectField from '../../../../system/src/components/SystemSelectField.vue';
import SystemDatePicker from '../../../../system/src/components/SystemDatePicker.vue';

const props = withDefaults(defineProps(), {modelValue: undefined, disabled: false, options: () => []});
const emit = defineEmits();
const fieldOptions = computed(() => props.field.dataType === DataType.ARRAY
    ? parseArrayOptions(props.field.dataSource)
    : props.options);
const inputType = computed(() => {
    if (props.field.component === 'date') {
        return 'date';
    }
    if (props.field.component === 'datetime') {
        return 'datetime-local';
    }
    if (props.field.dataType === DataType.NUMBER) {
        return 'number';
    }
    return 'text';
});

function update(event) {
    const target = event.target;
    if (target instanceof HTMLSelectElement && target.multiple) {
        emit('update:modelValue', Array.from(target.selectedOptions).map(option => option.value));
        return;
    }
    if (props.field.dataType === DataType.NUMBER) {
        emit('update:modelValue', target.value === '' ? undefined : Number(target.value));
    } else {
        emit('update:modelValue', target.value);
    }
}

function updateCheckbox(optionValue, checked) {
    const current = Array.isArray(props.modelValue) ? [...props.modelValue] : [];
    const next = checked
        ? [...current.filter(item => String(item) !== String(optionValue)), optionValue]
        : current.filter(item => String(item) !== String(optionValue));
    emit('update:modelValue', next);
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {modelValue: undefined, disabled: false, options: () => []};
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
/** @type {__VLS_StyleScopedClasses['workflow-option-list']} */
;
if (__VLS_ctx.field.component === 'description') {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "workflow-field-description"},
    });
    (__VLS_ctx.field.placeholder || __VLS_ctx.field.label);
    // @ts-ignore
    [field, field,];
} else if (__VLS_ctx.field.component === 'textarea') {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.textarea)({
        ...{onInput: (__VLS_ctx.update)},
        ...{class: "workflow-textarea"},
        disabled: (__VLS_ctx.disabled),
        maxlength: (__VLS_ctx.field.props?.maxLength),
        placeholder: (__VLS_ctx.field.placeholder),
        value: (String(__VLS_ctx.modelValue ?? '')),
    });
    // @ts-ignore
    [field, field, update, disabled, modelValue,];
} else if (__VLS_ctx.field.component === 'switch') {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "workflow-switch"},
    });
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{
            onChange: (...[$event]) => {
                if (!!(__VLS_ctx.field.component === 'description'))
                    return;
                if (!!(__VLS_ctx.field.component === 'textarea'))
                    return;
                if (!(__VLS_ctx.field.component === 'switch'))
                    return;
                __VLS_ctx.$emit('update:modelValue', $event.target.checked);
                // @ts-ignore
                [$emit,];
            }
        },
        type: "checkbox",
        checked: (Boolean(__VLS_ctx.modelValue)),
        disabled: (__VLS_ctx.disabled),
    });
    // @ts-ignore
    [disabled, modelValue,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.modelValue ? '是' : '否');
    // @ts-ignore
    [modelValue,];
} else if (__VLS_ctx.field.component === 'radio') {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-option-list"},
    });
    for (const [option] of __VLS_getVForSourceType((__VLS_ctx.fieldOptions))) {
        // @ts-ignore
        [fieldOptions,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            key: (String(option.value)),
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onChange: (...[$event]) => {
                    if (!!(__VLS_ctx.field.component === 'description'))
                        return;
                    if (!!(__VLS_ctx.field.component === 'textarea'))
                        return;
                    if (!!(__VLS_ctx.field.component === 'switch'))
                        return;
                    if (!(__VLS_ctx.field.component === 'radio'))
                        return;
                    __VLS_ctx.$emit('update:modelValue', option.value);
                    // @ts-ignore
                    [$emit,];
                }
            },
            type: "radio",
            checked: (String(__VLS_ctx.modelValue ?? '') === String(option.value)),
            disabled: (__VLS_ctx.disabled),
            name: (__VLS_ctx.field.key),
        });
        // @ts-ignore
        [field, disabled, modelValue,];
        (option.label);
    }
} else if (__VLS_ctx.field.component === 'checkbox') {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-option-list"},
    });
    for (const [option] of __VLS_getVForSourceType((__VLS_ctx.fieldOptions))) {
        // @ts-ignore
        [fieldOptions,];
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            key: (String(option.value)),
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onChange: (...[$event]) => {
                    if (!!(__VLS_ctx.field.component === 'description'))
                        return;
                    if (!!(__VLS_ctx.field.component === 'textarea'))
                        return;
                    if (!!(__VLS_ctx.field.component === 'switch'))
                        return;
                    if (!!(__VLS_ctx.field.component === 'radio'))
                        return;
                    if (!(__VLS_ctx.field.component === 'checkbox'))
                        return;
                    __VLS_ctx.updateCheckbox(option.value, $event.target.checked);
                    // @ts-ignore
                    [updateCheckbox,];
                }
            },
            type: "checkbox",
            checked: (Array.isArray(__VLS_ctx.modelValue) && __VLS_ctx.modelValue.some(item => String(item) === String(option.value))),
            disabled: (__VLS_ctx.disabled),
        });
        // @ts-ignore
        [disabled, modelValue, modelValue,];
        (option.label);
    }
} else if (['select', 'user', 'users', 'department', 'departments'].includes(__VLS_ctx.field.component)) {
    // @ts-ignore
    [field,];
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{'onUpdate:modelValue': {}},
        clearable: (true),
        disabled: (__VLS_ctx.disabled),
        multiple: (['users', 'departments'].includes(__VLS_ctx.field.component)),
        modelValue: (__VLS_ctx.modelValue || null),
        options: (__VLS_ctx.fieldOptions),
        optionValue: "value",
        optionLabel: "label",
        placeholder: (__VLS_ctx.field.placeholder || '请选择'),
    }));
    const __VLS_1 = __VLS_0({
        ...{'onUpdate:modelValue': {}},
        clearable: (true),
        disabled: (__VLS_ctx.disabled),
        multiple: (['users', 'departments'].includes(__VLS_ctx.field.component)),
        modelValue: (__VLS_ctx.modelValue || null),
        options: (__VLS_ctx.fieldOptions),
        optionValue: "value",
        optionLabel: "label",
        placeholder: (__VLS_ctx.field.placeholder || '请选择'),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!!(__VLS_ctx.field.component === 'description'))
                    return;
                if (!!(__VLS_ctx.field.component === 'textarea'))
                    return;
                if (!!(__VLS_ctx.field.component === 'switch'))
                    return;
                if (!!(__VLS_ctx.field.component === 'radio'))
                    return;
                if (!!(__VLS_ctx.field.component === 'checkbox'))
                    return;
                if (!(['select', 'user', 'users', 'department', 'departments'].includes(__VLS_ctx.field.component)))
                    return;
                __VLS_ctx.$emit('update:modelValue', $event);
                // @ts-ignore
                [field, field, disabled, modelValue, $emit, fieldOptions,];
            }
        });
    var __VLS_6 = {};
    var __VLS_2;
} else if (['date-range', 'datetime-range'].includes(__VLS_ctx.field.component)) {
    // @ts-ignore
    [field,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-range-field"},
    });
    /** @type {[typeof SystemDatePicker, ]} */
    ;
    // @ts-ignore
    const __VLS_8 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue?.start || ''),
        disabled: (__VLS_ctx.disabled),
        type: (__VLS_ctx.field.component === 'date-range' ? 'date' : 'datetime-local'),
        placeholder: "开始日期",
    }));
    const __VLS_9 = __VLS_8({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue?.start || ''),
        disabled: (__VLS_ctx.disabled),
        type: (__VLS_ctx.field.component === 'date-range' ? 'date' : 'datetime-local'),
        placeholder: "开始日期",
    }, ...__VLS_functionalComponentArgsRest(__VLS_8));
    let __VLS_11;
    let __VLS_12;
    const __VLS_13 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!!(__VLS_ctx.field.component === 'description'))
                    return;
                if (!!(__VLS_ctx.field.component === 'textarea'))
                    return;
                if (!!(__VLS_ctx.field.component === 'switch'))
                    return;
                if (!!(__VLS_ctx.field.component === 'radio'))
                    return;
                if (!!(__VLS_ctx.field.component === 'checkbox'))
                    return;
                if (!!(['select', 'user', 'users', 'department', 'departments'].includes(__VLS_ctx.field.component)))
                    return;
                if (!(['date-range', 'datetime-range'].includes(__VLS_ctx.field.component)))
                    return;
                __VLS_ctx.$emit('update:modelValue', {start: $event, end: __VLS_ctx.modelValue?.end || ''});
                // @ts-ignore
                [field, disabled, modelValue, modelValue, $emit,];
            }
        });
    var __VLS_10;
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemDatePicker, ]} */
    ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue?.end || ''),
        disabled: (__VLS_ctx.disabled),
        type: (__VLS_ctx.field.component === 'date-range' ? 'date' : 'datetime-local'),
        placeholder: "结束日期",
    }));
    const __VLS_16 = __VLS_15({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue?.end || ''),
        disabled: (__VLS_ctx.disabled),
        type: (__VLS_ctx.field.component === 'date-range' ? 'date' : 'datetime-local'),
        placeholder: "结束日期",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!!(__VLS_ctx.field.component === 'description'))
                    return;
                if (!!(__VLS_ctx.field.component === 'textarea'))
                    return;
                if (!!(__VLS_ctx.field.component === 'switch'))
                    return;
                if (!!(__VLS_ctx.field.component === 'radio'))
                    return;
                if (!!(__VLS_ctx.field.component === 'checkbox'))
                    return;
                if (!!(['select', 'user', 'users', 'department', 'departments'].includes(__VLS_ctx.field.component)))
                    return;
                if (!(['date-range', 'datetime-range'].includes(__VLS_ctx.field.component)))
                    return;
                __VLS_ctx.$emit('update:modelValue', {start: __VLS_ctx.modelValue?.start || '', end: $event});
                // @ts-ignore
                [field, disabled, modelValue, modelValue, $emit,];
            }
        });
    var __VLS_17;
} else {
    __VLS_asFunctionalElement(__VLS_elements.input, __VLS_elements.input)({
        ...{onInput: (__VLS_ctx.update)},
        ...{class: "workflow-input"},
        disabled: (__VLS_ctx.disabled),
        max: (__VLS_ctx.field.props?.max),
        maxlength: (__VLS_ctx.field.props?.maxLength),
        min: (__VLS_ctx.field.props?.min),
        minlength: (__VLS_ctx.field.props?.minLength),
        placeholder: (__VLS_ctx.field.placeholder),
        step: (__VLS_ctx.field.props?.scale === undefined ? undefined : 1 / 10 ** __VLS_ctx.field.props.scale),
        type: (__VLS_ctx.inputType),
        value: __VLS_ctx.modelValue,
    });
    // @ts-ignore
    [field, field, field, field, field, field, field, update, disabled, modelValue, inputType,];
}
/** @type {__VLS_StyleScopedClasses['workflow-field-description']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-textarea']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-switch']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-option-list']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-option-list']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-range-field']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-input']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
