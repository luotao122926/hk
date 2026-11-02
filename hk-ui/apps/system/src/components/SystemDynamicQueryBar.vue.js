/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {DataType} from '@hk/core';
import {ref} from 'vue';
import SystemButton from './SystemButton.vue';
import SystemMoreActions from './SystemMoreActions.vue';
import SystemQueryFieldDialog from './SystemQueryFieldDialog.vue';
import SystemDatePicker from './SystemDatePicker.vue';
import SystemPagedSelectField from './SystemPagedSelectField.vue';
import {useSystemDynamicQuery} from '../composables/useSystemDynamicQuery';

const {defineProps, defineEmits, defineSlots, withDefaults,} = {};
const props = withDefaults(defineProps(), {loading: false});
const emit = defineEmits();
const __VLS_slots = defineSlots();
void __VLS_slots;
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
        if (/^(createTime|updateTime)(Start|End)$/.test(code)
            && typeof value === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(value)) {
            value = `${value} ${code.endsWith('Start') ? '00:00:00' : '23:59:59'}`;
        }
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

const __VLS_defaults = {loading: false};
void __VLS_defaults;
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
// @ts-ignore
__VLS_withDotValue(dynamicQuery, {});
// @ts-ignore
__VLS_withDotValue(DataType, {});
// @ts-ignore
__VLS_withDotValue(dialogOpen, {});
void {};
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
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-dynamic-query-bar"},
});
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-dynamic-query-bar__fields"},
});
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__fields']} */
;
const __VLS_0 = __VLS_tryAsConstant((dynamicQuery.value.selectedFields.value));
for (const [field] of __VLS_vFor(__VLS_nonNull(__VLS_0))) {
    __VLS_asFunctionalElement1(__VLS_intrinsics.label, __VLS_intrinsics.label)({
        key: (field.code),
        ...{class: ({'is-date-range': field.type === 'date-range'})},
        ...{class: "system-dynamic-query-bar__field"},
    });
    /** @type {__VLS_StyleScopedClasses['is-date-range']} */
    ;
    /** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__field']} */
    ;
    __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
        ...{class: "system-dynamic-query-bar__label"},
    });
    /** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__label']} */
    ;
    (field.label);
    if (field.dataType === DataType.value.BOOLEAN || field.type === 'select') {
        const __VLS_1 = SystemPagedSelectField;
        // @ts-ignore
        const __VLS_2 = __VLS_asFunctionalComponent1(__VLS_1, new __VLS_1({
            // @ts-ignore
            ...{'onUpdate:modelValue': {}}, ...{'onLoadMore': {}},
            clearable: (true),
            disabled: (field.optionsLoading),
            hasMore: (field.optionsHasMore),
            loadingMore: (field.optionsLoadingMore),
            modelValue: __VLS_ctx.query[field.code],
            options: (field.options || []),
            placeholder: (field.optionsLoading ? '枚举加载中...' : field.placeholder || `请选择${field.label}`),
        }));
        const __VLS_3 = __VLS_2({
            ...{'onUpdate:modelValue': {}},
            ...{'onLoadMore': {}},
            clearable: (true),
            disabled: (field.optionsLoading),
            hasMore: (field.optionsHasMore),
            loadingMore: (field.optionsLoadingMore),
            modelValue: __VLS_ctx.query[field.code],
            options: (field.options || []),
            placeholder: (field.optionsLoading ? '枚举加载中...' : field.placeholder || `请选择${field.label}`),
        }, ...__VLS_functionalComponentArgsRest(__VLS_2));
        let __VLS_6;
        const __VLS_7 = {
            /** @type {typeof __VLS_6.'update:modelValue'} */
            'onUpdate:modelValue': // @ts-ignore
                (...[$event]) => {
                    void $event;
                    __VLS_withDotValue(DataType, {});
                    if (!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                        throw 0;
                    return (setValue(field.code, $event));
                    // @ts-ignore
                    [dynamicQuery, DataType, query,];
                },
        };
        void __VLS_7;
        const __VLS_8 = {
            /** @type {typeof __VLS_6.loadMore} */
            onLoadMore: // @ts-ignore
                (...[$event]) => {
                    void $event;
                    __VLS_withDotValue(DataType, {});
                    if (!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                        throw 0;
                    return (dynamicQuery.value.loadMoreOptions(field));
                    // @ts-ignore
                    [dynamicQuery,];
                },
        };
        void __VLS_8;
        var __VLS_4;
        var __VLS_5;
    } else if (field.type === 'date' || field.type === 'datetime-local') {
        const __VLS_9 = SystemDatePicker;
        // @ts-ignore
        const __VLS_10 = __VLS_asFunctionalComponent1(__VLS_9, new __VLS_9({
            // @ts-ignore
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[field.code] ?? '')),
            placeholder: (field.placeholder || `请选择${field.label}`),
            type: (field.type),
        }));
        const __VLS_11 = __VLS_10({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[field.code] ?? '')),
            placeholder: (field.placeholder || `请选择${field.label}`),
            type: (field.type),
        }, ...__VLS_functionalComponentArgsRest(__VLS_10));
        let __VLS_14;
        const __VLS_15 = {
            /** @type {typeof __VLS_14.'update:modelValue'} */
            'onUpdate:modelValue': // @ts-ignore
                (...[$event]) => {
                    void $event;
                    __VLS_withDotValue(DataType, {});
                    if (!!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                        throw 0;
                    if (!(field.type === 'date' || field.type === 'datetime-local'))
                        throw 0;
                    return (setValue(field.code, $event));
                    // @ts-ignore
                    [query,];
                },
        };
        void __VLS_15;
        var __VLS_12;
        var __VLS_13;
    } else if (field.type === 'date-range') {
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "system-dynamic-query-bar__date-range"},
        });
        /** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__date-range']} */
        ;
        const __VLS_16 = SystemDatePicker;
        // @ts-ignore
        const __VLS_17 = __VLS_asFunctionalComponent1(__VLS_16, new __VLS_16({
            // @ts-ignore
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[intervalKey(field.code, 'start')] ?? '')),
            placeholder: "开始日期",
            type: "date",
        }));
        const __VLS_18 = __VLS_17({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[intervalKey(field.code, 'start')] ?? '')),
            placeholder: "开始日期",
            type: "date",
        }, ...__VLS_functionalComponentArgsRest(__VLS_17));
        let __VLS_21;
        const __VLS_22 = {
            /** @type {typeof __VLS_21.'update:modelValue'} */
            'onUpdate:modelValue': // @ts-ignore
                (...[$event]) => {
                    void $event;
                    __VLS_withDotValue(DataType, {});
                    if (!!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                        throw 0;
                    if (!!(field.type === 'date' || field.type === 'datetime-local'))
                        throw 0;
                    if (!(field.type === 'date-range'))
                        throw 0;
                    return (setValue(intervalKey(field.code, 'start'), $event));
                    // @ts-ignore
                    [query,];
                },
        };
        void __VLS_22;
        var __VLS_19;
        var __VLS_20;
        __VLS_asFunctionalElement1(__VLS_intrinsics.span, __VLS_intrinsics.span)({
            ...{class: "system-dynamic-query-bar__date-separator"},
        });
        /** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__date-separator']} */
        ;
        const __VLS_23 = SystemDatePicker;
        // @ts-ignore
        const __VLS_24 = __VLS_asFunctionalComponent1(__VLS_23, new __VLS_23({
            // @ts-ignore
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[intervalKey(field.code, 'end')] ?? '')),
            placeholder: "结束日期",
            type: "date",
        }));
        const __VLS_25 = __VLS_24({
            ...{'onUpdate:modelValue': {}},
            modelValue: (String(__VLS_ctx.query[intervalKey(field.code, 'end')] ?? '')),
            placeholder: "结束日期",
            type: "date",
        }, ...__VLS_functionalComponentArgsRest(__VLS_24));
        let __VLS_28;
        const __VLS_29 = {
            /** @type {typeof __VLS_28.'update:modelValue'} */
            'onUpdate:modelValue': // @ts-ignore
                (...[$event]) => {
                    void $event;
                    __VLS_withDotValue(DataType, {});
                    if (!!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                        throw 0;
                    if (!!(field.type === 'date' || field.type === 'datetime-local'))
                        throw 0;
                    if (!(field.type === 'date-range'))
                        throw 0;
                    return (setValue(intervalKey(field.code, 'end'), $event));
                    // @ts-ignore
                    [query,];
                },
        };
        void __VLS_29;
        var __VLS_26;
        var __VLS_27;
    } else {
        __VLS_asFunctionalElement1(__VLS_intrinsics.input)({
            ...{
                onInput: // @ts-ignore
                    (...[$event]) => {
                        void $event;
                        __VLS_withDotValue(DataType, {});
                        if (!!(field.dataType === DataType.value.BOOLEAN || field.type === 'select'))
                            throw 0;
                        if (!!(field.type === 'date' || field.type === 'datetime-local'))
                            throw 0;
                        if (!!(field.type === 'date-range'))
                            throw 0;
                        return (setInputValue(field.code, $event));
                        // @ts-ignore
                        [];
                    }
            },
            ...{onKeyup: (search)},
            placeholder: (field.placeholder || `请输入${field.label}`),
            step: (field.type === 'number' ? 'any' : undefined),
            type: (field.type || 'text'),
            value: (String(__VLS_ctx.query[field.code] ?? '')),
        });
    }
    // @ts-ignore
    [query,];
}
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "system-dynamic-query-bar__actions"},
});
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__actions']} */
;
const __VLS_30 = SystemButton || SystemButton;
// @ts-ignore
const __VLS_31 = __VLS_asFunctionalComponent1(__VLS_30, new __VLS_30({
    // @ts-ignore
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading), ...{class: "system-dynamic-query-bar__search"},
    dataButtonName: "查询",
    variant: "query",
}));
const __VLS_32 = __VLS_31({
    ...{'onClick': {}},
    disabled: (__VLS_ctx.loading),
    ...{class: "system-dynamic-query-bar__search"},
    dataButtonName: "查询",
    variant: "query",
}, ...__VLS_functionalComponentArgsRest(__VLS_31));
let __VLS_35;
const __VLS_36 = {
    /** @type {typeof __VLS_35.click} */
    onClick: (search),
};
void __VLS_36;
/** @type {__VLS_StyleScopedClasses['system-dynamic-query-bar__search']} */
;
const {default: __VLS_37} = __VLS_nonNull(__VLS_33.slots);
(__VLS_ctx.loading ? '查询中...' : '查询');
// @ts-ignore
[loading, loading,];
var __VLS_33;
var __VLS_34;
__VLS_asFunctionalSlot(__VLS_slots.actions)({});
const __VLS_39 = SystemMoreActions || SystemMoreActions;
// @ts-ignore
const __VLS_40 = __VLS_asFunctionalComponent1(__VLS_39, new __VLS_39({
// @ts-ignore
}));
const __VLS_41 = __VLS_40({}, ...__VLS_functionalComponentArgsRest(__VLS_40));
const {default: __VLS_44} = __VLS_nonNull(__VLS_42.slots);
const __VLS_45 = SystemButton || SystemButton;
// @ts-ignore
const __VLS_46 = __VLS_asFunctionalComponent1(__VLS_45, new __VLS_45({
    // @ts-ignore
    ...{'onClick': {}}, dataButtonAccessIgnore: "true", variant: "ghost",
}));
const __VLS_47 = __VLS_46({
    ...{'onClick': {}},
    dataButtonAccessIgnore: "true",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_46));
