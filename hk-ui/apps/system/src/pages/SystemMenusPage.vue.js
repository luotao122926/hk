/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted} from 'vue';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemMenuFormDialog from '../components/SystemMenuFormDialog.vue';
import SystemMenuCopyDialog from '../components/SystemMenuCopyDialog.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemIcon from '../components/SystemIcon.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import {useSystemMenus} from '../composables/useSystemMenus';

const service = getService('system');
const {
    loading,
    saving,
    copySaving,
    errorMessage,
    query,
    total,
    viewRows,
    hasRows,
    formOpen,
    copyOpen,
    copyErrorMessage,
    copySource,
    copySourceSystemId,
    formTitle,
    formModel,
    parentOptions,
    pageOptions,
    pageCheckedKeys,
    systems,
    loadOptions,
    fetchMenus,
    openCreateForm,
    openEditForm,
    submitForm,
    removeMenu,
    openCopyForm,
    submitCopy,
    closeCopyForm,
    closeForm,
    resetFilters
} = useSystemMenus();

async function handleSearch() {
    if (query.pageNum === 1) {
        await fetchMenus();
        return;
    }
    query.pageNum = 1;
}

async function handleReset() {
    const wasFirstPage = query.pageNum === 1;
    resetFilters();
    if (wasFirstPage) {
        await fetchMenus();
    }
}

async function handleDelete(menuId, menuName) {
    const confirmed = await showNotice(`确认删除菜单“${menuName}”吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeMenu(menuId);
    } catch (error) {
        console.error(error);
    }
}

async function handleCopy(targetSystemId) {
    try {
        await submitCopy(targetSystemId);
    } catch (error) {
        console.error(error);
    }
}

onMounted(async () => {
    await loadOptions();
    await fetchMenus();
});
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['menu-status']} */
;
/** @type {__VLS_StyleScopedClasses['menu-status']} */
;
const __VLS_0 = {}.AppShell;
/** @type {[typeof __VLS_components.AppShell, typeof __VLS_components.AppShell, ]} */
;
// @ts-ignore
AppShell;
// @ts-ignore
const __VLS_1 = __VLS_asFunctionalComponent(__VLS_0, new __VLS_0({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 菜单管理`),
    description: "维护系统菜单与子菜单，页面、按钮和列分别在独立功能中管理。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 菜单管理`),
    description: "维护系统菜单与子菜单，页面、按钮和列分别在独立功能中管理。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "menu-page system-standard-page"},
});
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-filter-panel"},
});
/** @type {[typeof SystemDynamicQueryBar, typeof SystemDynamicQueryBar, ]} */
;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemDynamicQueryBar, new SystemDynamicQueryBar({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}));
const __VLS_7 = __VLS_6({
    ...{'onReset': {}},
    ...{'onSearch': {}},
    enumServicePrefix: (__VLS_ctx.runtimeEnv.prefixes.system),
    loading: (__VLS_ctx.loading),
    query: (__VLS_ctx.query),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReset)});
const __VLS_12 = ({search: {}},
    {onSearch: (__VLS_ctx.handleSearch)});
