/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, inject, onMounted } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { getService, runtimeEnv } from '@hk/config/runtime';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemFileOperationLogs } from '../composables/useSystemFileOperationLogs';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []));
const { loading, errorMessage, rows, total, query, fetchLogs, resetFilters } = useSystemFileOperationLogs();
function hasColumn(code) {
    return pageAccess?.value.unrestricted || permittedColumnCodes.value.has(code);
}
function statusLabel(value) {
    return String(value || '').toUpperCase() === 'SUCCESS' ? '成功' : String(value || '').toUpperCase() === 'FAILED' ? '失败' : value || '-';
}
function operationLabel(value) {
    const labels = { UPLOAD: '上传', DOWNLOAD: '下载', DELETE: '删除' };
    return labels[String(value || '').toUpperCase()] || value || '-';
}
function fileSize(value) {
    if (!value) {
        return '-';
    }
    if (value < 1024) {
        return `${value} B`;
    }
    if (value < 1024 * 1024) {
        return `${(value / 1024).toFixed(1)} KB`;
    }
    return `${(value / 1024 / 1024).toFixed(1)} MB`;
}
async function search() {
    query.pageNum = 1;
    await fetchLogs();
}
async function reset() {
    resetFilters();
    await fetchLogs();
}
onMounted(fetchLogs);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 上传文件日志`),
    description: "查询文件上传、下载及存储操作记录。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 上传文件日志`),
    description: "查询文件上传、下载及存储操作记录。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-standard-page log-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ reset: {} },
    { onReset: (__VLS_ctx.reset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.search) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, loading, query, reset, search,];
{
    const { moreActions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "fileLog",
        embedded: true,
        filename: "上传文件日志.xlsx",
        serviceName: "system",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "fileLog",
        embedded: true,
        filename: "上传文件日志.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ imported: {} },
        { onImported: (__VLS_ctx.fetchLogs) });
    // @ts-ignore
    [query, rows, fetchLogs,];
    var __VLS_17;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel log-results system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "log-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "log-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
if (__VLS_ctx.hasColumn('fileLogId')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "fileLogId",
    });
}
if (__VLS_ctx.hasColumn('businessType')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "businessType",
    });
}
if (__VLS_ctx.hasColumn('operationType')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "operationType",
    });
}
if (__VLS_ctx.hasColumn('status')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "status",
    });
}
if (__VLS_ctx.hasColumn('storageType')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "storageType",
    });
}
if (__VLS_ctx.hasColumn('fileName')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "fileName",
    });
}
if (__VLS_ctx.hasColumn('fileKey')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "fileKey",
    });
}
if (__VLS_ctx.hasColumn('fileSize')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "fileSize",
    });
}
if (__VLS_ctx.hasColumn('totalCount')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "totalCount",
    });
}
if (__VLS_ctx.hasColumn('successCount')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "successCount",
    });
}
if (__VLS_ctx.hasColumn('errorCount')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "errorCount",
    });
}
if (__VLS_ctx.hasColumn('operName')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "operName",
    });
}
if (__VLS_ctx.hasColumn('costTime')) {
    // @ts-ignore
    [hasColumn,];
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        'data-column-code': "costTime",
    });
}
/** @type {[typeof SystemAuditTableColumns, ]} */ ;
// @ts-ignore
const __VLS_22 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_23 = __VLS_22({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_22));
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.fileLogId),
    });
    if (__VLS_ctx.hasColumn('fileLogId')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.fileLogId);
    }
    if (__VLS_ctx.hasColumn('businessType')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.businessType || '-');
    }
    if (__VLS_ctx.hasColumn('operationType')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (__VLS_ctx.operationLabel(row.operationType));
        // @ts-ignore
        [operationLabel,];
    }
    if (__VLS_ctx.hasColumn('status')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (__VLS_ctx.statusLabel(row.status));
        // @ts-ignore
        [statusLabel,];
    }
    if (__VLS_ctx.hasColumn('storageType')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.storageType || '-');
    }
    if (__VLS_ctx.hasColumn('fileName')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.fileName || '-');
    }
    if (__VLS_ctx.hasColumn('fileKey')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.fileKey || '-');
    }
    if (__VLS_ctx.hasColumn('fileSize')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (__VLS_ctx.fileSize(row.fileSize));
        // @ts-ignore
        [fileSize,];
    }
    if (__VLS_ctx.hasColumn('totalCount')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.totalCount ?? '-');
    }
    if (__VLS_ctx.hasColumn('successCount')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.successCount ?? '-');
    }
    if (__VLS_ctx.hasColumn('errorCount')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.errorCount ?? '-');
    }
    if (__VLS_ctx.hasColumn('operName')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.operName || '-');
    }
    if (__VLS_ctx.hasColumn('costTime')) {
        // @ts-ignore
        [hasColumn,];
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        (row.costTime ?? 0);
    }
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
}
if (!__VLS_ctx.loading && !__VLS_ctx.rows.length) {
    // @ts-ignore
    [loading, rows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "log-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_30 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_31 = __VLS_30({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_30));
let __VLS_33;
let __VLS_34;
const __VLS_35 = ({ change: {} },
    { onChange: (__VLS_ctx.fetchLogs) });
// @ts-ignore
[query, query, fetchLogs, total,];
var __VLS_32;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['log-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['log-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['log-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['log-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['log-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
