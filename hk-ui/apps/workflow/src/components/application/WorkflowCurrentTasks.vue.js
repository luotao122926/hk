/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {SystemButton} from '@hk/ui';

const __VLS_props = defineProps();
const __VLS_emit = defineEmits();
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
/** @type {__VLS_StyleScopedClasses['workflow-detail-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-detail-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-panel__header']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task__content']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task__content']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task__content']} */
;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "workflow-panel workflow-detail-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-panel__header"},
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
if (__VLS_ctx.tasks.length) {
    // @ts-ignore
    [tasks,];
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: "workflow-detail-count"},
    });
    (__VLS_ctx.tasks.length);
    // @ts-ignore
    [tasks,];
}
if (__VLS_ctx.tasks.length) {
    // @ts-ignore
    [tasks,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-current-tasks"},
    });
    for (const [task] of __VLS_getVForSourceType((__VLS_ctx.tasks))) {
        // @ts-ignore
        [tasks,];
        __VLS_asFunctionalElement(__VLS_elements.article, __VLS_elements.article)({
            key: (task.taskId),
            ...{class: "workflow-current-task"},
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "workflow-current-task__marker"},
            'aria-hidden': "true",
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{class: "workflow-current-task__content"},
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (task.nodeCode || '待处理节点');
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
        (task.assigneeName || (task.assignee ? '未知用户' : '候选人任务'));
        if (task.taskId === __VLS_ctx.actionableTaskId) {
            // @ts-ignore
            [actionableTaskId,];
            const __VLS_0 = {}.SystemButton;
            /** @type {[typeof __VLS_components.SystemButton, typeof __VLS_components.SystemButton, ]} */
            ;
            // @ts-ignore
            SystemButton;
            // @ts-ignore
            const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
                ...{'onClick': {}},
                dataButtonAccessManaged: true,
                variant: "primary",
                disabled: (__VLS_ctx.opening),
            }));
            const __VLS_2 = __VLS_1({
                ...{'onClick': {}},
                dataButtonAccessManaged: true,
                variant: "primary",
                disabled: (__VLS_ctx.opening),
            }, ...__VLS_functionalComponentArgsRest(__VLS_1));
            let __VLS_4;
            let __VLS_5;
            const __VLS_6 = ({click: {}},
                {
                    onClick: (...[$event]) => {
                        if (!(__VLS_ctx.tasks.length))
                            return;
                        if (!(task.taskId === __VLS_ctx.actionableTaskId))
                            return;
                        __VLS_ctx.$emit('handle', task.taskId);
                        // @ts-ignore
                        [opening, $emit,];
                    }
                });
            const {default: __VLS_7} = __VLS_3.slots;
            var __VLS_3;
        }
    }
} else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "workflow-detail-empty"},
    });
}
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-detail-panel']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-panel__header']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-detail-count']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-tasks']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task__marker']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-current-task__content']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-detail-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeEmits: {},
    __typeProps: {},
});
export default {};
