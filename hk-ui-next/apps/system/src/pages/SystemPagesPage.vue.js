/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted, reactive } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { showNotice } from '@hk/core';
import { getService, runtimeEnv } from '@hk/config/runtime';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemPageFormDialog from '../components/SystemPageFormDialog.vue';
import SystemPageCopyDialog from '../components/SystemPageCopyDialog.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemIcon from '../components/SystemIcon.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import SystemButton from '../components/SystemButton.vue';
import { useSystemPages } from '../composables/useSystemPages';
const service = getService('system');
const state = reactive(useSystemPages());
async function search() {
    state.query.pageNum = 1;
    await state.fetchPages();
}
async function reset() {
    state.resetFilters();
    await state.fetchPages();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除页面“${name}”吗？`)) {
        return;
    }
    try {
        await state.removePage(id);
    }
    catch (error) {
        console.error(error);
    }
}
async function copy(payload) {
    try {
        await state.submitCopy(payload);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await state.loadSystemOptions();
    await state.fetchPages();
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 页面管理`),
    description: "维护页面路由，并通过菜单绑定页面归属。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 页面管理`),
    description: "维护页面路由，并通过菜单绑定页面归属。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "catalog-page system-standard-page" },
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-filter-panel" },
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */ ;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    contextValues: ({ systemId: __VLS_ctx.state.query.systemId }),
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading),
    query: (__VLS_ctx.state.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    contextValues: ({ systemId: __VLS_ctx.state.query.systemId }),
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading),
    query: (__VLS_ctx.state.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ reset: {} },
    { onReset: (__VLS_ctx.reset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.search) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, state, state, state, reset, search,];
{
    const { actions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onClick': {} },
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ click: {} },
        { onClick: (__VLS_ctx.state.openCreateForm) });
    const { default: __VLS_21 } = __VLS_17.slots;
    // @ts-ignore
    [state,];
    var __VLS_17;
}
{
    const { moreActions: __VLS_22 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "page",
        embedded: true,
        filename: "页面数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "page",
        embedded: true,
        filename: "页面数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({ imported: {} },
        { onImported: (__VLS_ctx.state.fetchPages) });
    // @ts-ignore
    [state, state, state,];
    var __VLS_25;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "catalog-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "catalog-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "systemId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "menuId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "parentId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */ ;
// @ts-ignore
const __VLS_30 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_31 = __VLS_30({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_30));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.state.rows))) {
    // @ts-ignore
    [state,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.pageId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.pageName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.pageId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.systemId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.menuId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.parentId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.path);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.component || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.query || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.routeName || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (String(row.isFrame) === '0' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (String(row.isCache) === '0' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.visible === '0' ? '显示' : '隐藏');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    /** @type {[typeof SystemIcon, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (row.icon || 'page'),
    }));
    const __VLS_35 = __VLS_34({
        value: (row.icon || 'page'),
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.orderNum ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (row.status === '0' ? 'is-active' : 'is-inactive') },
        ...{ class: "catalog-status" },
    });
    (row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */ ;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_39 = __VLS_38({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_38));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_42 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_43 = __VLS_asFunctionalComponent(__VLS_42, new __VLS_42({}));
    const __VLS_44 = __VLS_43({}, ...__VLS_functionalComponentArgsRest(__VLS_43));
    const { default: __VLS_46 } = __VLS_45.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_47 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_48 = __VLS_47({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_47));
    let __VLS_50;
    let __VLS_51;
    const __VLS_52 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.state.openEditForm(row.pageId || '');
                // @ts-ignore
                [state,];
            } });
    const { default: __VLS_53 } = __VLS_49.slots;
    var __VLS_49;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_54 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_55 = __VLS_54({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_54));
    let __VLS_57;
    let __VLS_58;
    const __VLS_59 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.remove(row.pageId || '', row.pageName);
                // @ts-ignore
                [remove,];
            } });
    const { default: __VLS_60 } = __VLS_56.slots;
    var __VLS_56;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */ ;
    // @ts-ignore
    const __VLS_61 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_62 = __VLS_61({}, ...__VLS_functionalComponentArgsRest(__VLS_61));
    const { default: __VLS_64 } = __VLS_63.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_65 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "复制",
        variant: "ghost",
    }));
    const __VLS_66 = __VLS_65({
        ...{ 'onClick': {} },
        dataButtonName: "复制",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_65));
    let __VLS_68;
    let __VLS_69;
    const __VLS_70 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.state.openCopyForm(row);
                // @ts-ignore
                [state,];
            } });
    const { default: __VLS_71 } = __VLS_67.slots;
    var __VLS_67;
    var __VLS_63;
    var __VLS_45;
}
if (!__VLS_ctx.state.loading && !__VLS_ctx.state.hasRows) {
    // @ts-ignore
    [state, state,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "catalog-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_72 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}));
const __VLS_73 = __VLS_72({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_72));
let __VLS_75;
let __VLS_76;
const __VLS_77 = ({ change: {} },
    { onChange: (__VLS_ctx.state.fetchPages) });
// @ts-ignore
[state, state, state, state,];
var __VLS_74;
/** @type {[typeof SystemPageFormDialog, ]} */ ;
// @ts-ignore
const __VLS_79 = __VLS_asFunctionalComponent(SystemPageFormDialog, new SystemPageFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onMenuChange': {} },
    loading: (__VLS_ctx.state.saving),
    menus: (__VLS_ctx.state.menuOptions),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    systems: (__VLS_ctx.state.systems),
    title: (__VLS_ctx.state.formTitle),
}));
const __VLS_80 = __VLS_79({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onMenuChange': {} },
    loading: (__VLS_ctx.state.saving),
    menus: (__VLS_ctx.state.menuOptions),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    systems: (__VLS_ctx.state.systems),
    title: (__VLS_ctx.state.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_79));
let __VLS_82;
let __VLS_83;
const __VLS_84 = ({ close: {} },
    { onClose: (__VLS_ctx.state.closeForm) });
const __VLS_85 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.state.submitForm) });
const __VLS_86 = ({ menuChange: {} },
    { onMenuChange: (__VLS_ctx.state.changeFormMenu) });
