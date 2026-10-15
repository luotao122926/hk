/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { formatDisplayTime } from '@hk/core';
import { SystemButton } from '@hk/ui';
import SystemPagination from '../../../../system/src/components/SystemPagination.vue';
import { useWorkflowTableColumns } from '../../composables/useWorkflowTableColumns';
import { useWorkflowEnumOptions } from '../../composables/useWorkflowEnumOptions';
import { useWorkflowBusinessTypeOptions } from '../../composables/useWorkflowBusinessTypeOptions';
const { getLabel: getStatusLabel } = useWorkflowEnumOptions('WorkflowApplicationStatusEnum');
const { getLabel: getBusinessTypeLabel } = useWorkflowBusinessTypeOptions();
const props = defineProps();
const emit = defineEmits();
const { visibleColumns, pageAccess } = useWorkflowTableColumns([
    { code: 'nodeCode', label: '节点编码' }, { code: 'taskName', label: '当前节点' },
    { code: 'businessType', label: '业务类型' },
    { code: 'title', label: '申请标题' }, { code: 'applicantName', label: '申请人' },
    { code: 'status', label: '流程状态' }, { code: 'assignee', label: '办理人' },
    { code: 'startedAt', label: '开始时间' }, { code: 'completedAt', label: '完成时间' }
]);
function statusClass(status) {
    return {
        'workflow-badge--active': status === 'APPROVING',
        'workflow-badge--returned': status === 'RETURNED',
        'workflow-badge--approved': status === 'APPROVED',
        'workflow-badge--rejected': status === 'REJECTED'
    };
}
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-panel workflow-standard-results system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-tabs workflow-task-tabs" },
    role: "tablist",
    'aria-label': "任务类型",
});
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (...[$event]) => {
            __VLS_ctx.emit('changeTab', 'todo');
            // @ts-ignore
            [emit,];
        } },
    type: "button",
    role: "tab",
    'aria-selected': (__VLS_ctx.mode === 'todo'),
    ...{ class: ({ active: __VLS_ctx.mode === 'todo' }) },
});
// @ts-ignore
[mode, mode,];
__VLS_asFunctionalElement(__VLS_elements.button, __VLS_elements.button)({
    ...{ onClick: (...[$event]) => {
            __VLS_ctx.emit('changeTab', 'done');
            // @ts-ignore
            [emit,];
        } },
    type: "button",
    role: "tab",
    'aria-selected': (__VLS_ctx.mode === 'done'),
    ...{ class: ({ active: __VLS_ctx.mode === 'done' }) },
});
// @ts-ignore
[mode, mode,];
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
    for (const [row] of __VLS_getVForSourceType((props.taskRows))) {
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
            key: (row.taskId),
        });
        for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleColumns))) {
            (column.code);
            // @ts-ignore
            [visibleColumns,];
            if (column.code === 'nodeCode') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.nodeCode);
            }
            else if (column.code === 'taskName') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.taskName || row.nodeCode);
            }
            else if (column.code === 'businessType') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (__VLS_ctx.getBusinessTypeLabel(row.businessType));
                // @ts-ignore
                [getBusinessTypeLabel,];
            }
            else if (column.code === 'title') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
                (row.title);
            }
            else if (column.code === 'applicantName') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.applicantName || '-');
            }
            else if (column.code === 'status') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                    ...{ class: "workflow-badge" },
                    ...{ class: (__VLS_ctx.statusClass(row.status)) },
                });
                // @ts-ignore
                [statusClass,];
                (__VLS_ctx.getStatusLabel(row.status));
                // @ts-ignore
                [getStatusLabel,];
            }
            else if (column.code === 'assignee') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (row.assigneeName || '-');
            }
            else if (column.code === 'startedAt') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (__VLS_ctx.formatDisplayTime(row.startedAt) || '-');
                // @ts-ignore
                [formatDisplayTime,];
            }
            else if (column.code === 'completedAt') {
                __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
                (__VLS_ctx.formatDisplayTime(row.completedAt) || '-');
                // @ts-ignore
                [formatDisplayTime,];
            }
        }
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
            ...{ class: "workflow-table-actions" },
        });
        const __VLS_0 = {}.SystemButton;
        /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
        // @ts-ignore
        SystemButton;
        // @ts-ignore
        const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
            ...{ 'onClick': {} },
            variant: "ghost",
        }));
        const __VLS_2 = __VLS_1({
            ...{ 'onClick': {} },
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_1));
        let __VLS_4;
        let __VLS_5;
        const __VLS_6 = ({ click: {} },
            { onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.$router.push(`/workflow/applications/${row.applicationId}`);
                    // @ts-ignore
                    [$router,];
                } });
        const { default: __VLS_7 } = __VLS_3.slots;
        var __VLS_3;
        if (__VLS_ctx.mode === 'todo') {
            // @ts-ignore
            [mode,];
            const __VLS_8 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_9 = __VLS_asFunctionalComponent(__VLS_8, new __VLS_8({
                ...{ 'onClick': {} },
                dataButtonAccessManaged: true,
                variant: "primary",
            }));
            const __VLS_10 = __VLS_9({
                ...{ 'onClick': {} },
                dataButtonAccessManaged: true,
                variant: "primary",
            }, ...__VLS_functionalComponentArgsRest(__VLS_9));
            let __VLS_12;
            let __VLS_13;
            const __VLS_14 = ({ click: {} },
                { onClick: (...[$event]) => {
                        if (!(__VLS_ctx.pageAccess?.loaded))
                            return;
                        if (!(__VLS_ctx.mode === 'todo'))
                            return;
                        __VLS_ctx.emit('openAction', row);
                        // @ts-ignore
                        [emit,];
                    } });
            const { default: __VLS_15 } = __VLS_11.slots;
            var __VLS_11;
        }
    }
}
if (!__VLS_ctx.loading && __VLS_ctx.taskRows.length === 0) {
    // @ts-ignore
    [loading, taskRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-empty" },
    });
    (__VLS_ctx.mode === 'todo' ? '待办' : '已办');
    // @ts-ignore
    [mode,];
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_16 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onUpdate:pageNum': {} },
    ...{ 'onUpdate:pageSize': {} },
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_17 = __VLS_16({
    ...{ 'onUpdate:pageNum': {} },
    ...{ 'onUpdate:pageSize': {} },
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.pageNum),
    pageSize: (__VLS_ctx.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_16));
let __VLS_19;
let __VLS_20;
const __VLS_21 = ({ 'update:pageNum': {} },
    { 'onUpdate:pageNum': (...[$event]) => {
            __VLS_ctx.emit('update:page-num', $event);
            // @ts-ignore
            [emit, pageNum, pageSize, total,];
        } });
const __VLS_22 = ({ 'update:pageSize': {} },
    { 'onUpdate:pageSize': (...[$event]) => {
            __VLS_ctx.emit('update:page-size', $event);
            // @ts-ignore
            [emit,];
        } });
const __VLS_23 = ({ change: {} },
    { onChange: (...[$event]) => {
            __VLS_ctx.emit('page-change');
            // @ts-ignore
            [emit,];
        } });
var __VLS_18;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-standard-results']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-tabs']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-task-tabs']} */ ;
/** @type {__VLS_StyleScopedClasses['active']} */ ;
/** @type {__VLS_StyleScopedClasses['active']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-badge']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-table-actions']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
