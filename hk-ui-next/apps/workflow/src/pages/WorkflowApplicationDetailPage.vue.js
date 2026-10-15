/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed, reactive, shallowRef, watch } from 'vue';
import { getWorkflowApplicationDetail, showError } from '@hk/core';
import { useRoute } from 'vue-router';
import WorkflowApplicationDataView from '../components/application/WorkflowApplicationDataView.vue';
import WorkflowApplicationSummary from '../components/application/WorkflowApplicationSummary.vue';
import WorkflowApprovalTimeline from '../components/application/WorkflowApprovalTimeline.vue';
import WorkflowApprovalPath from '../components/application/WorkflowApprovalPath.vue';
import WorkflowTaskActionDialog from '../components/application/WorkflowTaskActionDialog.vue';
import { isSupportedWorkflowTaskAction, useWorkflowTaskAction } from '../composables/useWorkflowTaskAction';
const route = useRoute();
const detail = shallowRef();
const loading = shallowRef(true);
const loadFailed = shallowRef(false);
let loadSequence = 0;
const taskAction = reactive(useWorkflowTaskAction(async () => {
    await load(String(route.params.applicationId || ''));
}));
const actionableTaskId = computed(() => detail.value?.availableActions.some(isSupportedWorkflowTaskAction)
    ? detail.value.actionableTaskId : undefined);
async function load(applicationId) {
    const sequence = ++loadSequence;
    if (!applicationId) {
        detail.value = undefined;
        loadFailed.value = false;
        loading.value = false;
        return;
    }
    detail.value = undefined;
    loadFailed.value = false;
    loading.value = true;
    try {
        const response = await getWorkflowApplicationDetail(applicationId);
        if (sequence === loadSequence) {
            detail.value = response.data;
        }
    }
    catch (cause) {
        if (sequence !== loadSequence) {
            return;
        }
        loadFailed.value = true;
        await showError(cause instanceof Error ? cause.message : '申请详情加载失败');
    }
    finally {
        if (sequence === loadSequence) {
            loading.value = false;
        }
    }
}
watch(() => String(route.params.applicationId || ''), applicationId => {
    taskAction.closeAction();
    void load(applicationId);
}, { immediate: true });
function handleTask(taskId) {
    if (!detail.value || actionableTaskId.value !== taskId) {
        return;
    }
    void taskAction.openAction({ applicationId: detail.value.applicationId, taskId, title: detail.value.title });
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page-header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page-header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-panel__header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton__heading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page-header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-page-header']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-page workflow-special-page workflow-application-detail" },
});
if (__VLS_ctx.loading) {
    // @ts-ignore
    [loading,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-detail-loading" },
        role: "status",
        'aria-label': "正在加载申请详情",
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "workflow-detail-sr-only" },
    });
    for (const [section] of __VLS_getVForSourceType((3))) {
        __VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
            key: (section),
            ...{ class: "workflow-detail-skeleton" },
            'aria-hidden': "true",
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-detail-skeleton__heading" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-detail-skeleton__line" },
        });
        if (section === 1) {
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{ class: "workflow-detail-skeleton__line workflow-detail-skeleton__line--short" },
            });
        }
    }
}
else if (__VLS_ctx.loadFailed) {
    // @ts-ignore
    [loadFailed,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-detail-state" },
        role: "status",
    });
}
else if (__VLS_ctx.detail) {
    // @ts-ignore
    [detail,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-panel workflow-detail-content" },
    });
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-detail-document" },
    });
    /** @type {[typeof WorkflowApplicationSummary, typeof WorkflowApplicationSummary, ]} */ ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(WorkflowApplicationSummary, new WorkflowApplicationSummary({
        detail: (__VLS_ctx.detail),
    }));
    const __VLS_1 = __VLS_0({
        detail: (__VLS_ctx.detail),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    const { default: __VLS_3 } = __VLS_2.slots;
    // @ts-ignore
    [detail,];
    /** @type {[typeof WorkflowApplicationDataView, ]} */ ;
    // @ts-ignore
    const __VLS_4 = __VLS_asFunctionalComponent(WorkflowApplicationDataView, new WorkflowApplicationDataView({
        detail: (__VLS_ctx.detail),
    }));
    const __VLS_5 = __VLS_4({
        detail: (__VLS_ctx.detail),
    }, ...__VLS_functionalComponentArgsRest(__VLS_4));
    // @ts-ignore
    [detail,];
    var __VLS_2;
    /** @type {[typeof WorkflowApprovalTimeline, ]} */ ;
    // @ts-ignore
    const __VLS_8 = __VLS_asFunctionalComponent(WorkflowApprovalTimeline, new WorkflowApprovalTimeline({
        ...{ 'onHandle': {} },
        timeline: (__VLS_ctx.detail.timeline),
        tasks: (__VLS_ctx.detail.currentTasks),
        actionableTaskId: (__VLS_ctx.actionableTaskId),
        opening: (__VLS_ctx.taskAction.opening),
    }));
    const __VLS_9 = __VLS_8({
        ...{ 'onHandle': {} },
        timeline: (__VLS_ctx.detail.timeline),
        tasks: (__VLS_ctx.detail.currentTasks),
        actionableTaskId: (__VLS_ctx.actionableTaskId),
        opening: (__VLS_ctx.taskAction.opening),
    }, ...__VLS_functionalComponentArgsRest(__VLS_8));
    let __VLS_11;
    let __VLS_12;
    const __VLS_13 = ({ handle: {} },
        { onHandle: (__VLS_ctx.handleTask) });
    // @ts-ignore
    [detail, detail, actionableTaskId, taskAction, handleTask,];
    var __VLS_10;
    /** @type {[typeof WorkflowApprovalPath, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(WorkflowApprovalPath, new WorkflowApprovalPath({
        path: (__VLS_ctx.detail.approvalPath),
    }));
    const __VLS_16 = __VLS_15({
        path: (__VLS_ctx.detail.approvalPath),
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    // @ts-ignore
    [detail,];
}
if (__VLS_ctx.taskAction.actionTask) {
    // @ts-ignore
    [taskAction,];
    /** @type {[typeof WorkflowTaskActionDialog, ]} */ ;
    // @ts-ignore
    const __VLS_19 = __VLS_asFunctionalComponent(WorkflowTaskActionDialog, new WorkflowTaskActionDialog({
        ...{ 'onClose': {} },
        ...{ 'onSubmit': {} },
        task: (__VLS_ctx.taskAction.actionTask),
        actions: (__VLS_ctx.taskAction.availableActions),
        submitting: (__VLS_ctx.taskAction.submitting),
    }));
    const __VLS_20 = __VLS_19({
        ...{ 'onClose': {} },
        ...{ 'onSubmit': {} },
        task: (__VLS_ctx.taskAction.actionTask),
        actions: (__VLS_ctx.taskAction.availableActions),
        submitting: (__VLS_ctx.taskAction.submitting),
    }, ...__VLS_functionalComponentArgsRest(__VLS_19));
    let __VLS_22;
    let __VLS_23;
    const __VLS_24 = ({ close: {} },
        { onClose: (__VLS_ctx.taskAction.closeAction) });
    const __VLS_25 = ({ submit: {} },
        { onSubmit: (__VLS_ctx.taskAction.submitAction) });
    // @ts-ignore
    [taskAction, taskAction, taskAction, taskAction, taskAction,];
    var __VLS_21;
}
/** @type {__VLS_StyleScopedClasses['workflow-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-special-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-detail']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-loading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-sr-only']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton__heading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton__line']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton__line']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-skeleton__line--short']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-state']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-content']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-document']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
