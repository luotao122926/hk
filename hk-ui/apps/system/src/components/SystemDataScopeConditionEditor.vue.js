/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataPermissionOperator, DataPermissionValueType, DataType} from '@hk/core';
import {computed} from 'vue';
import SystemSelectField from './SystemSelectField.vue';
import SystemPagedSelectField from './SystemPagedSelectField.vue';
import SystemDatePicker from './SystemDatePicker.vue';
import SystemButton from './SystemButton.vue';
import {useDataScopeConditionOptions} from '../composables/useDataScopeConditionOptions';

const props = defineProps();
const emit = defineEmits();
const column = computed(() => props.metadata.columns.find(item => String(item.pageId) === String(props.modelValue.pageId)
    && String(item.columnId) === String(props.modelValue.columnId)));
const unavailable = computed(() => Boolean(props.modelValue.pageId)
    && (!props.metadata.pages.some(page => String(page.pageId) === String(props.modelValue.pageId))
        || Boolean(props.modelValue.columnId) && !column.value));
const pageOptions = computed(() => props.metadata.pages.map(item => ({
    value: String(item.pageId),
    label: item.pageName
})));
const columnOptions = computed(() => props.metadata.columns.filter(item => String(item.pageId) === String(props.modelValue.pageId))
    .map(item => ({value: String(item.columnId), label: item.columnName})));
const selectedPageId = computed(() => pageOptions.value.some(page => page.value === String(props.modelValue.pageId))
    ? String(props.modelValue.pageId) : null);
const selectedColumnId = computed(() => column.value ? String(column.value.columnId) : null);
const {options, loading, hasMore, optionError, loadMore, reload} = useDataScopeConditionOptions(props);
const multi = computed(() => new Set([DataPermissionOperator.IN, DataPermissionOperator.NOT_IN]).has(props.modelValue.operator));
const noValue = computed(() => new Set([DataPermissionOperator.IS_NULL, DataPermissionOperator.IS_NOT_NULL]).has(props.modelValue.operator));
const dataType = computed(() => column.value?.dataType || props.modelValue.dataType || DataType.STRING);
const usesOptions = computed(() => new Set([DataType.ENUM, DataType.API, DataType.BOOLEAN]).has(dataType.value));
const isDate = computed(() => new Set([DataType.DATE, DataType.DATETIME]).has(dataType.value) && !multi.value);
const operators = computed(() => {
    const all = [
        {value: DataPermissionOperator.EQ, label: '等于'}, {
            value: DataPermissionOperator.NE,
            label: '不等于'
        }, {value: DataPermissionOperator.IN, label: '属于'}, {value: DataPermissionOperator.NOT_IN, label: '不属于'},
        {value: DataPermissionOperator.GT, label: '大于'}, {
            value: DataPermissionOperator.GE,
            label: '大于等于'
        }, {value: DataPermissionOperator.LT, label: '小于'}, {value: DataPermissionOperator.LE, label: '小于等于'},
        {value: DataPermissionOperator.BETWEEN, label: '区间'}, {
            value: DataPermissionOperator.LIKE,
            label: '模糊匹配'
        }, {value: DataPermissionOperator.IS_NULL, label: '为空'}, {
            value: DataPermissionOperator.IS_NOT_NULL,
            label: '非空'
        }
    ];
    return all.filter(item => item.value === DataPermissionOperator.LIKE ? dataType.value === DataType.STRING
        : new Set([DataPermissionOperator.GT, DataPermissionOperator.GE, DataPermissionOperator.LT, DataPermissionOperator.LE, DataPermissionOperator.BETWEEN]).has(item.value) ? new Set([DataType.NUMBER, DataType.DATE, DataType.DATETIME]).has(dataType.value) : true);
});
const valueTypes = computed(() => [
    {value: DataPermissionValueType.FIXED, label: '固定值'},
    ...(new Set([DataType.NUMBER, DataType.API]).has(dataType.value) ? [{
        value: DataPermissionValueType.CURRENT_USER,
        label: '当前用户'
    }, {value: DataPermissionValueType.CURRENT_DEPT, label: '当前部门'}] : [])
]);
const selectedValues = computed(() => multi.value ? props.modelValue.valueContent : props.modelValue.valueContent[0] || null);
const textValue = computed(() => props.modelValue.valueContent.join(multi.value ? ',' : ''));

function update(patch) {
    emit('update:modelValue', {...props.modelValue, ...patch});
}

