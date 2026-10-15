/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { computed } from 'vue';
import { getWorkflowBusinessView } from '../../utils/workflow-view-registry';
import WorkflowDataDetail from './WorkflowDataDetail.vue';
const props = defineProps();
const custom = computed(() => getWorkflowBusinessView(props.detail.detailPageCode)?.detail);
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
if (__VLS_ctx.custom) {
    // @ts-ignore
    [custom,];
    const __VLS_0 = ((__VLS_ctx.custom));
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        detail: (__VLS_ctx.detail),
    }));
    const __VLS_2 = __VLS_1({
        detail: (__VLS_ctx.detail),
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    var __VLS_4 = {};
    // @ts-ignore
    [custom, detail,];
    var __VLS_3;
}
else {
    /** @type {[typeof WorkflowDataDetail, ]} */ ;
    // @ts-ignore
    const __VLS_6 = __VLS_asFunctionalComponent(WorkflowDataDetail, new WorkflowDataDetail({
        fields: (__VLS_ctx.detail.fields),
        permissions: (__VLS_ctx.detail.fieldPermissions),
    }));
    const __VLS_7 = __VLS_6({
        fields: (__VLS_ctx.detail.fields),
        permissions: (__VLS_ctx.detail.fieldPermissions),
    }, ...__VLS_functionalComponentArgsRest(__VLS_6));
    var __VLS_9 = {};
    // @ts-ignore
    [detail, detail,];
    var __VLS_8;
}
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};