let __VLS_50;
const __VLS_51 = {
    /** @type {typeof __VLS_50.click} */
    onClick: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (dialogOpen.value = true);
            // @ts-ignore
            [dialogOpen,];
        },
};
void __VLS_51;
const {default: __VLS_52} = __VLS_nonNull(__VLS_48.slots);
// @ts-ignore
[];
var __VLS_48;
var __VLS_49;
const __VLS_53 = SystemButton || SystemButton;
// @ts-ignore
const __VLS_54 = __VLS_asFunctionalComponent1(__VLS_53, new __VLS_53({
    // @ts-ignore
    ...{'onClick': {}}, dataButtonName: "重置", variant: "ghost",
}));
const __VLS_55 = __VLS_54({
    ...{'onClick': {}},
    dataButtonName: "重置",
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_54));
let __VLS_58;
const __VLS_59 = {
    /** @type {typeof __VLS_58.click} */
    onClick: (reset),
};
void __VLS_59;
const {default: __VLS_60} = __VLS_nonNull(__VLS_56.slots);
// @ts-ignore
[];
var __VLS_56;
var __VLS_57;
__VLS_asFunctionalSlot(__VLS_slots.moreActions)({});
// @ts-ignore
[];
var __VLS_42;
const __VLS_62 = SystemQueryFieldDialog;
// @ts-ignore
const __VLS_63 = __VLS_asFunctionalComponent1(__VLS_62, new __VLS_62({
    // @ts-ignore
    ...{'onClose': {}}, ...{'onConfirm': {}},
    fields: (dynamicQuery.value.availableFields.value),
    open: (dialogOpen.value),
    selectedCodes: (dynamicQuery.value.selectedCodes.value),
}));
const __VLS_64 = __VLS_63({
    ...{'onClose': {}},
    ...{'onConfirm': {}},
    fields: (dynamicQuery.value.availableFields.value),
    open: (dialogOpen.value),
    selectedCodes: (dynamicQuery.value.selectedCodes.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_63));
let __VLS_67;
const __VLS_68 = {
    /** @type {typeof __VLS_67.close} */
    onClose: // @ts-ignore
        (...[$event]) => {
            void $event;
            return (dialogOpen.value = false);
            // @ts-ignore
            [dynamicQuery, dynamicQuery, dialogOpen, dialogOpen,];
        },
};
void __VLS_68;
const __VLS_69 = {
    /** @type {typeof __VLS_67.confirm} */
    onConfirm: (confirmFields),
};
void __VLS_69;
var __VLS_65;
var __VLS_66;
// @ts-ignore
[];
const __VLS_base = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
const __VLS_export = {};
export default {};
