/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, onMounted, provide} from 'vue';
import {usePagePermissions} from '@hk/core';
import {resolvePageComponent} from '../../../shared/pageComponentRegistry';
import {
    SYSTEM_BUTTON_ACCESS_KEY,
    SYSTEM_PAGE_ACCESS_KEY,
    vSystemButtonAccess,
    vSystemColumnAccess,
    vSystemTableLayout,
    vSystemTableSort,
    vSystemTableTruncate
} from '../../../shared/systemPageRuntime';
import '../../../shared/system-ui.css';

const props = defineProps();
const pageComponent = computed(() => resolvePageComponent(props.page));
const pageComponentKey = computed(() => `${String(props.page.pageId)}:${String(props.page.routeName || '')}`);
const pagePermissions = usePagePermissions({
    systemId: props.systemId,
    menuId: props.menuId,
    pageId: props.page.pageId
});
const unrestricted = pagePermissions.unrestricted;
const buttonAccess = computed(() => ({
    buttonIds: pagePermissions.buttonIds.value,
    buttons: pagePermissions.buttons.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: unrestricted.value
}));
const columnAccess = computed(() => ({
    columns: pagePermissions.columns.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.columnUnrestricted.value,
    showAssociationColumnsInTable: false,
    associationColumnCodes: []
}));
provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess);
provide(SYSTEM_PAGE_ACCESS_KEY, computed(() => ({
    columns: pagePermissions.columns.value,
    columnCodes: pagePermissions.columnCodes.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.columnUnrestricted.value,
    showAssociationColumnsInTable: false,
    associationColumnCodes: []
})));
onMounted(() => {
    void pagePermissions.load();
});

function handleTableSortChange(event) {
    const table = event.target instanceof HTMLTableElement ? event.target : null;
    const pageRoot = table?.closest('.platform-page-content__view');
    const searchButtons = Array.from(pageRoot?.querySelectorAll('[data-button-name="查询"]') || []).filter(button => !button.disabled && button.offsetParent !== null && button.getAttribute('aria-hidden') !== 'true');
    const precedingButtons = table
        ? searchButtons.filter(button => Boolean(button.compareDocumentPosition(table) & Node.DOCUMENT_POSITION_FOLLOWING))
        : searchButtons;
    (precedingButtons.at(-1) || searchButtons[0])?.click();
}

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
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['hk-page']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['hk-page']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['hk-shell']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['hk-shell']} */
;
if (__VLS_ctx.pageComponent) {
    // @ts-ignore
    [pageComponent,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{onSystemTableSortChange: (__VLS_ctx.handleTableSortChange)},
        ...{class: "platform-page-content__view system-content"},
    });
    __VLS_asFunctionalDirective(__VLS_directives.vSystemButtonAccess)(null, {
        ...__VLS_directiveBindingRestFields,
        value: (__VLS_ctx.buttonAccess)
    }, null, null);
    __VLS_asFunctionalDirective(__VLS_directives.vSystemColumnAccess)(null, {
        ...__VLS_directiveBindingRestFields,
        value: (__VLS_ctx.columnAccess)
    }, null, null);
    __VLS_asFunctionalDirective(__VLS_directives.vSystemTableLayout)(null, {...__VLS_directiveBindingRestFields,}, null, null);
    __VLS_asFunctionalDirective(__VLS_directives.vSystemTableSort)(null, {...__VLS_directiveBindingRestFields,}, null, null);
    __VLS_asFunctionalDirective(__VLS_directives.vSystemTableTruncate)(null, {...__VLS_directiveBindingRestFields,}, null, null);
    // @ts-ignore
    [handleTableSortChange, vSystemButtonAccess, buttonAccess, vSystemColumnAccess, columnAccess, vSystemTableLayout, vSystemTableSort, vSystemTableTruncate,];
    const __VLS_0 = ((__VLS_ctx.pageComponent));
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        key: (__VLS_ctx.pageComponentKey),
        embedded: true,
    }));
    const __VLS_2 = __VLS_1({
        key: (__VLS_ctx.pageComponentKey),
        embedded: true,
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    // @ts-ignore
    [pageComponent, pageComponentKey,];
} else {
    __VLS_asFunctionalElement(__VLS_elements.p, __VLS_elements.p)({
        ...{class: "platform-page-content__empty"},
    });
}
/** @type {__VLS_StyleScopedClasses['platform-page-content__view']} */
;
/** @type {__VLS_StyleScopedClasses['system-content']} */
;
/** @type {__VLS_StyleScopedClasses['platform-page-content__empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({
    __typeProps: {},
});
export default {};
