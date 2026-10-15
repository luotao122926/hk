/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted, reactive } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { getService, runtimeEnv } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import SystemBtnFormDialog from '../components/SystemBtnFormDialog.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import { useSystemBtns } from '../composables/useSystemBtns';
const service = getService('system');
const state = reactive(useSystemBtns());
async function search() {
    state.query.pageNum = 1;
    await state.fetchBtns();
}
async function reset() {
    state.resetFilters();
    await state.fetchBtns();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除按钮“${name}”吗？`)) {
        return;
    }
    try {
        await state.removeBtn(id);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await Promise.all([
        state.loadOptions(),
        state.fetchBtns()
    ]);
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
    title: (`${__VLS_ctx.service.title} / 按钮管理`),
    description: "维护可绑定到页面的按钮定义。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 按钮管理`),
    description: "维护可绑定到页面的按钮定义。",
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
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading),
    query: (__VLS_ctx.state.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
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
[runtimeEnv, state, state, reset, search,];
{
    const { moreActions: __VLS_14 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "btn",
        embedded: true,
        filename: "按钮数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_16 = __VLS_15({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "btn",
        embedded: true,
        filename: "按钮数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({ imported: {} },
        { onImported: (__VLS_ctx.state.fetchBtns) });
    const { default: __VLS_21 } = __VLS_17.slots;
    // @ts-ignore
    [state, state, state,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_22 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "重置",
        variant: "ghost",
    }));
    const __VLS_23 = __VLS_22({
        ...{ 'onClick': {} },
        dataButtonName: "重置",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_22));
    let __VLS_25;
    let __VLS_26;
    const __VLS_27 = ({ click: {} },
        { onClick: (__VLS_ctx.reset) });
    const { default: __VLS_28 } = __VLS_24.slots;
    // @ts-ignore
    [reset,];
    var __VLS_24;
    var __VLS_17;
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
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */ ;
// @ts-ignore
const __VLS_29 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_30 = __VLS_29({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_29));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{ class: "system-table-operation-column" },
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.state.rows))) {
    // @ts-ignore
    [state,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.btnId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.btnName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.btnId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (__VLS_ctx.state.pageOptions.find((page) => String(page.pageId) === String(row.pageId))?.pageName || row.pageId || '-');
    // @ts-ignore
    [state,];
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
    const __VLS_33 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_34 = __VLS_33({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_33));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_37 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */ ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(__VLS_37, new __VLS_37({}));
    const __VLS_39 = __VLS_38({}, ...__VLS_functionalComponentArgsRest(__VLS_38));
    const { default: __VLS_41 } = __VLS_40.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_42 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_43 = __VLS_42({
        ...{ 'onClick': {} },
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_42));
    let __VLS_45;
    let __VLS_46;
    const __VLS_47 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.state.openEditForm(row.btnId || '');
                // @ts-ignore
                [state,];
            } });
    const { default: __VLS_48 } = __VLS_44.slots;
    var __VLS_44;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */ ;
    // @ts-ignore
    const __VLS_49 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_50 = __VLS_49({
        ...{ 'onClick': {} },
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_49));
    let __VLS_52;
    let __VLS_53;
    const __VLS_54 = ({ click: {} },
        { onClick: (...[$event]) => {
                __VLS_ctx.remove(row.btnId || '', row.btnName);
                // @ts-ignore
                [remove,];
            } });
    const { default: __VLS_55 } = __VLS_51.slots;
    var __VLS_51;
    var __VLS_40;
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
const __VLS_56 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}));
const __VLS_57 = __VLS_56({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_56));
let __VLS_59;
let __VLS_60;
const __VLS_61 = ({ change: {} },
    { onChange: (__VLS_ctx.state.fetchBtns) });
// @ts-ignore
[state, state, state, state,];
var __VLS_58;
/** @type {[typeof SystemBtnFormDialog, ]} */ ;
// @ts-ignore
const __VLS_63 = __VLS_asFunctionalComponent(SystemBtnFormDialog, new SystemBtnFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onLoadMorePages': {} },
    loading: (__VLS_ctx.state.saving),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    pagesHasMore: (__VLS_ctx.state.pageOptionsHasMore),
    pagesLoadingMore: (__VLS_ctx.state.pageOptionsLoadingMore),
    title: (__VLS_ctx.state.formTitle),
}));
const __VLS_64 = __VLS_63({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    ...{ 'onLoadMorePages': {} },
    loading: (__VLS_ctx.state.saving),
    modelValue: (__VLS_ctx.state.formModel),
    open: (__VLS_ctx.state.formOpen),
    pages: (__VLS_ctx.state.pageOptions),
    pagesHasMore: (__VLS_ctx.state.pageOptionsHasMore),
    pagesLoadingMore: (__VLS_ctx.state.pageOptionsLoadingMore),
    title: (__VLS_ctx.state.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_63));
let __VLS_66;
let __VLS_67;
const __VLS_68 = ({ close: {} },
    { onClose: (__VLS_ctx.state.closeForm) });
const __VLS_69 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.state.submitForm) });
const __VLS_70 = ({ loadMorePages: {} },
    { onLoadMorePages: (__VLS_ctx.state.loadMorePageOptions) });
// @ts-ignore
[state, state, state, state, state, state, state, state, state, state,];
var __VLS_65;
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
