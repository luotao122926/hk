import { onMounted, ref } from 'vue';
import { formatDisplayTime, listWorkflowOutbox, retryWorkflowOutbox, showError } from '@hk/core';
import { SystemButton } from '@hk/ui';
import SystemPagination from '../../../system/src/components/SystemPagination.vue';
import SystemSelectField from '../../../system/src/components/SystemSelectField.vue';
import { useWorkflowTableColumns } from '../composables/useWorkflowTableColumns';
import { useWorkflowEnumOptions } from '../composables/useWorkflowEnumOptions';
const { options: statusOptions, getLabel: getStatusLabel } = useWorkflowEnumOptions('WorkflowOutboxStatus');
const rows = ref([]);
const status = ref('');
const pageNum = ref(1);
const pageSize = ref(10);
const total = ref(0);
const { visibleColumns, pageAccess } = useWorkflowTableColumns([
    { code: 'eventType', label: '事件类型' },
    { code: 'seq', label: '事件序号' }, { code: 'eventVersion', label: '事件版本' },
    { code: 'targetService', label: '目标服务' }, { code: 'status', label: '投递状态' },
    { code: 'retryCount', label: '重试次数' }, { code: 'lastError', label: '最近错误' },
    { code: 'deliveredAt', label: '投递完成时间' }, { code: 'createTime', label: '创建时间' }
]);
async function load() {
    try {
        const response = await listWorkflowOutbox({ status: status.value, pageNum: pageNum.value, pageSize: pageSize.value });
        rows.value = response.rows || [];
        total.value = response.total || 0;
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '事件加载失败');
    }
}
async function retry(row) {
    try {
        await retryWorkflowOutbox(row.id);
        await load();
    }
    catch (cause) {
        await showError(cause instanceof Error ? cause.message : '事件重投失败');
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
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{ class: "workflow-page-header" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({});
__VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({});
__VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-toolbar workflow-standard-filter system-standard-filter-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.label, __VLS_elements.label)({
    ...{ class: "workflow-filter-field" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
/** @type {[typeof SystemSelectField, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemSelectField, new SystemSelectField({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.status),
    options: (__VLS_ctx.statusOptions),
    placeholder: "全部状态",
}));
const __VLS_1 = __VLS_0({
    ...{ 'onChange': {} },
    modelValue: (__VLS_ctx.status),
    options: (__VLS_ctx.statusOptions),
    placeholder: "全部状态",
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ change: {} },
    { onChange: (...[$event]) => {
            __VLS_ctx.pageNum = 1;
            __VLS_ctx.load();
            // @ts-ignore
            [status, statusOptions, pageNum, load,];
        } });
var __VLS_2;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-standard-actions" },
});
const __VLS_7 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent(__VLS_7, new __VLS_7({
    ...{ 'onClick': {} },
    variant: "query",
}));
const __VLS_9 = __VLS_8({
    ...{ 'onClick': {} },
    variant: "query",
}, ...__VLS_functionalComponentArgsRest(__VLS_8));
let __VLS_11;
let __VLS_12;
const __VLS_13 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.pageNum = 1;
            __VLS_ctx.load();
            // @ts-ignore
            [pageNum, load,];
        } });
const { default: __VLS_14 } = __VLS_10.slots;
var __VLS_10;
const __VLS_15 = {}.SystemButton;
/** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
// @ts-ignore
SystemButton;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(__VLS_15, new __VLS_15({
    ...{ 'onClick': {} },
    variant: "ghost",
}));
const __VLS_17 = __VLS_16({
    ...{ 'onClick': {} },
    variant: "ghost",
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_19;
let __VLS_20;
const __VLS_21 = ({ click: {} },
    { onClick: (...[$event]) => {
            __VLS_ctx.status = '';
            __VLS_ctx.pageNum = 1;
            __VLS_ctx.load();
            // @ts-ignore
            [status, pageNum, load,];
        } });
const { default: __VLS_22 } = __VLS_18.slots;
var __VLS_18;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-panel workflow-standard-results system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-table-wrap" },
});
if (__VLS_ctx.pageAccess?.loaded) {
    // @ts-ignore
    [pageAccess,];
    __VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
        ...{ class: "workflow-table" },
    });
    __VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
    for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleColumns))) {
        // @ts-ignore
        [visibleColumns,];
        __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
            key: (column.code),
            'data-column-code': (column.code),
        });
        (column.label);
    }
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
        for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleColumns))) {
            (column.code);
            // @ts-ignore
            [visibleColumns,];
            if (column.code === 'eventType') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.eventType);
            }
            else if (column.code === 'seq') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.seq);
            }
            else if (column.code === 'eventVersion') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.eventVersion);
            }
            else if (column.code === 'targetService') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.targetService);
            }
            else if (column.code === 'status') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                    ...{ class: "workflow-badge" },
                });
                (__VLS_ctx.getStatusLabel(row.status));
                // @ts-ignore
                [getStatusLabel,];
            }
            else if (column.code === 'retryCount') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.retryCount);
            }
            else if (column.code === 'lastError') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.lastError || '-');
            }
            else if (column.code === 'deliveredAt') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (__VLS_ctx.formatDisplayTime(row.deliveredAt) || '-');
                // @ts-ignore
                [formatDisplayTime,];
            }
            else if (column.code === 'createTime') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (__VLS_ctx.formatDisplayTime(row.createTime) || '-');
                // @ts-ignore
                [formatDisplayTime,];
            }
        }
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
            ...{ class: "workflow-table-actions" },
        });
        if (row.status !== 'COMPLETED') {
            const __VLS_23 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_24 = __VLS_asFunctionalComponent(__VLS_23, new __VLS_23({
                ...{ 'onClick': {} },
                variant: "danger",
            }));
            const __VLS_25 = __VLS_24({
                ...{ 'onClick': {} },
                variant: "danger",
            }, ...__VLS_functionalComponentArgsRest(__VLS_24));
            let __VLS_27;
            let __VLS_28;
            const __VLS_29 = ({ click: {} },
                { onClick: (...[$event]) => {
                        if (!(__VLS_ctx.pageAccess?.loaded))
                            return;
                        if (!(row.status !== 'COMPLETED'))
                            return;
                        __VLS_ctx.retry(row);
                        // @ts-ignore
                        [retry,];
                    } });
            const { default: __VLS_30 } = __VLS_26.slots;
            var __VLS_26;
        }
    }
}
if (__VLS_ctx.rows.length === 0) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_31 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_32 = __VLS_31({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_31));
let __VLS_34;
let __VLS_35;
const __VLS_36 = ({ change: {} },
    { onChange: (__VLS_ctx.load) });
// @ts-ignore
[pageNum, load, pageSize, total,];
var __VLS_33;
/** @type {__VLS_StyleScopedClasses['workflow-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page-header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-toolbar']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-filter']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-filter-field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-badge']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