function selectPage(value) {
    if (props.modelValue.columnId && !window.confirm('切换页面将清空当前条件，是否继续？')) {
        return;
    }
    update({
        pageId: value ? String(value) : undefined,
        columnId: undefined,
        valueContent: [],
        valueLabels: [],
        operator: DataPermissionOperator.EQ,
        valueType: DataPermissionValueType.FIXED
    });
}

function selectColumn(value) {
    const selected = props.metadata.columns.find(item => String(item.columnId) === String(value));
    update({
        columnId: value ? String(value) : undefined,
        fieldCode: selected?.columnCode,
        dataType: selected?.dataType,
        dataSource: selected?.dataSource,
        columnLabel: selected?.columnName,
        operator: DataPermissionOperator.EQ,
        valueType: DataPermissionValueType.FIXED,
        valueContent: [],
        valueLabels: []
    });
}

function setValues(value) {
    const values = (Array.isArray(value) ? value : value == null || value === '' ? [] : [value]).map(String);
    update({
        valueContent: values,
        valueLabels: values.map(item => options.value.find(option => String(option.value) === item)?.label || item)
    });
}

function setValueAt(index, value) {
    const values = [...props.modelValue.valueContent];
    values[index] = value == null ? '' : String(value);
    update({valueContent: values});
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
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "scope-condition system-dialog-grid"},
});
if (__VLS_ctx.unavailable) {
    // @ts-ignore
    [unavailable,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        role: "alert",
        ...{class: "scope-value"},
    });
    (__VLS_ctx.modelValue.pageName || '页面');
    (__VLS_ctx.modelValue.columnLabel || '字段');
    // @ts-ignore
    [modelValue, modelValue,];
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedPageId),
    options: (__VLS_ctx.pageOptions),
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_1 = __VLS_0({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedPageId),
    options: (__VLS_ctx.pageOptions),
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({'update:modelValue': {}},
    {'onUpdate:modelValue': (__VLS_ctx.selectPage)});
// @ts-ignore
[selectedPageId, pageOptions, disabled, selectPage,];
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_7 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedColumnId),
    options: (__VLS_ctx.columnOptions),
    disabled: (__VLS_ctx.disabled || !__VLS_ctx.modelValue.pageId),
}));
const __VLS_8 = __VLS_7({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.selectedColumnId),
    options: (__VLS_ctx.columnOptions),
    disabled: (__VLS_ctx.disabled || !__VLS_ctx.modelValue.pageId),
}, ...__VLS_functionalComponentArgsRest(__VLS_7));
let __VLS_10;
let __VLS_11;
const __VLS_12 = ({'update:modelValue': {}},
    {'onUpdate:modelValue': (__VLS_ctx.selectColumn)});
// @ts-ignore
[modelValue, disabled, selectedColumnId, columnOptions, selectColumn,];
var __VLS_9;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{class: "system-dialog-field"},
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */
;
// @ts-ignore
const __VLS_14 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.operator),
    options: (__VLS_ctx.operators),
    clearable: (false),
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_15 = __VLS_14({
    ...{'onUpdate:modelValue': {}},
    modelValue: (__VLS_ctx.modelValue.operator),
    options: (__VLS_ctx.operators),
    clearable: (false),
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_14));
let __VLS_17;
let __VLS_18;
const __VLS_19 = ({'update:modelValue': {}},
    {
        'onUpdate:modelValue': (...[$event]) => {
            __VLS_ctx.update({operator: String($event), valueContent: [], valueLabels: []});
            // @ts-ignore
            [modelValue, disabled, operators, update,];
        }
    });
