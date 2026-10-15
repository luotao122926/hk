import { DataType, ApiDataSourceParamSource } from '@hk/core';
import SystemSelectField from './SystemSelectField.vue';
import SystemPagedSelectField from './SystemPagedSelectField.vue';
import SystemButton from './SystemButton.vue';
import SystemDialog from './SystemDialog.vue';
import { computed, reactive, ref, watch } from 'vue';
import { API_DATA_SOURCE_PARAM_OPTIONS, COLUMN_DATA_TYPE_OPTIONS, parseArrayOptions } from '@hk/core';
const props = defineProps();
const emit = defineEmits();
const form = reactive({
    pageId: '',
    parentId: 0,
    columnCode: '',
    columnName: '',
    dataType: DataType.STRING,
    dataSource: '',
    dataSourceParams: '',
    orderNum: 0,
    status: '0',
    remark: ''
});
const apiParams = ref([]);
const arrayOptions = ref([]);
const previousDataType = ref(DataType.STRING);
function parseApiParams(value) {
    if (!value?.trim()) {
        return [];
    }
    try {
        const parsed = JSON.parse(value);
        return Array.isArray(parsed) ? parsed : [];
    }
    catch {
        return [];
    }
}
watch(() => props.modelValue, (value) => {
    Object.assign(form, {
        pageId: '',
        parentId: 0,
        columnCode: '',
        columnName: '',
        dataType: DataType.STRING,
        dataSource: '',
        dataSourceParams: '',
        orderNum: 0,
        status: '0',
        remark: '', ...value
    });
    apiParams.value = parseApiParams(value.dataSourceParams);
    arrayOptions.value = value.dataType === DataType.ARRAY
        ? parseArrayOptions(value.dataSource).map(option => ({ ...option }))
        : [];
    previousDataType.value = value.dataType || DataType.STRING;
}, { immediate: true, deep: true });
function changeDataType(value) {
    const nextDataType = String(value || DataType.STRING);
    if (nextDataType === previousDataType.value) {
        return;
    }
    form.dataSource = '';
    form.dataSourceParams = '';
    apiParams.value = [];
    arrayOptions.value = [];
    previousDataType.value = nextDataType;
}
function addArrayOption() {
    arrayOptions.value = [...arrayOptions.value, { label: '', value: '' }];
}
function removeArrayOption(index) {
    arrayOptions.value = arrayOptions.value.filter((_, currentIndex) => currentIndex !== index);
}
function addApiParam() {
    apiParams.value = [...apiParams.value, {
            name: '',
            source: ApiDataSourceParamSource.QUERY_FIELD,
            sourceField: '',
            required: false
        }];
}
function removeApiParam(index) {
    apiParams.value = apiParams.value.filter((_, currentIndex) => currentIndex !== index);
}
function changeApiParamSource(param) {
    if (param.source === ApiDataSourceParamSource.FIXED) {
        delete param.sourceField;
        param.value = '';
    }
    else {
        delete param.value;
        param.sourceField = '';
    }
}
function submit() {
    if (form.dataType === DataType.ARRAY) {
        form.dataSource = JSON.stringify(arrayOptions.value);
    }
    form.dataSourceParams = form.dataType === DataType.API && apiParams.value.length > 0
        ? JSON.stringify(apiParams.value)
        : '';
    emit('submit', { ...form });
}
const parentOptions = computed(() => {
    const excludedIds = new Set();
    if (form.columnId !== undefined && form.columnId !== null && form.columnId !== '') {
        excludedIds.add(String(form.columnId));
        let changed = true;
        while (changed) {
            changed = false;
            for (const column of props.columns) {
                if (column.columnId === undefined || column.columnId === null) {
                    continue;
                }
                if (excludedIds.has(String(column.parentId || 0)) && !excludedIds.has(String(column.columnId))) {
                    excludedIds.add(String(column.columnId));
                    changed = true;
                }
            }
        }
    }
    return [
        { value: 0, label: '顶层节点' },
        ...props.columns
            .filter((column) => String(column.pageId || '') === String(form.pageId || ''))
            .filter((column) => !excludedIds.has(String(column.columnId)))
            .map((column) => ({
            value: column.columnId,
            label: `${column.columnName}（${column.columnCode}）`
        }))
    ];
});
watch(() => form.pageId, (pageId) => {
    if (!form.parentId) {
        return;
    }
    const parent = props.columns.find((column) => String(column.columnId) === String(form.parentId));
    if (!parent || String(parent.pageId || '') !== String(pageId || '')) {
        form.parentId = 0;
    }
});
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
/** @type {__VLS_StyleScopedClasses['api-params__required']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__required']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__row']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__remove']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__row']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options__row']} */ ;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "列管理",
    width: "min(880px, 100%)",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.loading),
    open: (__VLS_ctx.open),
    title: (__VLS_ctx.title),
    eyebrow: "列管理",
    width: "min(880px, 100%)",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ close: {} },
    { onClose: (...[$event]) => {
            __VLS_ctx.emit('close');
            // @ts-ignore
            [loading, open, title, emit,];
        } });
