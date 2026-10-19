/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {DataType} from '@hk/core';
import {ref} from 'vue';
import SystemButton from './SystemButton.vue';
import SystemMoreActions from './SystemMoreActions.vue';
import SystemQueryFieldDialog from './SystemQueryFieldDialog.vue';
import SystemDatePicker from './SystemDatePicker.vue';
import SystemPagedSelectField from './SystemPagedSelectField.vue';
import {useSystemDynamicQuery} from '../composables/useSystemDynamicQuery';

const props = withDefaults(defineProps(), {loading: false});
const emit = defineEmits();
const __VLS_slots = defineSlots();
const dialogOpen = ref(false);
const valueScopes = {
    get form() {
        return props.formValues;
    },
    get context() {
        return props.contextValues;
    }
};
const dynamicQuery = useSystemDynamicQuery(props.query, props.enumServicePrefix, valueScopes);

function search() {
    emit('search', dynamicQuery.prepareSearch());
}

function confirmFields(codes) {
    dynamicQuery.setSelectedCodes(codes);
    dialogOpen.value = false;
}

function setValue(code, value) {
    props.query[code] = value;
}

function setInputValue(code, event) {
    setValue(code, event.target.value);
}

function intervalKey(code, boundary) {
    return `${code}${boundary === 'start' ? 'Start' : 'End'}`;
}

function reset() {
    dynamicQuery.clearAvailableValues();
    emit('reset');
}

debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = {loading: false};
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
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__date-range']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
;
/** @type {__VLS_StyleScopedClasses['is-date-range']} */
;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dynamic-query-bar"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dynamic-query-bar__fields"},
});
for (const [field] of __VLS_getVForSourceType((__VLS_ctx.dynamicQuery.selectedFields.value))) {
    // @ts-ignore
    [dynamicQuery,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        key: (field.code),
        ...{class: ({'is-date-range': field.type === 'date-range'})},
        ...{class: "system-dynamic-query-bar__field"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "system-dynamic-query-bar__label"},
    });
    (field.label);
    if (field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select') {
        // @ts-ignore
        [DataType,];
        /** @type {[typeof SystemPagedSelectField, ]} */
        ;
        // @ts-ignore
        const __VLS_0 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
            ...{'onUpdate:modelValue': {}},
            ...{'onLoadMore': {}},
            clearable: (true),
            disabled: (field.optionsLoading),
            hasMore: (field.optionsHasMore),
            loadingMore: (field.optionsLoadingMore),
            modelValue: __VLS_ctx.query[field.code],
            options: (field.options || []),
            placeholder: (field.optionsLoading ? '枚举加载中...' : field.placeholder || `请选择${field.label}`),
        }));
        const __VLS_1 = __VLS_0({
            ...{'onUpdate:modelValue': {}},
            ...{'onLoadMore': {}},
            clearable: (true),
            disabled: (field.optionsLoading),
            hasMore: (field.optionsHasMore),
            loadingMore: (field.optionsLoadingMore),
            modelValue: __VLS_ctx.query[field.code],
            options: (field.options || []),
            placeholder: (field.optionsLoading ? '枚举加载中...' : field.placeholder || `请选择${field.label}`),
        }, ...__VLS_functionalComponentArgsRest(__VLS_0));
        let __VLS_3;
        let __VLS_4;
        const __VLS_5 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    __VLS_ctx.setValue(field.code, $event);
                    // @ts-ignore
                    [query, setValue,];
                }
            });
        const __VLS_6 = ({loadMore: {}},
            {
                onLoadMore: (...[$event]) => {
                    if (!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    __VLS_ctx.dynamicQuery.loadMoreOptions(field);
                    // @ts-ignore
                    [dynamicQuery,];
                }
            });
        var __VLS_2;
    } else if (field.type === 'date' || field.type === 'datetime-local') {
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_8 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[field.code] ?? '')),
            placeholder: (field.placeholder || `请选择${field.label}`),
            type: (field.type),
        }));
        const __VLS_9 = __VLS_8({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[field.code] ?? '')),
            placeholder: (field.placeholder || `请选择${field.label}`),
            type: (field.type),
        }, ...__VLS_functionalComponentArgsRest(__VLS_8));
        let __VLS_11;
        let __VLS_12;
        const __VLS_13 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    if (!(field.type === 'date' || field.type === 'datetime-local'))
                        return;
                    __VLS_ctx.setValue(field.code, $event);
                    // @ts-ignore
                    [query, setValue,];
                }
            });
        var __VLS_10;
    } else if (field.type === 'date-range') {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "system-dynamic-query-bar__date-range"},
        });
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_15 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[__VLS_ctx.intervalKey(field.code, 'start')] ?? '')),
            placeholder: "开始日期",
            type: "date",
        }));
        const __VLS_16 = __VLS_15({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[__VLS_ctx.intervalKey(field.code, 'start')] ?? '')),
            placeholder: "开始日期",
            type: "date",
        }, ...__VLS_functionalComponentArgsRest(__VLS_15));
        let __VLS_18;
        let __VLS_19;
        const __VLS_20 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    if (!!(field.type === 'date' || field.type === 'datetime-local'))
                        return;
                    if (!(field.type === 'date-range'))
                        return;
                    __VLS_ctx.setValue(__VLS_ctx.intervalKey(field.code, 'start'), $event);
                    // @ts-ignore
                    [query, setValue, intervalKey, intervalKey,];
                }
            });
        var __VLS_17;
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "system-dynamic-query-bar__date-separator"},
        });
        /** @type {[typeof SystemDatePicker, ]} */
        ;
        // @ts-ignore
        const __VLS_22 = __VLS_asFunctionalComponent(SystemDatePicker, new SystemDatePicker({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[__VLS_ctx.intervalKey(field.code, 'end')] ?? '')),
            placeholder: "结束日期",
            type: "date",
        }));
        const __VLS_23 = __VLS_22({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[__VLS_ctx.intervalKey(field.code, 'end')] ?? '')),
            placeholder: "结束日期",
            type: "date",
        }, ...__VLS_functionalComponentArgsRest(__VLS_22));
        let __VLS_25;
        let __VLS_26;
        const __VLS_27 = ({'update:modelValue': {}},
            {
                'onUpdate:modelValue': (...[$event]) => {
                    if (!!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    if (!!(field.type === 'date' || field.type === 'datetime-local'))
                        return;
                    if (!(field.type === 'date-range'))
                        return;
                    __VLS_ctx.setValue(__VLS_ctx.intervalKey(field.code, 'end'), $event);
                    // @ts-ignore
                    [query, setValue, intervalKey, intervalKey,];
                }
            });
        var __VLS_24;
    } else {
        __VLS_asFunctionalElement(__VLS_elements.input)({
            ...{
                onInput: (...[$event]) => {
                    if (!!(field.dataType === __VLS_ctx.DataType.BOOLEAN || field.type === 'select'))
                        return;
                    if (!!(field.type === 'date' || field.type === 'datetime-local'))
                        return;
                    if (!!(field.type === 'date-range'))
                        return;
                    __VLS_ctx.setInputValue(field.code, $event);
                    // @ts-ignore
                    [setInputValue,];
                }
            },
            ...{onKeyup: (__VLS_ctx.search)},
            placeholder: (field.placeholder || `请输入${field.label}`),
            step: (field.type === 'number' ? 'any' : undefined),
            type: (field.type || 'text'),
            value: (String(__VLS_ctx.query[field.code] ?? '')),
        });
        // @ts-ignore
        [query, search,];
    }
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-dynamic-query-bar__actions"},
});
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading),
    ...{class: "system-dynamic-query-bar__search"},
    dataButtonName: "查询",
    variant: "query",
}));
const __VLS_30 = __VLS_29({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading),
    ...{class: "system-dynamic-query-bar__search"},
    dataButtonName: "查询",
    variant: "query",
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
let __VLS_32;
let __VLS_33;
const __VLS_34 = ({click: {}},
    {onClick: (__VLS_ctx.search)});
const {default: __VLS_35} = __VLS_31.slots;
// @ts-ignore
[search, loading,];
(__VLS_ctx.loading ? '查询中...' : '查询');
// @ts-ignore
[loading,];
var __VLS_31;
__VLS_asFunctionalSlot(__VLS_slots.actions)({});
/** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
const __VLS_38 = __VLS_37({}, ...__VLS_functionalComponentArgsRest(__VLS_37));
const {default: __VLS_40} = __VLS_39.slots;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_41 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    dataButtonAccessIgnore: "true",
    variant: "ghost",
}));
const __VLS_42 = __VLS_41({
    ...{'onClick': {}},
    dataButtonAccessIgnore: "true",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_41));
let __VLS_44;
let __VLS_45;
const __VLS_46 = ({click: {}},
    {
        onClick: (...[$event]) => {
            __VLS_ctx.dialogOpen = true;
            // @ts-ignore
            [dialogOpen,];
        }
    });
const {default: __VLS_47} = __VLS_43.slots;
var __VLS_43;
/** @type {[typeof SystemButton, typeof SystemButton, ]} */
;
// @ts-ignore
const __VLS_48 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
    ...{'onClick': {}},
    dataButtonName: "重置",
    variant: "ghost",
}));
const __VLS_49 = __VLS_48({
    ...{'onClick': {}},
    dataButtonName: "重置",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_48));
