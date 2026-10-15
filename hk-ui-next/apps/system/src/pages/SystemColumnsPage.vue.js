/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted, reactive } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { getService, runtimeEnv } from '@hk/config/runtime';
import { COLUMN_DATA_TYPE_OPTIONS, showNotice } from '@hk/core';
import SystemColumnFormDialog from '../components/SystemColumnFormDialog.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import { useSystemColumns } from '../composables/useSystemColumns';
const service = getService('system');
const state = reactive(useSystemColumns());
const columnDataTypeLabels = new Map(COLUMN_DATA_TYPE_OPTIONS.map((option) => [option.value, option.label]));
function formatColumnDataType(dataType) {
    return columnDataTypeLabels.get(dataType) || dataType || '-';
}
function formatParentColumn(parentId) {
    if (!parentId || String(parentId) === '0') {
        return '顶层节点';
    }
    return state.columnOptions.find((column) => String(column.columnId) === String(parentId))?.columnName || parentId;
}
async function search() {
    state.query.pageNum = 1;
    await state.fetchColumns();
}
async function reset() {
    state.resetFilters();
    await state.fetchColumns();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除列“${name}”吗？`)) {
        return;
    }
    try {
        await state.removeColumn(id);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await Promise.all([
        state.loadOptions(),
        state.fetchColumns()
    ]);
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 列管理`),
    description: "维护可绑定到页面的数据列定义。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 列管理`),
    description: "维护可绑定到页面的数据列定义。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "catalog-page hk-page-content system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel catalog-filter-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading),
    query: (__VLS_ctx.state.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading),
    query: (__VLS_ctx.state.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ reset: {} },
    { onReset: (__VLS_ctx.reset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.search) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, state, state, reset, search,];
{
    const { moreActions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "column",
        embedded: true,
        filename: "列配置.xlsx",
        serviceName: "system",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "column",
        embedded: true,
        filename: "列配置.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ imported: {} },
        { onImported: (__VLS_ctx.state.fetchColumns) });
    // @ts-ignore
    [state, state, state,];
    var __VLS_17;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel catalog-results-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "catalog-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "catalog-table system-table--managed" },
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
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */ ;
// @ts-ignore
const __VLS_22 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_23 = __VLS_22({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_22));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.state.rows))) {
    // @ts-ignore
    [state,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.columnId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.columnCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.columnId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.columnName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatParentColumn(row.parentId));
    // @ts-ignore
    [formatParentColumn,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatColumnDataType(row.dataType));
    // @ts-ignore
    [formatColumnDataType,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dataSource || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.dataSourceParams || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.state.pageOptions.find((page) => String(page.pageId) === String(row.pageId))?.pageName || row.pageId || '-');
    // @ts-ignore
    [state,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.orderNum ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (row.status === '0' ? 'is-active' : 'is-inactive') },
        ...{ class: "catalog-status" },
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */ ;
    // @ts-ignore
    const __VLS_26 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_27 = __VLS_26({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_26));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{ class: "system-table-operation-cell" },
    });
    const __VLS_30 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_31 = __VLS_asFunctionalComponent(__VLS_30, new __VLS_30({}));
    const __VLS_32 = __VLS_31({}, ...__VLS_functionalComponentArgsRest(__VLS_31));
    const { default: __VLS_34 } = __VLS_33.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_35 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_36 = __VLS_35({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_35));
    let __VLS_38;
    let __VLS_39;
    const __VLS_40 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.state.openEditForm(row.columnId || '');
                // @ts-ignore
                [state,];
            } });
    const { default: __VLS_41 } = __VLS_37.slots;
    var __VLS_37;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_42 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_43 = __VLS_42({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_45;
    let __VLS_46;
    const __VLS_47 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.remove(row.columnId || '', row.columnName);
                // @ts-ignore
                [remove,];
            } });
    const { default: __VLS_48 } = __VLS_44.slots;
    var __VLS_44;
    var __VLS_33;
}
if (!__VLS_ctx.state.loading && !__VLS_ctx.state.hasRows) {
    // @ts-ignore
    [state, state,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "catalog-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_49 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}));
const __VLS_50 = __VLS_49({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_49));
let __VLS_52;
let __VLS_53;
const __VLS_54 = ({ change: {} },
    { onChange: (__VLS_ctx.state.fetchColumns) });
// @ts-ignore
[state, state, state, state,];
var __VLS_51;
/** @type {[typeof SystemColumnFormDialog, ]} */ ;
// @ts-ignore
const __VLS_56 = __VLS_asFunctionalComponent(SystemColumnFormDialog, new SystemColumnFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onLoadMorePages': {} },
    ...{ 'onLoadMoreColumns': {} },
    columns: (__VLS_ctx.state.columnOptions),
    columnsHasMore: (__VLS_ctx.state.columnOptionsHasMore),
    columnsLoadingMore: (__VLS_ctx.state.columnOptionsLoadingMore),
    enumDataSources: (__VLS_ctx.state.enumDataSources),
    loading: (__VLS_ctx.state.saving),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    pagesHasMore: (__VLS_ctx.state.pageOptionsHasMore),
    pagesLoadingMore: (__VLS_ctx.state.pageOptionsLoadingMore),
    title: (__VLS_ctx.state.formTitle),
}));
const __VLS_57 = __VLS_56({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onLoadMorePages': {} },
    ...{ 'onLoadMoreColumns': {} },
    columns: (__VLS_ctx.state.columnOptions),
    columnsHasMore: (__VLS_ctx.state.columnOptionsHasMore),
    columnsLoadingMore: (__VLS_ctx.state.columnOptionsLoadingMore),
    enumDataSources: (__VLS_ctx.state.enumDataSources),
    loading: (__VLS_ctx.state.saving),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    pagesHasMore: (__VLS_ctx.state.pageOptionsHasMore),
    pagesLoadingMore: (__VLS_ctx.state.pageOptionsLoadingMore),
    title: (__VLS_ctx.state.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_56));
let __VLS_59;
let __VLS_60;
const __VLS_61 = ({ close: {} },
    { onClose: (__VLS_ctx.state.closeForm) });
const __VLS_62 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.state.submitForm) });
const __VLS_63 = ({ loadMorePages: {} },
    { onLoadMorePages: (__VLS_ctx.state.loadMorePageOptions) });
const __VLS_64 = ({ loadMoreColumns: {} },
    { onLoadMoreColumns: (__VLS_ctx.state.loadMoreColumnOptions) });
// @ts-ignore
[state, state, state, state, state, state, state, state, state, state, state, state, state, state, state,];
var __VLS_58;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['catalog-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-page-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-cell']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