const __VLS_6 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.submit) });
var __VLS_7 = {};
const { default: __VLS_8 } = __VLS_2.slots;
// @ts-ignore
[submit,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemPagedSelectField, ]} */ ;
// @ts-ignore
const __VLS_9 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.pageId),
    hasMore: (__VLS_ctx.pagesHasMore),
    loadingMore: (__VLS_ctx.pagesLoadingMore),
    options: (__VLS_ctx.pages),
    optionLabel: "pageName",
    optionValue: "pageId",
    placeholder: "请选择",
}));
const __VLS_10 = __VLS_9({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.pageId),
    hasMore: (__VLS_ctx.pagesHasMore),
    loadingMore: (__VLS_ctx.pagesLoadingMore),
    options: (__VLS_ctx.pages),
    optionLabel: "pageName",
    optionValue: "pageId",
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_9));
let __VLS_12;
let __VLS_13;
const __VLS_14 = ({ loadMore: {} },
    { onLoadMore: (...[$event]) => {
            __VLS_ctx.emit('load-more-pages');
            // @ts-ignore
            [emit, form, pagesHasMore, pagesLoadingMore, pages,];
        } });
var __VLS_11;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemPagedSelectField, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemPagedSelectField, new SystemPagedSelectField({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.parentId),
    clearable: (false),
    hasMore: (__VLS_ctx.columnsHasMore),
    loadingMore: (__VLS_ctx.columnsLoadingMore),
    options: (__VLS_ctx.parentOptions),
    placeholder: "请选择父节点",
}));
const __VLS_17 = __VLS_16({
    ...{ 'onLoadMore': {} },
    modelValue: (__VLS_ctx.form.parentId),
    clearable: (false),
    hasMore: (__VLS_ctx.columnsHasMore),
    loadingMore: (__VLS_ctx.columnsLoadingMore),
    options: (__VLS_ctx.parentOptions),
    placeholder: "请选择父节点",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_19;
let __VLS_20;
const __VLS_21 = ({ loadMore: {} },
    { onLoadMore: (...[$event]) => {
            __VLS_ctx.emit('load-more-columns');
            // @ts-ignore
            [emit, form, columnsHasMore, columnsLoadingMore, parentOptions,];
        } });
var __VLS_18;
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({});
(__VLS_ctx.form.columnCode);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({});
(__VLS_ctx.form.columnName);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_23 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.form.dataType),
    clearable: (false),
    options: (__VLS_ctx.COLUMN_DATA_TYPE_OPTIONS),
    placeholder: "请选择数据类型",
}));
const __VLS_24 = __VLS_23({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.form.dataType),
    clearable: (false),
    options: (__VLS_ctx.COLUMN_DATA_TYPE_OPTIONS),
    placeholder: "请选择数据类型",
}, ...__VLS_functionalComponentArgsRest(__VLS_23));
let __VLS_26;
let __VLS_27;
const __VLS_28 = ({ change: {} },
    { onChange: (__VLS_ctx.changeDataType) });
