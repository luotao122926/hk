/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {computed, provide, watch} from 'vue';
import {RouterLink, RouterView, useRoute} from 'vue-router';
import {
    getCachedPermissionResource,
    getPermissionContext,
    getPermissionResource,
    setPermissionContext,
    usePagePermissions
} from '@hk/core';
import {
    SYSTEM_BUTTON_ACCESS_KEY,
    SYSTEM_PAGE_ACCESS_KEY,
    vSystemButtonAccess,
    vSystemColumnAccess,
    vSystemTableLayout,
    vSystemTableSort,
    vSystemTableTruncate
} from '../../../shared/systemPageRuntime';

const route = useRoute();

function normalize(value) {
    return String(value || '').trim().replace(/^\/+|\/+$/g, '').toLowerCase();
}

function pageMatchesRoute(page, routePath) {
    const routeValue = normalize(routePath);
    const routeTail = routeValue.split('/').filter(Boolean).at(-1) || '';
    const identifiers = [page.routeName, page.path, page.component]
        .map(normalize)
        .filter(Boolean);
    return identifiers.some(identifier => identifier === routeValue
        || identifier.endsWith(`/${routeValue}`)
        || (routeTail && (identifier === routeTail || identifier.endsWith(`-${routeTail}`))));
}

function findPageContext(resource, routePath) {
    if (!resource) {
        return null;
    }
    const visitPages = (pages, system, menu) => {
        for (const page of pages) {
            if (pageMatchesRoute(page, routePath)) {
                return {systemId: system.systemId, menuId: menu.menuId, pageId: page.pageId};
            }
            const nested = visitPages(page.children || [], system, menu);
            if (nested) {
                return nested;
            }
        }
        return null;
    };
    const visitMenus = (menus, system) => {
        for (const menu of menus) {
            const match = visitPages(menu.pages || [], system, menu);
            if (match) {
                return match;
            }
            const nested = visitMenus(menu.children || [], system);
            if (nested) {
                return nested;
            }
        }
        return null;
    };
    for (const system of resource.systems || []) {
        const match = visitMenus(system.menus || [], system);
        if (match) {
            return match;
        }
    }
    return null;
}

const pagePermissions = usePagePermissions(getPermissionContext());
const buttonAccess = computed(() => ({
    buttonIds: pagePermissions.buttonIds.value,
    buttons: pagePermissions.buttons.value,
    loaded: pagePermissions.loaded.value,
    unrestricted: pagePermissions.unrestricted.value
}));
const columnAccess = computed(() => ({
    columns: pagePermissions.columns.value,
    columnCodes: pagePermissions.columnCodes.value,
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

async function loadPagePermissions() {
    try {
        const resource = getCachedPermissionResource() || (await getPermissionResource()).data;
        const context = findPageContext(resource, route.path);
        if (context) {
            setPermissionContext(context);
            await pagePermissions.load(context);
            return;
        }
    } catch {
        // 页面请求本身负责展示错误；权限上下文加载失败时保留空权限状态。
    }
    await pagePermissions.load({});
}

watch(() => route.path, () => void loadPagePermissions(), {immediate: true});
const navigation = [
    {to: '/tasks', label: '任务中心'},
    {to: '/applications', label: '我的申请'},
    {to: '/notifications', label: '通知'},
    {to: '/business-types', label: '流程定义'},
    {to: '/processes', label: '流程设计'},
    {to: '/outbox', label: '事件投递'}
];
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "workflow-app"},
});
__VLS_asFunctionalElement(__VLS_elements.header, __VLS_elements.header)({
    ...{class: "workflow-topbar"},
});
__VLS_asFunctionalElement(__VLS_elements.a, __VLS_elements.a)({
    ...{class: "workflow-brand"},
    href: "/hk",
});
__VLS_asFunctionalElement(__VLS_elements.strong, __VLS_elements.strong)({});
__VLS_asFunctionalElement(__VLS_elements.nav, __VLS_elements.nav)({
    'aria-label': "工作流导航",
});
for (const [item] of __VLS_getVForSourceType((__VLS_ctx.navigation))) {
    // @ts-ignore
    [navigation,];
    const __VLS_0 = {}.RouterLink;
    /** @type {[typeof __VLS_components.RouterLink, typeof __VLS_components.RouterLink, ]} */
    ;
    // @ts-ignore
    RouterLink;
    // @ts-ignore
    const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
        key: (item.to),
        to: (item.to),
    }));
    const __VLS_2 = __VLS_1({
        key: (item.to),
        to: (item.to),
    }, ...__VLS_functionalComponentArgsRest(__VLS_1));
    const {default: __VLS_4} = __VLS_3.slots;
    (item.label);
    var __VLS_3;
}
__VLS_asFunctionalElement(__VLS_elements.main, __VLS_elements.main)({
    ...{class: "workflow-main system-content"},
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
[vSystemButtonAccess, buttonAccess, vSystemColumnAccess, columnAccess, vSystemTableLayout, vSystemTableSort, vSystemTableTruncate,];
const __VLS_5 = {}.RouterView;
/** @type {[typeof __VLS_components.RouterView, ]} */
;
// @ts-ignore
RouterView;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(__VLS_5, new __VLS_5({}));
const __VLS_7 = __VLS_6({}, ...__VLS_functionalComponentArgsRest(__VLS_6));
/** @type {__VLS_StyleScopedClasses['workflow-app']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-topbar']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-brand']} */
;
/** @type {__VLS_StyleScopedClasses['workflow-main']} */
;
/** @type {__VLS_StyleScopedClasses['system-content']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
