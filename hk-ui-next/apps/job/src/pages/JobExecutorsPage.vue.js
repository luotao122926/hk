/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { runtimeEnv } from '@hk/config/runtime';
import { computed, onMounted, reactive, ref, shallowRef } from 'vue';
import { deleteJobGroup, formatDisplayTime, listJobGroups, saveJobGroup, showNotice } from '@hk/core';
import { SystemButton, SystemRowActions } from '@hk/ui';
import SystemDialog from '../../../system/src/components/SystemDialog.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
const rows = ref([]);
const total = shallowRef(0);
const loading = shallowRef(false);
const saving = shallowRef(false);
const formOpen = shallowRef(false);
const listError = shallowRef('');
const formError = shallowRef('');
const formTitle = shallowRef('新增执行器');
const query = reactive({ pageNum: 1, pageSize: 10 });
const form = reactive(createEmptyForm());
const hasRows = computed(() => rows.value.length > 0);
const addressTypeOptions = [
    { value: 0, label: '自动注册' },
    { value: 1, label: '手动录入' }
];
function createEmptyForm() {
    return { appname: '', name: '', addressType: 0, addressList: '', accessToken: '' };
}
function errorMessage(error, fallback) {
    return error instanceof Error ? error.message : fallback;
}
async function load() {
    loading.value = true;
    listError.value = '';
    try {
        const response = await listJobGroups(query);
        rows.value = response.rows || [];
        total.value = response.total || 0;
    }
    catch (error) {
        listError.value = errorMessage(error, '获取执行器失败');
    }
    finally {
        loading.value = false;
    }
}
async function handleSearch(body) {
    Object.keys(query).forEach((key) => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    Object.assign(query, body);
    query.pageNum = 1;
    await load();
}
async function handleReset() {
    Object.keys(query).forEach((key) => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    query.pageNum = 1;
    await load();
}
function openCreateForm() {
    Object.assign(form, createEmptyForm());
    formTitle.value = '新增执行器';
    formError.value = '';
    formOpen.value = true;
}
function openEditForm(row) {
    Object.assign(form, createEmptyForm(), row);
    formTitle.value = '编辑执行器';
    formError.value = '';
    formOpen.value = true;
}
function closeForm() {
    if (saving.value) {
        return;
    }
    formOpen.value = false;
    formError.value = '';
}
async function submitForm() {
    formError.value = '';
    if (!form.appname.trim() || !form.name.trim()) {
        formError.value = '请输入 AppName 和执行器名称';
        return;
    }
    saving.value = true;
    try {
        await saveJobGroup({ ...form });
        formOpen.value = false;
        await load();
    }
    catch (error) {
        formError.value = errorMessage(error, '保存执行器失败');
    }
    finally {
        saving.value = false;
    }
}
async function removeExecutor(row) {
    if (!await showNotice(`确认删除执行器“${row.name}”吗？`)) {
        return;
    }
    try {
        await deleteJobGroup(row.id || 0);
        await load();
    }
    catch (error) {
        listError.value = errorMessage(error, '删除执行器失败');
    }
}
onMounted(load);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "executor-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.job),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_1 = __VLS_0({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.job),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ reset: {} },
    { onReset: (__VLS_ctx.handleReset) });
const __VLS_6 = ({ search: {} },
    { onSearch: (__VLS_ctx.handleSearch) });
const { default: __VLS_7 } = __VLS_2.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const { actions: __VLS_8 } = __VLS_2.slots;
    const __VLS_9 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_10 = __VLS_asFunctionalComponent(__VLS_9, new __VLS_9({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_11 = __VLS_10({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_10));
    let __VLS_13;
    let __VLS_14;
    const __VLS_15 = ({ click: {} },
        { onClick: (__VLS_ctx.openCreateForm) });
    const { default: __VLS_16 } = __VLS_12.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_12;
}
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "executor-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "executor-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "appname",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "name",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "addressType",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "addressList",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "updateTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.id),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.id);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.appname);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.name);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.addressType === 0 ? '自动注册' : '手动录入');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.addressList || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.updateTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_17 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_18 = __VLS_asFunctionalComponent(__VLS_17, new __VLS_17({}));
    const __VLS_19 = __VLS_18({}, ...__VLS_functionalComponentArgsRest(__VLS_18));
    const { default: __VLS_21 } = __VLS_20.slots;
    const __VLS_22 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_24 = __VLS_23({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row);
                // @ts-ignore
                [openEditForm,];
            } });
    const { default: __VLS_29 } = __VLS_25.slots;
    var __VLS_25;
    const __VLS_30 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(__VLS_30, new __VLS_30({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_32 = __VLS_31({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_31));
    let __VLS_34;
    let __VLS_35;
    const __VLS_36 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.removeExecutor(row);
                // @ts-ignore
                [removeExecutor,];
            } });
    const { default: __VLS_37 } = __VLS_33.slots;
    var __VLS_33;
    var __VLS_20;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "executor-empty" },
    });
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "executor-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_38 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_39 = __VLS_38({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_38));
let __VLS_41;
let __VLS_42;
const __VLS_43 = ({ change: {} },
    { onChange: (__VLS_ctx.load) });
// @ts-ignore
[query, query, total, load,];
var __VLS_40;
/** @type {[typeof SystemDialog, typeof SystemDialog, ]} */ ;
// @ts-ignore
const __VLS_45 = __VLS_asFunctionalComponent(SystemDialog, new SystemDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.saving),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    eyebrow: "JOB EXECUTOR",
}));
const __VLS_46 = __VLS_45({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    loading: (__VLS_ctx.saving),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    eyebrow: "JOB EXECUTOR",
}, ...__VLS_functionalComponentArgsRest(__VLS_45));
let __VLS_48;
let __VLS_49;
const __VLS_50 = ({ close: {} },
    { onClose: (__VLS_ctx.closeForm) });
const __VLS_51 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.submitForm) });
const { default: __VLS_52 } = __VLS_47.slots;
// @ts-ignore
[saving, formOpen, formTitle, closeForm, submitForm,];
if (__VLS_ctx.formError) {
    // @ts-ignore
    [formError,];
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{ class: "system-dialog-error" },
    });
    (__VLS_ctx.formError);
    // @ts-ignore
    [formError,];
}
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-dialog-grid" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "appname",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
});
(__VLS_ctx.form.appname);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "name",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "64",
});
(__VLS_ctx.form.name);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "addressType",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_53 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    modelValue: (__VLS_ctx.form.addressType),
    clearable: (false),
    options: (__VLS_ctx.addressTypeOptions),
}));
const __VLS_54 = __VLS_53({
    modelValue: (__VLS_ctx.form.addressType),
    clearable: (false),
    options: (__VLS_ctx.addressTypeOptions),
}, ...__VLS_functionalComponentArgsRest(__VLS_53));
// @ts-ignore
[form, addressTypeOptions,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field" },
    'data-column-code': "accessToken",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.input)({
    maxlength: "50",
});
(__VLS_ctx.form.accessToken);
// @ts-ignore
[form,];
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "system-dialog-field system-dialog-field--full" },
    'data-column-code': "addressList",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
__VLS_asFunctionalElement(__VLS_elements.textarea)({
    value: (__VLS_ctx.form.addressList),
    placeholder: "多个地址使用逗号分隔",
    rows: "3",
});
// @ts-ignore
[form,];
var __VLS_47;
/** @type {__VLS_StyleScopedClasses['executor-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['executor-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['executor-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['executor-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['executor-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-error']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-grid']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field']} */ ;
/** @type {__VLS_StyleScopedClasses['system-dialog-field--full']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