// @ts-ignore
[form, COLUMN_DATA_TYPE_OPTIONS, changeDataType,];
var __VLS_25;
if (__VLS_ctx.form.dataType === __VLS_ctx.DataType.ENUM) {
    // @ts-ignore
    [form, DataType,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemSelectField, ]} */ ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
        modelValue: (__VLS_ctx.form.dataSource),
        clearable: (false),
        options: (__VLS_ctx.enumDataSources),
        placeholder: "请选择枚举缓存 Key",
    }));
    const __VLS_31 = __VLS_30({
        modelValue: (__VLS_ctx.form.dataSource),
        clearable: (false),
        options: (__VLS_ctx.enumDataSources),
        placeholder: "请选择枚举缓存 Key",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    // @ts-ignore
    [form, enumDataSources,];
}
if (__VLS_ctx.form.dataType === __VLS_ctx.DataType.API) {
    // @ts-ignore
    [form, DataType,];
    __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
        ...{ class: "system-dialog-field system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        maxlength: "255",
        placeholder: "请输入网关相对路径，例如 /system/user/options",
    });
    (__VLS_ctx.form.dataSource);
    // @ts-ignore
    [form,];
}
if (__VLS_ctx.form.dataType === __VLS_ctx.DataType.ARRAY) {
    // @ts-ignore
    [form, DataType,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "array-options system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "array-options__header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "compact",
        variant: "secondary",
    }));
    const __VLS_35 = __VLS_34({
        ...{ 'onClick': {} },
        size: "compact",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    let __VLS_37;
    let __VLS_38;
    const __VLS_39 = ({ click: {} },
        { onClick: (__VLS_ctx.addArrayOption) });
    const { default: __VLS_40 } = __VLS_36.slots;
    // @ts-ignore
    [addArrayOption,];
    var __VLS_36;
    if (__VLS_ctx.arrayOptions.length === 0) {
        // @ts-ignore
        [arrayOptions,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "array-options__empty" },
        });
    }
    for (const [option, index] of __VLS_getVForSourceType((__VLS_ctx.arrayOptions))) {
        // @ts-ignore
        [arrayOptions,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            key: (index),
            ...{ class: "array-options__row" },
        });
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "system-dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            maxlength: "100",
            placeholder: "例如 启用",
        });
        (option.label);
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "system-dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            maxlength: "255",
            placeholder: "例如 0",
        });
        (option.value);
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
        // @ts-ignore
        const __VLS_41 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{ 'onClick': {} },
            ...{ class: "array-options__remove" },
            size: "compact",
            variant: "ghost",
        }));
        const __VLS_42 = __VLS_41({
            ...{ 'onClick': {} },
            ...{ class: "array-options__remove" },
            size: "compact",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_41));
        let __VLS_44;
        let __VLS_45;
        const __VLS_46 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(__VLS_ctx.form.dataType === __VLS_ctx.DataType.ARRAY))
                        return;
                    __VLS_ctx.removeArrayOption(index);
                    // @ts-ignore
                    [removeArrayOption,];
                } });
        const { default: __VLS_47 } = __VLS_43.slots;
        var __VLS_43;
    }
}
if (__VLS_ctx.form.dataType === __VLS_ctx.DataType.API) {
    // @ts-ignore
    [form, DataType,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "api-params system-dialog-field--full" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "api-params__header" },
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_48 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "compact",
        variant: "secondary",
    }));
    const __VLS_49 = __VLS_48({
        ...{ 'onClick': {} },
        size: "compact",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_48));
    let __VLS_51;
    let __VLS_52;
    const __VLS_53 = ({ click: {} },
        { onClick: (__VLS_ctx.addApiParam) });
    const { default: __VLS_54 } = __VLS_50.slots;
    // @ts-ignore
    [addApiParam,];
    var __VLS_50;
    if (__VLS_ctx.apiParams.length === 0) {
        // @ts-ignore
        [apiParams,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "api-params__empty" },
        });
    }
    for (const [param, index] of __VLS_getVForSourceType((__VLS_ctx.apiParams))) {
        // @ts-ignore
        [apiParams,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            key: (index),
            ...{ class: "api-params__row" },
        });
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "system-dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        __VLS_asFunctionalElement(__VLS_elements.input)({
            maxlength: "64",
            placeholder: "例如 systemId",
        });
        (param.name);
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "system-dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemSelectField, ]} */ ;
        // @ts-ignore
        const __VLS_55 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
            ...{ 'onChange': {} },
            modelValue: (param.source),
            clearable: (false),
            options: (__VLS_ctx.API_DATA_SOURCE_PARAM_OPTIONS),
        }));
        const __VLS_56 = __VLS_55({
            ...{ 'onChange': {} },
            modelValue: (param.source),
            clearable: (false),
            options: (__VLS_ctx.API_DATA_SOURCE_PARAM_OPTIONS),
        }, ...__VLS_functionalComponentArgsRest(__VLS_55));
        let __VLS_58;
        let __VLS_59;
        const __VLS_60 = ({ change: {} },
            { onChange: (...[$event]) => {
                    if (!(__VLS_ctx.form.dataType === __VLS_ctx.DataType.API))
                        return;
                    __VLS_ctx.changeApiParamSource(param);
                    // @ts-ignore
                    [API_DATA_SOURCE_PARAM_OPTIONS, changeApiParamSource,];
                } });
        var __VLS_57;
        __VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
            ...{ class: "system-dialog-field" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (param.source === __VLS_ctx.ApiDataSourceParamSource.FIXED ? '固定值' : '来源字段');
        // @ts-ignore
        [ApiDataSourceParamSource,];
        if (param.source === __VLS_ctx.ApiDataSourceParamSource.FIXED) {
            // @ts-ignore
            [ApiDataSourceParamSource,];
            __VLS_asFunctionalElement(__VLS_elements.input)({
                placeholder: "请输入固定值",
            });
            (param.value);
        }
        else {
            __VLS_asFunctionalElement(__VLS_elements.input)({
                maxlength: "64",
                placeholder: "请输入字段名",
            });
            (param.sourceField);
        }
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "api-params__required" },
        });
        __VLS_asFunctionalElement(__VLS_elements.input)({
            type: "checkbox",
        });
        (param.required);
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
        // @ts-ignore
        const __VLS_62 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{ 'onClick': {} },
            ...{ class: "api-params__remove" },
            size: "compact",
            variant: "ghost",
        }));
        const __VLS_63 = __VLS_62({
            ...{ 'onClick': {} },
            ...{ class: "api-params__remove" },
            size: "compact",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_62));
        let __VLS_65;
        let __VLS_66;
        const __VLS_67 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(__VLS_ctx.form.dataType === __VLS_ctx.DataType.API))
                        return;
                    __VLS_ctx.removeApiParam(index);
                    // @ts-ignore
                    [removeApiParam,];
                } });
        const { default: __VLS_68 } = __VLS_64.slots;
        var __VLS_64;
    }
}
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    min: "0",
    type: "number",
});
(__VLS_ctx.form.orderNum);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_69 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}));
const __VLS_70 = __VLS_69({
    modelValue: (__VLS_ctx.form.status),
    options: ([{ value: '0', label: '启用' }, { value: '1', label: '停用' }]),
    placeholder: "请选择",
}, ...__VLS_functionalComponentArgsRest(__VLS_69));
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.form.remark),
    rows: "3",
});
// @ts-ignore
[form,];
{
    const { footer: __VLS_73 } = __VLS_2.slots;
    const [{ close, submit: submitDialog }] = __VLS_getSlotParameters(__VLS_73);
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_74 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }));
    const __VLS_75 = __VLS_74({
        ...{ 'onClick': {} },
        size: "dialog",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_74));
    let __VLS_77;
    let __VLS_78;
    const __VLS_79 = ({ click: {} },
        { onClick: (close) });
    const { default: __VLS_80 } = __VLS_76.slots;
    var __VLS_76;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_81 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }));
    const __VLS_82 = __VLS_81({
        ...{ 'onClick': {} },
        disabled: (__VLS_ctx.loading),
        size: "dialog",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_81));
    let __VLS_84;
    let __VLS_85;
    const __VLS_86 = ({ click: {} },
        { onClick: (submitDialog) });
    const { default: __VLS_87 } = __VLS_83.slots;
    // @ts-ignore
    [loading,];
    (__VLS_ctx.loading ? '保存中...' : '保存');
    // @ts-ignore
    [loading,];
    var __VLS_83;
}
var __VLS_2;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options__header']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options__row']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['array-options__remove']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__header']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__empty']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__row']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__required']} */ ;
/** @type {__VLS_StyleScopedClasses['api-params__remove']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