// @ts-ignore
[state, state, state, state, state, state, state, state, state, state,];
var __VLS_81;
/** @type {[typeof SystemPageCopyDialog, ]} */ ;
// @ts-ignore
const __VLS_88 = __VLS_asFunctionalComponent(SystemPageCopyDialog, new SystemPageCopyDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onSystemChange': {} },
    errorMessage: (__VLS_ctx.state.copyErrorMessage),
    loading: (__VLS_ctx.state.copySaving),
    menus: (__VLS_ctx.state.copyMenuOptions),
    open: (__VLS_ctx.state.copyOpen),
    pageName: (__VLS_ctx.state.copySource?.pageName || ''),
    sourceSystemId: (__VLS_ctx.state.copySourceSystemId),
    systems: (__VLS_ctx.state.systems),
}));
const __VLS_89 = __VLS_88({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onSystemChange': {} },
    errorMessage: (__VLS_ctx.state.copyErrorMessage),
    loading: (__VLS_ctx.state.copySaving),
    menus: (__VLS_ctx.state.copyMenuOptions),
    open: (__VLS_ctx.state.copyOpen),
    pageName: (__VLS_ctx.state.copySource?.pageName || ''),
    sourceSystemId: (__VLS_ctx.state.copySourceSystemId),
    systems: (__VLS_ctx.state.systems),
}, ...__VLS_functionalComponentArgsRest(__VLS_88));
let __VLS_91;
let __VLS_92;
const __VLS_93 = ({ close: {} },
    { onClose: (__VLS_ctx.state.closeCopyForm) });
const __VLS_94 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.copy) });
const __VLS_95 = ({ systemChange: {} },
    { onSystemChange: (__VLS_ctx.state.changeCopySystem) });
// @ts-ignore
[state, state, state, state, state, state, state, state, state, copy,];
var __VLS_90;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['catalog-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-status']} */ ;
/** @type {__VLS_StyleScopedClasses['catalog-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
