/// <reference types="C:/project/hk/hk-ui-next/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import { onMounted } from 'vue';
import { AppShell } from '@hk/ui/shell';
import { SystemRowActions } from '@hk/ui';
import { getService, runtimeEnv } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemModuleFormDialog from '../components/SystemModuleFormDialog.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemIcon from '../components/SystemIcon.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import { useSystemModules } from '../composables/useSystemModules';
const service = getService('system');
const state = useSystemModules();
async function handleSearch() {
    state.query.pageNum = 1;
    await state.fetchSystemModules();
}
async function handleReset() {
    state.resetFilters();
    await state.fetchSystemModules();
}
async function handleOpenCreate() {
    try {
        await state.openCreateForm();
    }
    catch (error) {
        console.error(error);
    }
}
async function handleOpenEdit(systemId) {
    try {
        await state.openEditForm(systemId);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleSubmit(payload) {
    try {
        await state.submitForm(payload);
    }
    catch (error) {
        console.error(error);
    }
}
async function handleDelete(row) {
    if (!await showNotice(`确认删除系统模块“${row.systemName}”吗？`)) {
        return;
    }
    try {
        await state.removeSystemModule(row.systemId || '');
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(state.fetchSystemModules);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['module-status']} */ ;
/** @type {__VLS_StyleScopedClasses['module-status']} */ ;
/** @type {__VLS_StyleScopedClasses['module-icon-cell']} */ ;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */ ;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 系统模块管理`),
    description: "维护平台系统模块、访问入口、展示顺序与资源授权范围。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 系统模块管理`),
    description: "维护平台系统模块、访问入口、展示顺序与资源授权范围。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const { default: __VLS_5 } = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "module-page system-standard-page" },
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
    loading: (__VLS_ctx.state.loading.value),
    query: (__VLS_ctx.state.query),
}));
const __VLS_7 = __VLS_6({
    ...{ 'onReset': {} },
    ...{ 'onSearch': {} },
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.state.loading.value),
    query: (__VLS_ctx.state.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({ reset: {} },
    { onReset: (__VLS_ctx.handleReset) });
const __VLS_12 = ({ search: {} },
    { onSearch: (__VLS_ctx.handleSearch) });
const { default: __VLS_13 } = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, state, state, handleReset, handleSearch,];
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
        { onClick: (__VLS_ctx.handleOpenCreate) });
    const { default: __VLS_21 } = __VLS_17.slots;
    // @ts-ignore
    [handleOpenCreate,];
    var __VLS_17;
}
{
    const { moreActions: __VLS_22 } = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */ ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.value.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "system",
        embedded: true,
        filename: "系统模块.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{ 'onImported': {} },
        hasRows: (__VLS_ctx.state.rows.value.length > 0),
        query: (__VLS_ctx.state.query),
        businessType: "system",
        embedded: true,
        filename: "系统模块.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({ imported: {} },
        { onImported: (__VLS_ctx.state.fetchSystemModules) });
    // @ts-ignore
    [state, state, state,];
    var __VLS_25;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{ class: "hk-panel system-standard-results-panel" },
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{ class: "module-table-wrap system-table-layout-wrap" },
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{ class: "module-table system-table--managed" },
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "systemId",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "systemCode",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "systemName",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "systemType",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "icon",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "path",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "orderNum",
});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    'data-column-code': "status",
});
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
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.state.rows.value))) {
    // @ts-ignore
    [state,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.systemId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.systemId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.systemCode);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.systemName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.systemType === '0' ? '系统管理' : '业务平台');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: "module-icon-cell" },
    });
    /** @type {[typeof SystemIcon, ]} */ ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (row.icon || row.systemCode),
    }));
    const __VLS_35 = __VLS_34({
        value: (row.icon || row.systemCode),
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.path || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.orderNum);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{ class: (row.status === '0' ? 'is-active' : 'is-inactive') },
        ...{ class: "module-status" },
    });
    (row.status === '0' ? '正常' : '停用');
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
                __VLS_ctx.handleOpenEdit(row.systemId || '');
                // @ts-ignore
                [handleOpenEdit,];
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
                __VLS_ctx.handleDelete(row);
                // @ts-ignore
                [handleDelete,];
            } });
    const { default: __VLS_60 } = __VLS_56.slots;
    var __VLS_56;
    var __VLS_45;
}
if (!__VLS_ctx.state.loading.value && !__VLS_ctx.state.hasRows.value) {
    // @ts-ignore
    [state, state,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{ class: "module-empty" },
    });
}
/** @type {[typeof SystemPagination, ]} */ ;
// @ts-ignore
const __VLS_61 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total.value),
}));
const __VLS_62 = __VLS_61({
    ...{ 'onChange': {} },
    pageNum: (__VLS_ctx.state.query.pageNum),
    pageSize: (__VLS_ctx.state.query.pageSize),
    total: (__VLS_ctx.state.total.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_61));
let __VLS_64;
let __VLS_65;
const __VLS_66 = ({ change: {} },
    { onChange: (__VLS_ctx.state.fetchSystemModules) });
// @ts-ignore
[state, state, state, state,];
var __VLS_63;
/** @type {[typeof SystemModuleFormDialog, ]} */ ;
// @ts-ignore
const __VLS_68 = __VLS_asFunctionalComponent(SystemModuleFormDialog, new SystemModuleFormDialog({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    checkedKeys: (__VLS_ctx.state.resourceCheckedKeys.value),
    errorMessage: (__VLS_ctx.state.formErrorMessage.value),
    loading: (__VLS_ctx.state.saving.value),
    menuOptions: (__VLS_ctx.state.menuOptions.value),
    modelValue: (__VLS_ctx.state.formModel.value),
    open: (__VLS_ctx.state.formOpen.value),
    title: (__VLS_ctx.state.formTitle.value),
}));
const __VLS_69 = __VLS_68({
    ...{ 'onClose': {} },
    ...{ 'onSubmit': {} },
    checkedKeys: (__VLS_ctx.state.resourceCheckedKeys.value),
    errorMessage: (__VLS_ctx.state.formErrorMessage.value),
    loading: (__VLS_ctx.state.saving.value),
    menuOptions: (__VLS_ctx.state.menuOptions.value),
    modelValue: (__VLS_ctx.state.formModel.value),
    open: (__VLS_ctx.state.formOpen.value),
    title: (__VLS_ctx.state.formTitle.value),
}, ...__VLS_functionalComponentArgsRest(__VLS_68));
let __VLS_71;
let __VLS_72;
const __VLS_73 = ({ close: {} },
    { onClose: (__VLS_ctx.state.closeForm) });
const __VLS_74 = ({ submit: {} },
    { onSubmit: (__VLS_ctx.handleSubmit) });
// @ts-ignore
[state, state, state, state, state, state, state, state, handleSubmit,];
var __VLS_70;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['module-page']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */ ;
/** @type {__VLS_StyleScopedClasses['module-table-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */ ;
/** @type {__VLS_StyleScopedClasses['module-table']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */ ;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */ ;
/** @type {__VLS_StyleScopedClasses['module-icon-cell']} */ ;
/** @type {__VLS_StyleScopedClasses['module-status']} */ ;
/** @type {__VLS_StyleScopedClasses['module-empty']} */ ;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
