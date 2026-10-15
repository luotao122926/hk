/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted, reactive } from 'vue';
import SystemDynamicQueryBar from '../../../system/src/components/SystemDynamicQueryBar.vue';
import { runtimeEnv } from '@hk/config/runtime';
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue';
import WorkflowTaskTable from '../components/application/WorkflowTaskTable.vue';
import { useWorkflowTaskCenter } from '../composables/useWorkflowTaskCenter';
const taskCenter = reactive(useWorkflowTaskCenter());
onMounted(taskCenter.load);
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
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_0 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onSearch': {} },
    ...{ 'onReset': {} },
    query: (__VLS_ctx.taskCenter.query),
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
    loading: (__VLS_ctx.taskCenter.loading),
}));
const __VLS_1 = __VLS_0({
    ...{ 'onSearch': {} },
    ...{ 'onReset': {} },
    query: (__VLS_ctx.taskCenter.query),
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.workflow),
    loading: (__VLS_ctx.taskCenter.loading),
}, ...__VLS_functionalComponentArgsRest(__VLS_0));
let __VLS_3;
let __VLS_4;
const __VLS_5 = ({ search: {} },
    { onSearch: (__VLS_ctx.taskCenter.search) });
const __VLS_6 = ({ reset: {} },
    { onReset: (__VLS_ctx.taskCenter.reset) });
// @ts-ignore
[taskCenter, taskCenter, taskCenter, taskCenter, runtimeEnv,];
var __VLS_2;
/** @type {[typeof WorkflowTaskTable, ]} */ ;
// @ts-ignore
const __VLS_8 = __VLS_asFunctionalComponent(WorkflowTaskTable, new WorkflowTaskTable({
    ...{ 'onUpdate:pageNum': {} },
    ...{ 'onUpdate:pageSize': {} },
    ...{ 'onChangeTab': {} },
    ...{ 'onPageChange': {} },
    ...{ 'onOpenAction': {} },
    mode: (__VLS_ctx.taskCenter.activeTab),
    taskRows: (__VLS_ctx.taskCenter.taskRows),
    loading: (__VLS_ctx.taskCenter.loading),
    pageNum: (__VLS_ctx.taskCenter.query.pageNum),
    pageSize: (__VLS_ctx.taskCenter.query.pageSize),
    total: (__VLS_ctx.taskCenter.total),
}));
const __VLS_9 = __VLS_8({
    ...{ 'onUpdate:pageNum': {} },
    ...{ 'onUpdate:pageSize': {} },
    ...{ 'onChangeTab': {} },
    ...{ 'onPageChange': {} },
    ...{ 'onOpenAction': {} },
    mode: (__VLS_ctx.taskCenter.activeTab),
    taskRows: (__VLS_ctx.taskCenter.taskRows),
    loading: (__VLS_ctx.taskCenter.loading),
    pageNum: (__VLS_ctx.taskCenter.query.pageNum),
    pageSize: (__VLS_ctx.taskCenter.query.pageSize),
    total: (__VLS_ctx.taskCenter.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_8));
let __VLS_11;
let __VLS_12;
const __VLS_13 = ({ 'update:pageNum': {} },
    { 'onUpdate:pageNum': (...[$event]) => {
            __VLS_ctx.taskCenter.query.pageNum = $event;
            // @ts-ignore
            [taskCenter, taskCenter, taskCenter, taskCenter, taskCenter, taskCenter, taskCenter,];
        } });
const __VLS_14 = ({ 'update:pageSize': {} },
    { 'onUpdate:pageSize': (...[$event]) => {
            __VLS_ctx.taskCenter.query.pageSize = $event;
            // @ts-ignore
            [taskCenter,];
        } });
const __VLS_15 = ({ changeTab: {} },
    { onChangeTab: (__VLS_ctx.taskCenter.changeTab) });
const __VLS_16 = ({ pageChange: {} },
    { onPageChange: (__VLS_ctx.taskCenter.load) });
const __VLS_17 = ({ openAction: {} },
    { onOpenAction: (__VLS_ctx.taskCenter.openAction) });
// @ts-ignore
[taskCenter, taskCenter, taskCenter,];
var __VLS_10;
if (__VLS_ctx.taskCenter.actionTask) {
    // @ts-ignore
    [taskCenter,];
    /** @type {[typeof WorkflowTaskActionDialog, ]} */ ;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent(WorkflowTaskActionDialog, new WorkflowTaskActionDialog({
        ...{ 'onClose': {} },
        ...{ 'onSubmit': {} },
        task: (__VLS_ctx.taskCenter.actionTask),
        actions: (__VLS_ctx.taskCenter.availableActions),
        submitting: (__VLS_ctx.taskCenter.submitting),
    }));
    const __VLS_20 = __VLS_19({
        ...{ 'onClose': {} },
        ...{ 'onSubmit': {} },
        task: (__VLS_ctx.taskCenter.actionTask),
        actions: (__VLS_ctx.taskCenter.availableActions),
        submitting: (__VLS_ctx.taskCenter.submitting),
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    let __VLS_22;
    let __VLS_23;
    const __VLS_24 = ({ close: {} },
        { onClose: (__VLS_ctx.taskCenter.closeAction) });
    const __VLS_25 = ({ submit: {} },
        { onSubmit: (__VLS_ctx.taskCenter.submitAction) });
    // @ts-ignore
    [taskCenter, taskCenter, taskCenter, taskCenter, taskCenter,];
    var __VLS_21;
}
/** @type {__VLS_StyleScopedClasses['workflow-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
