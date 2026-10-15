/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import WorkflowStartCatalog from '../components/WorkflowStartCatalog.vue';
import { useWorkflowStart } from '../composables/useWorkflowStart';
import { useWorkflowTableColumns } from '../composables/useWorkflowTableColumns';
const { definitions, businessTypes, loading, openDefinition } = useWorkflowStart();
const { pageAccess, hasColumn } = useWorkflowTableColumns([
    { code: 'definitionName', label: '流程定义' },
    { code: 'businessType', label: '业务类型' },
    { code: 'versionNo', label: '流程版本' },
    { code: 'extensionService', label: '扩展服务' }
]);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "workflow-page workflow-special-page workflow-start-page" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "workflow-panel system-standard-results-panel workflow-start-surface" },
});
if (__VLS_ctx.pageAccess?.loaded) {
    // @ts-ignore
    [pageAccess,];
    /** @type {[typeof WorkflowStartCatalog, ]} */ ;
    // @ts-ignore
    const __VLS_0 = __VLS_asFunctionalComponent(WorkflowStartCatalog, new WorkflowStartCatalog({
        ...{ 'onOpen': {} },
        definitions: (__VLS_ctx.definitions),
        types: (__VLS_ctx.businessTypes),
        loading: (__VLS_ctx.loading),
        showBusinessType: (__VLS_ctx.hasColumn('businessType')),
        showDefinitionName: (__VLS_ctx.hasColumn('definitionName')),
    }));
    const __VLS_1 = __VLS_0({
        ...{ 'onOpen': {} },
        definitions: (__VLS_ctx.definitions),
        types: (__VLS_ctx.businessTypes),
        loading: (__VLS_ctx.loading),
        showBusinessType: (__VLS_ctx.hasColumn('businessType')),
        showDefinitionName: (__VLS_ctx.hasColumn('definitionName')),
    }, ...__VLS_functionalComponentArgsRest(__VLS_0));
    let __VLS_3;
    let __VLS_4;
    const __VLS_5 = ({ open: {} },
        { onOpen: (__VLS_ctx.openDefinition) });
    // @ts-ignore
    [definitions, businessTypes, loading, hasColumn, hasColumn, openDefinition,];
    var __VLS_2;
}
else {
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "workflow-empty" },
    });
}
/** @type {__VLS_StyleScopedClasses['workflow-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-special-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-start-page']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-start-surface']} */ ;
/** @type {__VLS_StyleScopedClasses['workflow-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
