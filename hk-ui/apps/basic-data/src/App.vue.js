/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/template-helpers.d.ts" />
/// <reference types="C:/Users/PC/AppData/Local/npm-cache/_npx/2db181330ea4b15b/node_modules/@vue/language-core/types/props-fallback.d.ts" />
import {SystemPromptHost} from '@hk/ui';
import {computed, provide, watch} from 'vue';
import {RouterView, useRoute} from 'vue-router';
import {getPermissionContext, usePagePermissions} from '@hk/core';
import {getCachedPermissionResource, getPermissionResource} from '@hk/core/permission';
import {findPermissionPage} from '../../system/src/composables/usePermissionNavigation';
import {
    SYSTEM_BUTTON_ACCESS_KEY,
    SYSTEM_PAGE_ACCESS_KEY,
    vSystemButtonAccess,
    vSystemColumnAccess,
    vSystemTableLayout,
    vSystemTableSort,
    vSystemTableTruncate
} from '../../shared/systemPageRuntime';

const route = useRoute();
const pagePermissions = usePagePermissions();
const buttonAccess = computed(() => ({
    buttonIds: pagePermissions.buttonIds.value,
    buttons: pagePermissions.buttons.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.unrestricted.value
}));
const pageAccess = computed(() => ({
    columns: pagePermissions.columns.value,
    columnCodes: pagePermissions.columnCodes.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.columnUnrestricted.value,
    showAssociationColumnsInTable: false,
    associationColumnCodes: []
}));
provide(SYSTEM_BUTTON_ACCESS_KEY, buttonAccess);
provide(SYSTEM_PAGE_ACCESS_KEY, pageAccess);
watch(() => route.fullPath, async () => {
    try {
        const resource = getCachedPermissionResource() || (await getPermissionResource()).data;
        const context = getPermissionContext();
        const currentSystem = resource.systems.filter(system => String(system.systemId) === String(context.systemId));
        const routeName = String(route.name || route.path.replace(/^\//, ''));
        const item = findPermissionPage({systems: currentSystem}, route.path, routeName)
            || findPermissionPage(resource, route.path, routeName);
        await pagePermissions.load(item ? {
            systemId: item.system.systemId,
            menuId: item.menu.menuId,
            pageId: item.page.pageId
        } : {});
    } catch {
        // 请求错误由公共请求层弹框提示，宿主清空旧页面的权限状态。
        await pagePermissions.load({});
    }
}, {immediate: true});

function handleTableSortChange(event) {
    const table = event.target instanceof HTMLTableElement ? event.target : null;
    const pageRoot = table?.closest('.basic-data-content');
    const searchButton = Array.from(pageRoot?.querySelectorAll('[data-button-name="查询"]') || []).find(button => !button.disabled && button.offsetParent !== null);
    searchButton?.click();
}

const __VLS_ctx = {};
let __VLS_components;
let __VLS_intrinsics;
let __VLS_directives;
void __VLS_ctx, __VLS_components, __VLS_intrinsics, __VLS_directives;
void {};
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */
;
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.div, __VLS_intrinsics.div)({
    ...{class: "basic-data-app system-main"},
});
/** @type {__VLS_StyleScopedClasses['basic-data-app']} */
;
/** @type {__VLS_StyleScopedClasses['system-main']} */
;
__VLS_asFunctionalElement1(__VLS_intrinsics.main, __VLS_intrinsics.main)({
    ...{onSystemTableSortChange: (handleTableSortChange)},
    ...{class: "basic-data-content system-content"},
});
__VLS_asFunctionalDirective(__VLS_directives.vSystemButtonAccess, {})(__VLS_nonNull(null), {
    ...__VLS_directiveBindingRestFields,
    value: (__VLS_unwrap(buttonAccess, {})),
}, __VLS_nonNull(null), __VLS_nonNull(null));
__VLS_asFunctionalDirective(__VLS_directives.vSystemColumnAccess, {})(__VLS_nonNull(null), {
    ...__VLS_directiveBindingRestFields,
    value: (__VLS_unwrap(pageAccess, {})),
}, __VLS_nonNull(null), __VLS_nonNull(null));
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableLayout, {})(__VLS_nonNull(null), {...__VLS_directiveBindingRestFields,}, __VLS_nonNull(null), __VLS_nonNull(null));
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableSort, {})(__VLS_nonNull(null), {...__VLS_directiveBindingRestFields,}, __VLS_nonNull(null), __VLS_nonNull(null));
__VLS_asFunctionalDirective(__VLS_directives.vSystemTableTruncate, {})(__VLS_nonNull(null), {...__VLS_directiveBindingRestFields,}, __VLS_nonNull(null), __VLS_nonNull(null));
/** @type {__VLS_StyleScopedClasses['basic-data-content']} */
;
/** @type {__VLS_StyleScopedClasses['system-content']} */
;
let __VLS_0;
/** @ts-ignore @type { | typeof __VLS_components.RouterView} */
RouterView;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent1(__VLS_0, new __VLS_0({
// @ts-ignore
}));
const __VLS_2 = __VLS_1({}, ...__VLS_functionalComponentArgsRest(__VLS_1));
let __VLS_5;
/** @ts-ignore @type { | typeof __VLS_components.SystemPromptHost} */
SystemPromptHost;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent1(__VLS_5, new __VLS_5({
// @ts-ignore
}));
const __VLS_7 = __VLS_6({}, ...__VLS_functionalComponentArgsRest(__VLS_6));
// @ts-ignore
[vSystemButtonAccess, buttonAccess, vSystemColumnAccess, pageAccess, vSystemTableLayout, vSystemTableSort, vSystemTableTruncate,];
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
