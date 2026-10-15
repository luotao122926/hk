/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import { approvalPathProgress } from '../../utils/workflow-approval-path';
const props = defineProps();
const progress = computed(() => approvalPathProgress(props.path));
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__item--visited']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__status']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__item--current']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__status']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__title']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__state']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__item--current']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__state']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__item--visited']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__state']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__state']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-approval-path" },
    'aria-label': "审批路径",
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-approval-path__header" },
});
__VLS_asFunctionalElement(__VLS_elements.h2, __VLS_elements.h2)({});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-approval-path__legend" },
    'aria-label': "节点状态说明",
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "workflow-approval-path__legend-item workflow-approval-path__legend-item--visited" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "workflow-approval-path__legend-item workflow-approval-path__legend-item--current" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "workflow-approval-path__legend-item" },
});
if (props.path?.nodes.length) {
    __VLS_asFunctionalElement(__VLS_elements.ol, __VLS_elements.ol)({
        ...{ class: "workflow-approval-path__list" },
    });
    for (const [node] of __VLS_getVForSourceType((props.path.nodes))) {
        __VLS_asFunctionalElement(__VLS_elements.li, __VLS_elements.li)({
            key: (node.nodeId),
            ...{ class: "workflow-approval-path__item" },
            ...{ class: (`workflow-approval-path__item--${node.state.toLowerCase()}`) },
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-path__status" },
            'aria-hidden': "true",
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-path__content" },
        });
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-path__title" },
        });
        __VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
        (node.label);
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-path__type" },
        });
        (node.approvalType);
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-path__state" },
        });
        (__VLS_ctx.progress[node.nodeId]?.label);
        // @ts-ignore
        [progress,];
        __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
            ...{ class: "workflow-approval-path__people" },
        });
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{ class: "workflow-approval-path__people-label" },
        });
        if (node.participants.length) {
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{ class: "workflow-approval-path__people-value" },
            });
            (node.participants.join('、'));
        }
        else {
            __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                ...{ class: "workflow-approval-path__people-value workflow-approval-path__people-value--empty" },
            });
        }
    }
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-detail-empty" },
    });
}
/** @type {__VLS_StyleScopedClasses['workflow-approval-path']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item--visited']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item--current']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__legend-item']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__list']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__item']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__status']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__content']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__title']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__type']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__state']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people-label']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people-value']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people-value']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-approval-path__people-value--empty']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-detail-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};