let __VLS_51;
let __VLS_52;
const __VLS_53 = ({click: {}},
    {onClick: (__VLS_ctx.reset)});
const {default: __VLS_54} = __VLS_50.slots;
// @ts-ignore
[reset,];
var __VLS_50;
__VLS_asFunctionalSlot(__VLS_slots.moreActions)({});
var __VLS_39;
/** @type {[typeof SystemQueryFieldDialog, ]} */
;
// @ts-ignore
const __VLS_56 = __VLS_asFunctionalComponent(SystemQueryFieldDialog, new SystemQueryFieldDialog({
    ...{'onClose': {}},
    ...{'onConfirm': {}},
    fields: (__VLS_ctx.dynamicQuery.availableFields.value),
    open: (__VLS_ctx.dialogOpen),
    selectedCodes: (__VLS_ctx.dynamicQuery.selectedCodes.value),
}));
const __VLS_57 = __VLS_56({
    ...{'onClose': {}},
    ...{'onConfirm': {}},
    fields: (__VLS_ctx.dynamicQuery.availableFields.value),
    open: (__VLS_ctx.dialogOpen),
    selectedCodes: (__VLS_ctx.dynamicQuery.selectedCodes.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_56));
let __VLS_59;
let __VLS_60;
const __VLS_61 = ({close: {}},
    {
        onClose: (...[$event]) => {
            __VLS_ctx.dialogOpen = false;
            // @ts-ignore
            [dynamicQuery, dynamicQuery, dialogOpen, dialogOpen,];
        }
    });
const __VLS_62 = ({confirm: {}},
    {onConfirm: (__VLS_ctx.confirmFields)});
// @ts-ignore
[confirmFields,];
var __VLS_58;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
/** @type {__VLS_StyleScopedClasses['is-date-range']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__label']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__date-range']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__date-separator']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__actions']} */
;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__search']} */
;
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};
