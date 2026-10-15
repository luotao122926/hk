/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { runtimeEnv } from '@hk/config/runtime';
import { computed, onMounted, reactive, ref, shallowRef } from 'vue';
import { formatDisplayTime, killJobLog, listJobLogs, showNotice } from '@hk/core';
import { SystemButton, SystemRowActions } from '@hk/ui';
import JobLogDetailDialog from '../components/JobLogDetailDialog.vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
const rows = ref([]);
const total = shallowRef(0);
const loading = shallowRef(false);
const error = shallowRef('');
const detailOpen = shallowRef(false);
const selectedLog = shallowRef(null);
const query = reactive({ pageNum: 1, pageSize: 10 });
const hasRows = computed(() => rows.value.length > 0);
function errorMessage(value, fallback) {
    return value instanceof Error ? value.message : fallback;
}
function resultLabel(code, pendingText) {
    if (code === 200) {
        return '成功';
    }
    return code > 0 ? '失败' : pendingText;
}
function resultClass(code) {
    if (code === 200) {
        return 'is-success';
    }
    return code > 0 ? 'is-failed' : 'is-pending';
}
async function load() {
    loading.value = true;
    error.value = '';
    try {
        const response = await listJobLogs(query);
        rows.value = response.rows || [];
        total.value = response.total || 0;
    }
    catch (loadError) {
        error.value = errorMessage(loadError, '获取运行日志失败');
    }
    finally {
        loading.value = false;
    }
}
async function handleSearch(body) {
    const start = String(body.filterTimeStart || '').trim();
    const end = String(body.filterTimeEnd || '').trim();
    Object.keys(query).forEach((key) => {
        if (key !== 'pageNum' && key !== 'pageSize') {
            delete query[key];
        }
    });
    Object.assign(query, body);
    query.filterTime = start && end ? `${start} 00:00:00 - ${end} 23:59:59` : '';
    delete query.filterTimeStart;
    delete query.filterTimeEnd;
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
async function kill(row) {
    if (!await showNotice('确认终止该运行日志吗？')) {
        return;
    }
    try {
        await killJobLog(row.id);
        await load();
    }
    catch (killError) {
        error.value = errorMessage(killError, '终止任务失败');
    }
}
function openDetail(row) {
    selectedLog.value = row;
    detailOpen.value = true;
}
function closeDetail() {
    detailOpen.value = false;
    selectedLog.value = null;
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
/** @type {__VLS_StyleScopedClasses['job-log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-status']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "job-log-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, ]} */ ;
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
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "job-log-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "job-log-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "id",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "jobId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "jobGroup",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "triggerTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "triggerCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "handleTime",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "handleCode",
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
    (row.jobId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.jobGroup);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.triggerTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (__VLS_ctx.resultClass(row.triggerCode)) },
        ...{ class: "job-log-status" },
    });
    // @ts-ignore
    [resultClass,];
    (__VLS_ctx.resultLabel(row.triggerCode, '未执行'));
    // @ts-ignore
    [resultLabel,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.formatDisplayTime(row.handleTime));
    // @ts-ignore
    [formatDisplayTime,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (__VLS_ctx.resultClass(row.handleCode)) },
        ...{ class: "job-log-status" },
    });
    // @ts-ignore
    [resultClass,];
    (__VLS_ctx.resultLabel(row.handleCode, '处理中'));
    // @ts-ignore
    [resultLabel,];
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_8 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({}));
    const __VLS_10 = __VLS_9({}, ...__VLS_functionalComponentArgsRest(__VLS_9));
    const { default: __VLS_12 } = __VLS_11.slots;
    const __VLS_13 = {}.SystemButton;
    /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
    // @ts-ignore
    SystemButton;
    // @ts-ignore
    const __VLS_14 = __VLS_asFunctionalComponent(__VLS_13, new __VLS_13({
        ...{ 'onClick': {} },
        dataButtonName: "详情",
        variant: "ghost",
    }));
    const __VLS_15 = __VLS_14({
        ...{ 'onClick': {} },
        dataButtonName: "详情",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_14));
    let __VLS_17;
    let __VLS_18;
    const __VLS_19 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.openDetail(row);
                // @ts-ignore
                [openDetail,];
            } });
    const { default: __VLS_20 } = __VLS_16.slots;
    var __VLS_16;
    if (row.handleCode === 0) {
        const __VLS_21 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_22 = __VLS_asFunctionalComponent(__VLS_21, new __VLS_21({
            ...{ 'onClick': {} },
            dataButtonName: "终止",
            variant: "danger",
        }));
        const __VLS_23 = __VLS_22({
            ...{ 'onClick': {} },
            dataButtonName: "终止",
            variant: "danger",
        }, ...__VLS_functionalComponentArgsRest(__VLS_22));
        let __VLS_25;
        let __VLS_26;
        const __VLS_27 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(row.handleCode === 0))
                        return;
                    __VLS_ctx.kill(row);
                    // @ts-ignore
                    [kill,];
                } });
        const { default: __VLS_28 } = __VLS_24.slots;
        var __VLS_24;
    }
    var __VLS_11;
}
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "job-log-empty" },
    });
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "job-log-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_30 = __VLS_29({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
let __VLS_32;
let __VLS_33;
const __VLS_34 = ({ change: {} },
    { onChange: (__VLS_ctx.load) });
// @ts-ignore
[query, query, total, load,];
var __VLS_31;
/** @type {[typeof JobLogDetailDialog, ]} */ ;
// @ts-ignore
const __VLS_36 = __VLS_asFunctionalComponent(JobLogDetailDialog, new JobLogDetailDialog({
    ...{ 'onClose': {} },
    log: (__VLS_ctx.selectedLog),
    open: (__VLS_ctx.detailOpen),
}));
const __VLS_37 = __VLS_36({
    ...{ 'onClose': {} },
    log: (__VLS_ctx.selectedLog),
    open: (__VLS_ctx.detailOpen),
}, ...__VLS_functionalComponentArgsRest(__VLS_36));
let __VLS_39;
let __VLS_40;
const __VLS_41 = ({ close: {} },
    { onClose: (__VLS_ctx.closeDetail) });
// @ts-ignore
[selectedLog, detailOpen, closeDetail,];
var __VLS_38;
/** @type {__VLS_StyleScopedClasses['job-log-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-status']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-empty']} */ ;
/** @type {__VLS_StyleScopedClasses['job-log-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
