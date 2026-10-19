/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, onMounted} from 'vue';
import {useRoute, useRouter} from 'vue-router';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {getPermissionContext, showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemDictDataFormDialog from '../components/SystemDictDataFormDialog.vue';
import {useSystemDictData} from '../composables/useSystemDictData';
import {permissionPageLocation, usePermissionNavigation} from '../composables/usePermissionNavigation';

const route = useRoute();
const router = useRouter();
const service = getService('system');
const dictId = String(route.params.dictId || '');
const {resource: permissionResource, load: loadPermissionNavigation} = usePermissionNavigation();
const {
    loading,
    saving,
    errorMessage,
    rows,
    total,
    typeOptions,
    query,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    initialize,
    fetchDictData,
    openCreateForm,
    openEditForm,
    submitForm,
    removeDictData,
    closeForm,
    resetFilters
} = useSystemDictData(dictId);
const currentSystemId = computed(() => String(getPermissionContext().systemId || ''));

function flattenPages(pages) {
    return pages.flatMap(page => [page, ...flattenPages(page.children || [])]);
}

const dictTypesLocation = computed(() => {
    const systems = permissionResource.value?.systems || [];
    const prioritizedSystems = currentSystemId.value
        ? [
            ...systems.filter((system) => String(system.systemId) === currentSystemId.value),
            ...systems.filter((system) => String(system.systemId) !== currentSystemId.value)
        ]
        : systems;
    for (const system of prioritizedSystems) {
        for (const menu of system.menus || []) {
            const page = flattenPages(menu.pages || []).find((item) => {
                const routeName = String(item.routeName || '').toLowerCase();
                const pageName = String(item.name || '');
                const pagePath = String(item.path || '').replace(/^\/+/, '');
                return routeName === 'dicts' || pageName === '字典管理' || pagePath === 'dicts';
            });
            if (page) {
                return permissionPageLocation({system, menu, page});
            }
        }
    }
    return '/dicts';
});

function listClassLabel(value) {
    return value || 'default';
}

function goBackToDictTypes() {
    void router.push(dictTypesLocation.value);
}

async function handleSearch() {
    query.pageNum = 1;
    await fetchDictData();
}

async function handleReset() {
    resetFilters();
    await fetchDictData();
}

async function handleDelete(dictCode) {
    if (!await showNotice(`确认删除字典数据 ${dictCode} 吗？`)) {
        return;
    }
    try {
        await removeDictData(dictCode);
    } catch (error) {
        console.error(error);
    }
}

onMounted(async () => {
    await loadPermissionNavigation();
    await initialize();
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['dict-data-status']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-status']} */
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
    title: (`${__VLS_ctx.service.title} / 字典数据`),
    description: "字典数据维护已经迁移到新的 system 子应用，可直接维护某个字典类型下的全部数据项，并支持导出当前列表。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 字典数据`),
    description: "字典数据维护已经迁移到新的 system 子应用，可直接维护某个字典类型下的全部数据项，并支持导出当前列表。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "system-standard-page dict-data-page"},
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
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "返回字典类型",
        variant: "ghost",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onClick': {}},
        dataButtonName: "返回字典类型",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({click: {}},
        {onClick: (__VLS_ctx.goBackToDictTypes)});
    const {default: __VLS_29} = __VLS_25.slots;
    // @ts-ignore
    [goBackToDictTypes,];
    var __VLS_25;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dictData",
        embedded: true,
        filename: "字典数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_31 = __VLS_30({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dictData",
        embedded: true,
        filename: "字典数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchDictData)});
    // @ts-ignore
    [query, rows, fetchDictData,];
    var __VLS_32;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "dict-data-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "dict-data-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    fields: (['createBy', 'createTime', 'remark']),
    mode: "header",
}));
const __VLS_38 = __VLS_37({
    fields: (['createBy', 'createTime', 'remark']),
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.dictCode),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictLabel);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictValue);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictType || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.cssClass || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dictSort ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.listClassLabel(row.listClass));
    // @ts-ignore
    [listClassLabel,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.isDefault === 'Y' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "dict-data-status"},
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        fields: (['createBy', 'createTime', 'remark']),
        row: (row),
        mode: "cells",
    }));
    const __VLS_42 = __VLS_41({
        fields: (['createBy', 'createTime', 'remark']),
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_45 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_46 = __VLS_asFunctionalComponent(__VLS_45, new __VLS_45({}));
    const __VLS_47 = __VLS_46({}, ...__VLS_functionalComponentArgsRest(__VLS_46));
    const {default: __VLS_49} = __VLS_48.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_50 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_51 = __VLS_50({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_50));
    let __VLS_53;
    let __VLS_54;
    const __VLS_55 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.dictCode || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_56} = __VLS_52.slots;
    var __VLS_52;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_58 = __VLS_57({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_60;
    let __VLS_61;
    const __VLS_62 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.dictCode || '');
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_63} = __VLS_59.slots;
    var __VLS_59;
    var __VLS_48;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dict-data-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_64 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_65 = __VLS_64({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_64));
let __VLS_67;
let __VLS_68;
const __VLS_69 = ({change: {}},
    {onChange: (__VLS_ctx.fetchDictData)});
// @ts-ignore
[query, query, fetchDictData, total,];
var __VLS_66;
/** @type {[typeof SystemDictDataFormDialog, ]} */
;
// @ts-ignore
const __VLS_71 = __VLS_asFunctionalComponent(SystemDictDataFormDialog, new SystemDictDataFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    typeOptions: (__VLS_ctx.typeOptions),
}));
const __VLS_72 = __VLS_71({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
    typeOptions: (__VLS_ctx.typeOptions),
}, ...__VLS_functionalComponentArgsRest(__VLS_71));
let __VLS_74;
let __VLS_75;
const __VLS_76 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_77 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, formTitle, typeOptions, closeForm, submitForm,];
var __VLS_73;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-status']} */
;
/** @type {__VLS_StyleScopedClasses['dict-data-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
