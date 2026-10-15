/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, inject, onMounted } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { getService, runtimeEnv } from '@hk/config/runtime';
import { formatDisplayTime, showNotice } from '@hk/core';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemOperlogDetailDialog from '../components/SystemOperlogDetailDialog.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemButton from '../components/SystemButton.vue';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemOperlogs } from '../composables/useSystemOperlogs';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => pageAccess?.value.columnCodes || []);
const { loading, cleaning, errorMessage, rows, total, query, hasRows, detailOpen, detailModel, fetchOperlogs, openDetail, cleanAllOperlogs, closeDetail, resetFilters } = useSystemOperlogs();
function businessTypeLabel(value) {
    const map = {
        '0': '其它',
        '1': '新增',
        '2': '修改',
        '3': '删除',
        '4': '授权',
        '5': '导出',
        '6': '导入',
        '7': '强退',
        '8': '生成代码',
        '9': '清空数据'
    };
    return map[String(value ?? '')] || String(value ?? '-');
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchOperlogs();
}
async function handleReset() {
    resetFilters();
    await fetchOperlogs();
}
async function handleClean() {
    if (!await showNotice('确认清空全部操作日志吗？')) {
        return;
    }
    try {
        await cleanAllOperlogs();
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchOperlogs);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['log-status']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 操作日志`),
    description: "操作日志支持查询、详情查看、清空与表格导出。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 操作日志`),
    description: "操作日志支持查询、详情查看、清空与表格导出。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "log-page system-standard-page" },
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
    { onReset: (__VLS_ctx.handleReset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.handleSearch) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const { moreActions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "operLog",
        embedded: true,
        filename: "操作日志.xlsx",
        serviceName: "system",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "operLog",
        embedded: true,
        filename: "操作日志.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ imported: {} },
        { onImported: (__VLS_ctx.fetchOperlogs) });
    // @ts-ignore
    [query, rows, fetchOperlogs,];
    var __VLS_17;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "log-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "log-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "title",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "businessType",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "method",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operatorType",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "requestMethod",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "deptName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operUrl",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operIp",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "errorMsg",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "operTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "costTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "createBy",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "createTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "updateBy",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "updateTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "remark",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.operId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.operId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.title || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.businessTypeLabel(row.businessType));
    // @ts-ignore
    [businessTypeLabel,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.method || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.operatorType ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.requestMethod || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.operName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.deptName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.operUrl || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.operIp || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (String(row.status ?? '1') === '0' ? 'is-active' : 'is-inactive') },
        ...{ class: "log-status" },
    });
    (String(row.status ?? '1') === '0' ? '正常' : '异常');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.errorMsg || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.operTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.costTime ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.createBy || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.createTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.updateBy || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.updateTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.remark || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_22 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(__VLS_22, new __VLS_22({}));
    const __VLS_24 = __VLS_23({}, ...__VLS_functionalComponentArgsRest(__VLS_23));
    const { default: __VLS_26 } = __VLS_25.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_27 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "详情",
        size: "compact",
        variant: "ghost",
    }));
    const __VLS_28 = __VLS_27({
        ...{ 'onClick': {} },
        dataButtonName: "详情",
        size: "compact",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_27));
    let __VLS_30;
    let __VLS_31;
    const __VLS_32 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.openDetail(row);
                // @ts-ignore
                [openDetail,];
            } });
    const { default: __VLS_33 } = __VLS_29.slots;
    var __VLS_29;
    var __VLS_25;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "log-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_34 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_35 = __VLS_34({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_34));
let __VLS_37;
let __VLS_38;
const __VLS_39 = ({ change: {} },
    { onChange: (__VLS_ctx.fetchOperlogs) });
// @ts-ignore
[query, query, fetchOperlogs, total,];
var __VLS_36;
/** @type {[typeof SystemOperlogDetailDialog, ]} */ ;
// @ts-ignore
const __VLS_41 = __VLS_asFunctionalComponent(SystemOperlogDetailDialog, new SystemOperlogDetailDialog({
    ...{ 'onClose': {} },
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    modelValue: (__VLS_ctx.detailModel),
    open: (__VLS_ctx.detailOpen),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
}));
const __VLS_42 = __VLS_41({
    ...{ 'onClose': {} },
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    modelValue: (__VLS_ctx.detailModel),
    open: (__VLS_ctx.detailOpen),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
}, ...__VLS_functionalComponentArgsRest(__VLS_41));
let __VLS_44;
let __VLS_45;
const __VLS_46 = ({ close: {} },
    { onClose: (__VLS_ctx.closeDetail) });
// @ts-ignore
[permittedColumnCodes, detailModel, detailOpen, pageAccess, closeDetail,];
var __VLS_43;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['log-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['log-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['log-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['log-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
