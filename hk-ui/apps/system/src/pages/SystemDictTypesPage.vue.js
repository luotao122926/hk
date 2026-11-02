/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted} from 'vue';
import {useRouter} from 'vue-router';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {getService, runtimeEnv} from '@hk/config/runtime';
import {showNotice} from '@hk/core';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemDictTypeFormDialog from '../components/SystemDictTypeFormDialog.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import {useSystemDictTypes} from '../composables/useSystemDictTypes';

const service = getService('system');
const router = useRouter();
const {
    loading,
    saving,
    refreshing,
    errorMessage,
    rows,
    total,
    query,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    fetchDictTypes,
    openCreateForm,
    openEditForm,
    submitForm,
    removeDictType,
    refreshCache,
    closeForm,
    resetFilters
} = useSystemDictTypes();

function dictDataLocation(dictId) {
    return `/dicts/${dictId}/data`;
}

function openDictData(dictId) {
    void router.push(dictDataLocation(dictId));
}

async function handleSearch() {
    query.pageNum = 1;
    await fetchDictTypes();
}

async function handleReset() {
    resetFilters();
    await fetchDictTypes();
}

async function handleDelete(dictId) {
    if (!await showNotice(`确认删除字典类型 ${dictId} 吗？`)) {
        return;
    }
    try {
        await removeDictType(dictId);
    } catch (error) {
        console.error(error);
    }
}

async function handleRefreshCache() {
    try {
        await refreshCache();
    } catch (error) {
        console.error(error);
    }
}

onMounted(fetchDictTypes);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['dict-status']} */
;
/** @type {__VLS_StyleScopedClasses['dict-status']} */
;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */
;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 字典类型`),
    description: "字典类型管理已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、增删改、缓存刷新、导出以及进入数据项维护。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 字典类型`),
    description: "字典类型管理已经迁移到新的 system 子应用，当前支持查询、时间范围筛选、增删改、缓存刷新、导出以及进入数据项维护。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "dict-page system-standard-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_7 = __VLS_6({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReset)});
const __VLS_12 = ({search: {}},
    {onSearch: (__VLS_ctx.handleSearch)});
const {default: __VLS_13} = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const {actions: __VLS_14} = __VLS_8.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_16 = __VLS_15({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({click: {}},
        {onClick: (__VLS_ctx.openCreateForm)});
    const {default: __VLS_21} = __VLS_17.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_17;
}
{
    const {moreActions: __VLS_22} = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dictType",
        embedded: true,
        filename: "字典类型.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dictType",
        embedded: true,
        filename: "字典类型.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchDictTypes)});
    const {default: __VLS_29} = __VLS_25.slots;
    // @ts-ignore
    [query, rows, fetchDictTypes,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "重置",
        variant: "secondary",
    }));
    const __VLS_31 = __VLS_30({
        ...{'onClick': {}},
        dataButtonName: "重置",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({click: {}},
        {onClick: (__VLS_ctx.handleReset)});
    const {default: __VLS_36} = __VLS_32.slots;
    // @ts-ignore
    [handleReset,];
    var __VLS_32;
    var __VLS_25;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_37 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.refreshing),
        dataButtonName: "刷新缓存",
        variant: "query",
    }));
    const __VLS_38 = __VLS_37({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.refreshing),
        dataButtonName: "刷新缓存",
        variant: "query",
    }, ...__VLS_functionalComponentArgsRest(__VLS_37));
    let __VLS_40;
    let __VLS_41;
    const __VLS_42 = ({click: {}},
        {onClick: (__VLS_ctx.handleRefreshCache)});
    const {default: __VLS_43} = __VLS_39.slots;
    // @ts-ignore
    [refreshing, handleRefreshCache,];
    (__VLS_ctx.refreshing ? '刷新中...' : '刷新缓存');
    // @ts-ignore
    [refreshing,];
    var __VLS_39;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "dict-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "dict-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_44 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    fields: (['createBy', 'createTime', 'remark']),
    mode: "header",
}));
const __VLS_45 = __VLS_44({
    fields: (['createBy', 'createTime', 'remark']),
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_44));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.dictId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictType);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "dict-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_48 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        fields: (['createBy', 'createTime', 'remark']),
        row: (row),
        mode: "cells",
    }));
    const __VLS_49 = __VLS_48({
        fields: (['createBy', 'createTime', 'remark']),
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_48));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_52 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_53 = __VLS_asFunctionalComponent(__VLS_52, new __VLS_52({}));
    const __VLS_54 = __VLS_53({}, ...__VLS_functionalComponentArgsRest(__VLS_53));
    const {default: __VLS_56} = __VLS_55.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_58 = __VLS_57({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_60;
    let __VLS_61;
    const __VLS_62 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.dictId || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_63} = __VLS_59.slots;
    var __VLS_59;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_64 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_65 = __VLS_64({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_64));
    let __VLS_67;
    let __VLS_68;
    const __VLS_69 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.dictId || '');
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_70} = __VLS_66.slots;
    var __VLS_66;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_71 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_72 = __VLS_71({}, ...__VLS_functionalComponentArgsRest(__VLS_71));
    const {default: __VLS_74} = __VLS_73.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_75 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "数据项",
        variant: "ghost",
    }));
    const __VLS_76 = __VLS_75({
        ...{'onClick': {}},
        dataButtonName: "数据项",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_75));
    let __VLS_78;
    let __VLS_79;
    const __VLS_80 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openDictData(row.dictId || '');
                // @ts-ignore
                [openDictData,];
            }
        });
    const {default: __VLS_81} = __VLS_77.slots;
    var __VLS_77;
    var __VLS_73;
    var __VLS_55;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dict-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_82 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_83 = __VLS_82({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_82));
let __VLS_85;
let __VLS_86;
const __VLS_87 = ({change: {}},
    {onChange: (__VLS_ctx.fetchDictTypes)});
// @ts-ignore
[query, query, fetchDictTypes, total,];
var __VLS_84;
/** @type {[typeof SystemDictTypeFormDialog, ]} */
;
// @ts-ignore
const __VLS_89 = __VLS_asFunctionalComponent(SystemDictTypeFormDialog, new SystemDictTypeFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_90 = __VLS_89({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_89));
let __VLS_92;
let __VLS_93;
const __VLS_94 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_95 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, formTitle, closeForm, submitForm,];
var __VLS_91;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['dict-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['dict-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['dict-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['dict-status']} */
;
/** @type {__VLS_StyleScopedClasses['dict-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