const {default: __VLS_13} = __VLS_8.slots;
// @ts-ignore
[runtimeEnv, loading, query, handleReset, handleSearch,];
{
    const {actions: __VLS_14} = __VLS_8.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_15 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }));
    const __VLS_16 = __VLS_15({
        ...{'onClick': {}},
        dataButtonName: "新增",
        variant: "primary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_15));
    let __VLS_18;
    let __VLS_19;
    const __VLS_20 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCreateForm();
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_21} = __VLS_17.slots;
    var __VLS_17;
}
{
    const {moreActions: __VLS_22} = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.viewRows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "menu",
        embedded: true,
        filename: "菜单数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.viewRows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "menu",
        embedded: true,
        filename: "菜单数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchMenus)});
    // @ts-ignore
    [query, viewRows, fetchMenus,];
    var __VLS_25;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "menu-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "menu-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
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
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_30 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_31 = __VLS_30({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_30));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [item] of __VLS_getVForSourceType((__VLS_ctx.viewRows))) {
    // @ts-ignore
    [viewRows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (item.row.menuId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{style: ({paddingLeft: `${item.depth * 18}px`})},
        ...{class: "menu-name"},
    });
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
    (item.row.menuName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.menuId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.parentId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    /** @type {[typeof SystemIcon, ]} */
    ;
    // @ts-ignore
    const __VLS_34 = __VLS_asFunctionalComponent(SystemIcon, new SystemIcon({
        value: (item.row.icon || 'menu'),
    }));
    const __VLS_35 = __VLS_34({
        value: (item.row.icon || 'menu'),
    }, ...__VLS_functionalComponentArgsRest(__VLS_34));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.orderNum ?? 0);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.path || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.isFrame === '0' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.isCache === '0' ? '是' : '否');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.visible === '0' ? '显示' : '隐藏');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (item.row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "menu-status"},
    });
    (item.row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_38 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (item.row),
        mode: "cells",
    }));
    const __VLS_39 = __VLS_38({
        row: (item.row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_38));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_42 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_43 = __VLS_asFunctionalComponent(__VLS_42, new __VLS_42({}));
    const __VLS_44 = __VLS_43({}, ...__VLS_functionalComponentArgsRest(__VLS_43));
    const {default: __VLS_46} = __VLS_45.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_47 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_48 = __VLS_47({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_47));
    let __VLS_50;
    let __VLS_51;
    const __VLS_52 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(item.row.menuId || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_53} = __VLS_49.slots;
    var __VLS_49;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_54 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_55 = __VLS_54({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_54));
    let __VLS_57;
    let __VLS_58;
    const __VLS_59 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(item.row.menuId || '', item.row.menuName);
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_60} = __VLS_56.slots;
    var __VLS_56;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_61 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_62 = __VLS_61({}, ...__VLS_functionalComponentArgsRest(__VLS_61));
    const {default: __VLS_64} = __VLS_63.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_65 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "新增下级",
        variant: "ghost",
    }));
    const __VLS_66 = __VLS_65({
        ...{'onClick': {}},
        dataButtonName: "新增下级",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_65));
    let __VLS_68;
    let __VLS_69;
    const __VLS_70 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCreateForm(item.row);
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_71} = __VLS_67.slots;
    var __VLS_67;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_72 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "复制",
        variant: "ghost",
    }));
    const __VLS_73 = __VLS_72({
        ...{'onClick': {}},
        dataButtonName: "复制",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_72));
    let __VLS_75;
    let __VLS_76;
    const __VLS_77 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCopyForm(item.row);
                // @ts-ignore
                [openCopyForm,];
            }
        });
    const {default: __VLS_78} = __VLS_74.slots;
    var __VLS_74;
    var __VLS_63;
    var __VLS_45;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "menu-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_79 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_80 = __VLS_79({
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_79));
// @ts-ignore
[query, query, total,];
/** @type {[typeof SystemMenuFormDialog, ]} */
;
// @ts-ignore
const __VLS_83 = __VLS_asFunctionalComponent(SystemMenuFormDialog, new SystemMenuFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    pageCheckedKeys: (__VLS_ctx.pageCheckedKeys),
    pageOptions: (__VLS_ctx.pageOptions),
    parentOptions: (__VLS_ctx.parentOptions),
    systems: (__VLS_ctx.systems),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_84 = __VLS_83({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    pageCheckedKeys: (__VLS_ctx.pageCheckedKeys),
    pageOptions: (__VLS_ctx.pageOptions),
    parentOptions: (__VLS_ctx.parentOptions),
    systems: (__VLS_ctx.systems),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_83));
let __VLS_86;
let __VLS_87;
const __VLS_88 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_89 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, pageCheckedKeys, pageOptions, parentOptions, systems, formTitle, closeForm, submitForm,];
var __VLS_85;
/** @type {[typeof SystemMenuCopyDialog, ]} */
;
// @ts-ignore
const __VLS_91 = __VLS_asFunctionalComponent(SystemMenuCopyDialog, new SystemMenuCopyDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.copyErrorMessage),
    loading: (__VLS_ctx.copySaving),
    menuName: (__VLS_ctx.copySource?.menuName || ''),
    open: (__VLS_ctx.copyOpen),
    sourceSystemId: (__VLS_ctx.copySourceSystemId),
    systems: (__VLS_ctx.systems),
}));
const __VLS_92 = __VLS_91({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.copyErrorMessage),
    loading: (__VLS_ctx.copySaving),
    menuName: (__VLS_ctx.copySource?.menuName || ''),
    open: (__VLS_ctx.copyOpen),
    sourceSystemId: (__VLS_ctx.copySourceSystemId),
    systems: (__VLS_ctx.systems),
}, ...__VLS_functionalComponentArgsRest(__VLS_91));
let __VLS_94;
let __VLS_95;
const __VLS_96 = ({close: {}},
    {onClose: (__VLS_ctx.closeCopyForm)});
const __VLS_97 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handleCopy)});
// @ts-ignore
[systems, copyErrorMessage, copySaving, copySource, copyOpen, copySourceSystemId, closeCopyForm, handleCopy,];
var __VLS_93;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['menu-page']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-page']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-filter-panel']} */
;
/** @type {__VLS_StyleScopedClasses['hk-panel']} */
;
/** @type {__VLS_StyleScopedClasses['system-standard-results-panel']} */
;
/** @type {__VLS_StyleScopedClasses['menu-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['menu-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['menu-name']} */
;
/** @type {__VLS_StyleScopedClasses['menu-status']} */
;
/** @type {__VLS_StyleScopedClasses['menu-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