var __VLS_16;
if (!__VLS_ctx.noValue) {
    // @ts-ignore
    [noValue,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{class: "system-dialog-field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */
    ;
    // @ts-ignore
    const __VLS_21 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.valueType),
        options: (__VLS_ctx.valueTypes),
        clearable: (false),
        disabled: (__VLS_ctx.disabled),
    }));
    const __VLS_22 = __VLS_21({
        ...{'onUpdate:modelValue': {}},
        modelValue: (__VLS_ctx.modelValue.valueType),
        options: (__VLS_ctx.valueTypes),
        clearable: (false),
        disabled: (__VLS_ctx.disabled),
    }, ...__VLS_functionalComponentArgsRest(__VLS_21));
    let __VLS_24;
    let __VLS_25;
    const __VLS_26 = ({'update:modelValue': {}},
        {
            'onUpdate:modelValue': (...[$event]) => {
                if (!(!__VLS_ctx.noValue))
                    return;
                __VLS_ctx.update({valueType: String($event), valueContent: [], valueLabels: []});
                // @ts-ignore
                [modelValue, disabled, update, valueTypes,];
            }
        });
    var __VLS_23;
}
if (!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED) {
    // @ts-ignore
    [modelValue, noValue, DataPermissionValueType,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "system-dialog-field scope-value"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (__VLS_ctx.multi ? '（多个值）' : __VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN ? '（开始、结束）' : '');
    // @ts-ignore
    [modelValue, multi, DataPermissionOperator,];
    if (__VLS_ctx.usesOptions) {
        // @ts-ignore
        [usesOptions,];
        /** @type {[typeof SystemPagedSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_28 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
            ...{'onLoadMore': {}},
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.selectedValues),
            options: (__VLS_ctx.options),
            multiple: (__VLS_ctx.multi),
            disabled: (__VLS_ctx.disabled || !__VLS_ctx.modelValue.columnId),
            loadingMore: (__VLS_ctx.loading),
            hasMore: (__VLS_ctx.hasMore),
        }));
        const __VLS_29 = __VLS_28({
            ...{'onLoadMore': {}},
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.selectedValues),
            options: (__VLS_ctx.options),
            multiple: (__VLS_ctx.multi),
            disabled: (__VLS_ctx.disabled || !__VLS_ctx.modelValue.columnId),
            loadingMore: (__VLS_ctx.loading),
            hasMore: (__VLS_ctx.hasMore),
        }, ...__VLS_functionalComponentArgsRest(__VLS_28));
        let __VLS_31;
        let __VLS_32;
        const __VLS_33 = ({loadMore: {}},
            {onLoadMore: (__VLS_ctx.loadMore)});
        const __VLS_34 = ({'update:modelValue': {}},
            {'onUpdate:modelValue': (__VLS_ctx.setValues)});
        // @ts-ignore
        [modelValue, disabled, multi, selectedValues, options, loading, hasMore, loadMore, setValues,];
        var __VLS_30;
    } else if (__VLS_ctx.isDate) {
        // @ts-ignore
        [isDate,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "scope-value-pair"},
        });
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_36 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.modelValue.valueContent[0]),
            disabled: (__VLS_ctx.disabled),
            type: (__VLS_ctx.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
        }));
        const __VLS_37 = __VLS_36({
            ...{'onUpdate:modelValue': {}},
            modelValue: (__VLS_ctx.modelValue.valueContent[0]),
            disabled: (__VLS_ctx.disabled),
            type: (__VLS_ctx.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
        }, ...__VLS_functionalComponentArgsRest(__VLS_36));
        let __VLS_39;
        let __VLS_40;
        const __VLS_41 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!(!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED))
                        return;
                    if (!!(__VLS_ctx.usesOptions))
                        return;
                    if (!(__VLS_ctx.isDate))
                        return;
                    __VLS_ctx.setValueAt(0, $event);
                    // @ts-ignore
                    [modelValue, disabled, dataType, DataType, setValueAt,];
                }
            });
        var __VLS_38;
        if (__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN) {
            // @ts-ignore
            [modelValue, DataPermissionOperator,];
            /** @type {[typeof SystemDatePicker, ]} */
            ;
            // @ts-ignore
            const __VLS_43 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
                ...{'onUpdate:modelValue': {}},
                modelValue: (__VLS_ctx.modelValue.valueContent[1]),
                disabled: (__VLS_ctx.disabled),
                type: (__VLS_ctx.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
            }));
            const __VLS_44 = __VLS_43({
                ...{'onUpdate:modelValue': {}},
                modelValue: (__VLS_ctx.modelValue.valueContent[1]),
                disabled: (__VLS_ctx.disabled),
                type: (__VLS_ctx.dataType === __VLS_ctx.DataType.DATE ? 'date' : 'datetime-local'),
            }, ...__VLS_functionalComponentArgsRest(__VLS_43));
            let __VLS_46;
            let __VLS_47;
            const __VLS_48 = ({'update:modelValue': {}},
                {
                    'onUpdate:modelValue': (...[$event]) => {
                        if (!(!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED))
                            return;
                        if (!!(__VLS_ctx.usesOptions))
                            return;
                        if (!(__VLS_ctx.isDate))
                            return;
                        if (!(__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN))
                            return;
                        __VLS_ctx.setValueAt(1, $event);
                        // @ts-ignore
                        [modelValue, disabled, dataType, DataType, setValueAt,];
                    }
                });
            var __VLS_45;
        }
    } else if (__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN) {
        // @ts-ignore
        [modelValue, DataPermissionOperator,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "scope-value-pair"},
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!(!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED))
                        return;
                    if (!!(__VLS_ctx.usesOptions))
                        return;
                    if (!!(__VLS_ctx.isDate))
                        return;
                    if (!(__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN))
                        return;
                    __VLS_ctx.setValueAt(0, $event.target.value);
                    // @ts-ignore
                    [setValueAt,];
                }
            },
            type: "number",
            'aria-label': "开始值",
            value: (__VLS_ctx.modelValue.valueContent[0]),
            disabled: (__VLS_ctx.disabled),
        });
        // @ts-ignore
        [modelValue, disabled,];
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!(!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED))
                        return;
                    if (!!(__VLS_ctx.usesOptions))
                        return;
                    if (!!(__VLS_ctx.isDate))
                        return;
                    if (!(__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN))
                        return;
                    __VLS_ctx.setValueAt(1, $event.target.value);
                    // @ts-ignore
                    [setValueAt,];
                }
            },
            type: "number",
            'aria-label': "结束值",
            value: (__VLS_ctx.modelValue.valueContent[1]),
            disabled: (__VLS_ctx.disabled),
        });
        // @ts-ignore
        [modelValue, disabled,];
    } else {
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!(!__VLS_ctx.noValue && __VLS_ctx.modelValue.valueType === __VLS_ctx.DataPermissionValueType.FIXED))
                        return;
                    if (!!(__VLS_ctx.usesOptions))
                        return;
                    if (!!(__VLS_ctx.isDate))
                        return;
                    if (!!(__VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.BETWEEN))
                        return;
                    __VLS_ctx.setValues(__VLS_ctx.multi ? $event.target.value.split(',').map(value => value.trim()) : $event.target.value);
                    // @ts-ignore
                    [multi, setValues,];
                }
            },
            type: (__VLS_ctx.dataType === __VLS_ctx.DataType.NUMBER && !__VLS_ctx.multi ? 'number' : 'text'),
            value: (__VLS_ctx.textValue),
            disabled: (__VLS_ctx.disabled),
            placeholder: (__VLS_ctx.multi ? '多个值以逗号分隔' : __VLS_ctx.modelValue.operator === __VLS_ctx.DataPermissionOperator.LIKE ? '使用 % 作为通配符' : '请输入过滤值'),
        });
        // @ts-ignore
        [modelValue, disabled, multi, multi, DataPermissionOperator, dataType, DataType, textValue,];
    }
    if (__VLS_ctx.optionError) {
        // @ts-ignore
        [optionError,];
        __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
            role: "alert",
        });
        (__VLS_ctx.optionError);
        // @ts-ignore
        [optionError,];
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_50 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            variant: "ghost",
            disabled: (__VLS_ctx.loading || __VLS_ctx.disabled),
        }));
        const __VLS_51 = __VLS_50({
            ...{'onClick': {}},
            variant: "ghost",
            disabled: (__VLS_ctx.loading || __VLS_ctx.disabled),
        }, ...__VLS_functionalComponentArgsRest(__VLS_50));
        let __VLS_53;
        let __VLS_54;
        const __VLS_55 = ({click: {}},
            {onClick: (__VLS_ctx.reload)});
        const {default: __VLS_56} = __VLS_52.slots;
        // @ts-ignore
        [disabled, loading, reload,];
        var __VLS_52;
    }
}
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    variant: "danger",
    disabled: (__VLS_ctx.disabled),
}));
const __VLS_58 = __VLS_57({
    ...{'onClick': {}},
    variant: "danger",
    disabled: (__VLS_ctx.disabled),
}, ...__VLS_functionalComponentArgsRest(__VLS_57));
let __VLS_60;
let __VLS_61;
const __VLS_62 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.emit('remove');
            // @ts-ignore
            [disabled, emit,];
        }
    });
const {default: __VLS_63} = __VLS_59.slots;
var __VLS_59;
/** @type {__VLS_StyleScopedClasses['scope-condition']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */
;
/** @type {__VLS_StyleScopedClasses['scope-value']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */
;
/** @type {__VLS_StyleScopedClasses['scope-value']} */
;
/** @type {__VLS_StyleScopedClasses['scope-value-pair']} */
;
/** @type {__VLS_StyleScopedClasses['scope-value-pair']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
