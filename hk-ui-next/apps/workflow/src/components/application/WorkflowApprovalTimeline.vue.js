import { computed } from 'vue';
import { formatDisplayTime } from '@hk/core';
import { SystemButton } from '@hk/ui';
const props = withDefaults(defineProps(), { tasks: () => [] });
const __VLS_emit = defineEmits();
const chronologicalTimeline = computed(() => [...props.timeline].sort((left, right) => left.occurredAt.localeCompare(right.occurredAt)));
function actionLabel(action) {
    const labels = {
        SUBMIT: '提交申请',
        APPROVE: '审批通过',
        REJECT: '审批拒绝',
        REJECT_END: '拒绝并结束',
        RETURN: '退回修改',
        CANCEL: '撤回申请',
        DELEGATE: '转交处理',
        TRANSFER: '已转审',
        RESOLVE_DELEGATION: '委派完成',
        RETURN_TO_STARTER: '退回发起人',
        RETURN_TO_NODE: '退回指定节点',
        REJECT_RETURN: '拒绝并退回',
        ADD_SIGN: '加签'
    };
    return labels[action] || action;
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_defaults = { tasks: () => [] };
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
/** @type {__VLS_StyleScopedClasses['workflow-approval-event']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__heading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__heading']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-approval-section" },
    'aria-label': "审批流程",
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({
    ...{ class: "workflow-approval-section__title" },
});
if (__VLS_ctx.timeline.length || __VLS_ctx.tasks.length) {
    // @ts-ignore
    [timeline, tasks,];
    __VLS_asFunctionalElement(__VLS_elements.ol, __VLS_elements.ol)({
        ...{ class: "workflow-approval-timeline" },
    });
    for (const [item, index] of __VLS_getVForSourceType((__VLS_ctx.chronologicalTimeline))) {
        // @ts-ignore
        [chronologicalTimeline,];
        __VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({
            key: (`${item.taskId || item.action}-${index}`),
            ...{ class: "workflow-approval-event" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__marker workflow-approval-event__marker--completed" },
            'aria-hidden': "true",
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__body" },
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__heading" },
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (item.action === 'SUBMIT' ? '发起人' : '审批人');
        (__VLS_ctx.actionLabel(item.action));
        // @ts-ignore
        [actionLabel,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__meta" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__person" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__avatar" },
            'aria-hidden': "true",
        });
        ((item.operatorName || '系统').slice(0, 1));
        (item.operatorName || '系统');
        __VLS_asFunctionalElement(__VLS_elements.time, __VLS_elements.time)({});
        (__VLS_ctx.formatDisplayTime(item.occurredAt) || '-');
        // @ts-ignore
        [formatDisplayTime,];
        if (item.comment) {
            __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
                ...{ class: "workflow-approval-event__comment" },
            });
            (item.comment);
        }
    }
    for (const [task] of __VLS_getVForSourceType((__VLS_ctx.tasks))) {
        // @ts-ignore
        [tasks,];
        __VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({
            key: (task.taskId),
            ...{ class: "workflow-approval-event workflow-approval-event--pending" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__marker" },
            'aria-hidden': "true",
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__body" },
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__heading" },
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-event__meta" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__person" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-event__avatar" },
            'aria-hidden': "true",
        });
        ((task.assigneeName || '待').slice(0, 1));
        (task.assigneeName || (task.assignee ? '未知用户' : '候选人任务'));
        if (task.taskId === __VLS_ctx.actionableTaskId) {
            // @ts-ignore
            [actionableTaskId,];
            const __VLS_0 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */ ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
                ...{ 'onClick': {} },
                dataButtonAccessManaged: true,
                variant: "primary",
                disabled: (__VLS_ctx.opening),
            }));
            const __VLS_2 = __VLS_1({
                ...{ 'onClick': {} },
                dataButtonAccessManaged: true,
                variant: "primary",
                disabled: (__VLS_ctx.opening),
            }, ...__VLS_functionalComponentArgsRest(__VLS_1));
            let __VLS_4;
            let __VLS_5;
            const __VLS_6 = ({ click: {} },
                { onClick: (...[$event]) => {
                        if (!(__VLS_ctx.timeline.length || __VLS_ctx.tasks.length))
                            return;
                        if (!(task.taskId === __VLS_ctx.actionableTaskId))
                            return;
                        __VLS_ctx.$emit('handle', task.taskId);
                        // @ts-ignore
                        [opening, $emit,];
                    } });
            const { default: __VLS_7 } = __VLS_3.slots;
            var __VLS_3;
        }
    }
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-detail-empty" },
    });
}
/** @type {__VLS_StyleScopedClasses['workflow-approval-section']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-section__title']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-timeline']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__marker']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__marker--completed']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__body']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__heading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__person']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__avatar']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__comment']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event--pending']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__marker']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__body']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__heading']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__meta']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__person']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-event__avatar']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
    props: {},
});
export default {};
