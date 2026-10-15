/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { SystemPromptHost } from '@hk/ui';
import { RouterView } from 'vue-router';
import { vSystemTableLayout, vSystemTableSort, vSystemTableTruncate } from '../../shared/systemPageRuntime';
function handleTableSortChange(event) {
    const table = event.target instanceof HTMLTableElement ? event.target : null;
    const pageRoot = table?.closest('.basic-data-content');
    const searchButton = Array.from(pageRoot?.querySelectorAll('[data-button-name="查询"]') || []).find(button => !button.disabled && button.offsetParent !== null);
    searchButton?.click();
}
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */ ;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "basic-data-app system-main" },
});
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{ onSystemTableSortChange: (__VLS_ctx.handleTableSortChange) },
    ...{ class: "basic-data-content system-content" },
});
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableLayout)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableSort)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableTruncate)(null, { ...__VLS_directiveBindingRestFields, }, null, null);
// @ts-ignore
[handleTableSortChange, vSystemTableLayout, vSystemTableSort, vSystemTableTruncate,];
const __VLS_0 = {}.RouterView;
/** @type {[typeof __VLS_components.RouterView, ]} */ ;
// @ts-ignore
RouterView;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({}));
const __VLS_2 = __VLS_1({}, ...__VLS_functionalComponentArgsRest(__VLS_1));
const __VLS_5 = {}.SystemPromptHost;
/** @type {[typeof __VLS_components.SystemPromptHost, ]} */ ;
// @ts-ignore
SystemPromptHost;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(__VLS_5, new __VLS_5({}));
const __VLS_7 = __VLS_6({}, ...__VLS_functionalComponentArgsRest(__VLS_6));
/** @type {__VLS_StyleScopedClasses['basic-data-app']} */ ;
/** @type {__VLS_StyleScopedClasses['system-main']} */ ;
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */ ;
/** @type {__VLS_StyleScopedClasses['system-content']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
