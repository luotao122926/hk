/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import { formatDisplayTime } from '@hk/core';
import { useWorkflowEnumOptions } from '../../composables/useWorkflowEnumOptions';
const props = defineProps();
const { getLabel: getStatusLabel } = useWorkflowEnumOptions('WorkflowApplicationStatusEnum');
const statusLabel = computed(() => getStatusLabel(props.detail.status));
const statusClass = computed(() => ({ APPROVING: 'active', RETURNED: 'returned', APPROVED: 'approved', REJECTED: 'rejected' })[props.detail.status]);
const submittedAt = computed(() => props.detail.submittedAt
    || props.detail.timeline.find(item => item.action === 'SUBMIT')?.occurredAt);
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
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__field']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__field']} */ ;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-application-summary" },
    'aria-label': "申请信息",
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{ class: "workflow-application-summary__header" },
});
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "workflow-application-summary__avatar" },
    'aria-hidden': "true",
});
(__VLS_ctx.detail.applicantName?.slice(0, 1) || '申');
// @ts-ignore
[detail,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-application-summary__title-row" },
});
__VLS_asFunctionalElement(__VLS_elements.h1, __VLS_elements.h1)({
    ...{ class: "workflow-application-summary__title" },
});
(__VLS_ctx.detail.applicantName || '未知申请人');
(__VLS_ctx.detail.title);
// @ts-ignore
[detail, detail,];
__VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
    ...{ class: "workflow-badge" },
    ...{ class: (`workflow-badge--${__VLS_ctx.statusClass}`) },
});
// @ts-ignore
[statusClass,];
(__VLS_ctx.statusLabel);
// @ts-ignore
[statusLabel,];
__VLS_asFunctionalElement(__VLS_elements.dl, __VLS_elements.dl)({
    ...{ class: "workflow-application-summary__fields" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-application-summary__field" },
});
__VLS_asFunctionalElement(__VLS_elements.dt, __VLS_elements.dt)({});
__VLS_asFunctionalElement(__VLS_elements.dd, __VLS_elements.dd)({});
(__VLS_ctx.formatDisplayTime(__VLS_ctx.submittedAt) || '-');
// @ts-ignore
[formatDisplayTime, submittedAt,];
var __VLS_0 = {};
/** @type {__VLS_StyleScopedClasses['workflow-application-summary']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__header']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__avatar']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__title-row']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__title']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-badge']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__fields']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-application-summary__field']} */ ;
// @ts-ignore
var __VLS_1 = __VLS_0;
const __VLS_base = (await import('vue')).defineComponent({
    __typeProps: {},
});
const __VLS_export = {};
export default {};
