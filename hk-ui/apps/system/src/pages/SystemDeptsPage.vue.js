/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted} from 'vue';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import SystemButton from '../components/SystemButton.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import SystemDeptFormDialog from '../components/SystemDeptFormDialog.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import {useSystemDepts} from '../composables/useSystemDepts';

const service = getService('system');
const {
    loading,
    saving,
    sortSaving,
    errorMessage,
    query,
    total,
    viewRows,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    parentOptions,
    fetchDepts,
    openCreateForm,
    openEditForm,
    submitForm,
    submitSort,
    removeDept,
    closeForm,
    resetFilters
} = useSystemDepts();

async function handleSearch() {
    if (query.pageNum === 1) {
        await fetchDepts();
        return;
    }
    query.pageNum = 1;
}

async function handleReset() {
    const wasFirstPage = query.pageNum === 1;
    resetFilters();
    if (wasFirstPage) {
        await fetchDepts();
    }
}

async function handleDelete(deptId) {
    const confirmed = await showNotice(`确认删除部门 ${deptId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeDept(deptId);
    } catch (error) {
        console.error(error);
    }
}

async function handleSaveSort() {
    try {
        await submitSort();
    } catch (error) {
        console.error(error);
    }
}

onMounted(fetchDepts);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['dept-status']} */
;
/** @type {__VLS_StyleScopedClasses['dept-status']} */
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
    title: (`${__VLS_ctx.service.title} / 部门管理`),
    description: "部门管理已经迁入新的 system 子应用，当前支持部门树查询、新增、编辑、删除和排序保存。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 部门管理`),
    description: "部门管理已经迁入新的 system 子应用，当前支持部门树查询、新增、编辑、删除和排序保存。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "dept-page system-standard-page"},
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
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.viewRows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dept",
        embedded: true,
        filename: "部门数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.viewRows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "dept",
        embedded: true,
        filename: "部门数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchDepts)});
    const {default: __VLS_29} = __VLS_25.slots;
    // @ts-ignore
    [query, viewRows, fetchDepts,];
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "重置",
        variant: "secondary",
    }));
    const __VLS_31 = __VLS_30({
        ...{'onClick': {}},
        dataButtonName: "重置",
        variant: "secondary",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({click: {}},
        {onClick: (__VLS_ctx.handleReset)});
    const {default: __VLS_36} = __VLS_32.slots;
    // @ts-ignore
    [handleReset,];
    var __VLS_32;
    var __VLS_25;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_37 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.sortSaving),
        dataButtonName: "保存排序",
        variant: "query",
    }));
    const __VLS_38 = __VLS_37({
        ...{'onClick': {}},
        disabled: (__VLS_ctx.sortSaving),
        dataButtonName: "保存排序",
        variant: "query",
    }, ...__VLS_functionalComponentArgsRest(__VLS_37));
    let __VLS_40;
    let __VLS_41;
    const __VLS_42 = ({click: {}},
        {onClick: (__VLS_ctx.handleSaveSort)});
    const {default: __VLS_43} = __VLS_39.slots;
    // @ts-ignore
    [sortSaving, handleSaveSort,];
    (__VLS_ctx.sortSaving ? '保存中...' : '保存排序');
    // @ts-ignore
    [sortSaving,];
    var __VLS_39;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "dept-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "dept-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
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
const __VLS_44 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    fields: (['createBy', 'createTime']),
    mode: "header",
}));
const __VLS_45 = __VLS_44({
    fields: (['createBy', 'createTime']),
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_44));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [item] of __VLS_getVForSourceType((__VLS_ctx.viewRows))) {
    // @ts-ignore
    [viewRows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (item.row.deptId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{style: ({paddingLeft: `${item.depth * 20}px`})},
        ...{class: "dept-name"},
    });
    if (item.depth > 0) {
        __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
            ...{class: "dept-indent"},
        });
    }
    (item.row.deptName);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.deptId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.parentId ?? '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.ancestors || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.input)({
        ...{class: "dept-order"},
        min: "0",
        type: "number",
    });
    (item.row.orderNum);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.leader || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.phone || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (item.row.email || '-');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (item.row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "dept-status"},
    });
    (item.row.status === '0' ? '启用' : '停用');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_48 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        fields: (['createBy', 'createTime']),
        row: (item.row),
        mode: "cells",
    }));
    const __VLS_49 = __VLS_48({
        fields: (['createBy', 'createTime']),
        row: (item.row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_48));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_52 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_53 = __VLS_asFunctionalComponent(__VLS_52, new __VLS_52({}));
    const __VLS_54 = __VLS_53({}, ...__VLS_functionalComponentArgsRest(__VLS_53));
    const {default: __VLS_56} = __VLS_55.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_58 = __VLS_57({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_60;
    let __VLS_61;
    const __VLS_62 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(item.row.deptId || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_63} = __VLS_59.slots;
    var __VLS_59;
    if (item.row.parentId !== 0) {
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_64 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "删除",
            variant: "danger",
        }));
        const __VLS_65 = __VLS_64({
            ...{'onClick': {}},
            dataButtonName: "删除",
            variant: "danger",
        }, ...__VLS_functionalComponentArgsRest(__VLS_64));
        let __VLS_67;
        let __VLS_68;
        const __VLS_69 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(item.row.parentId !== 0))
                        return;
                    __VLS_ctx.handleDelete(item.row.deptId || '');
                    // @ts-ignore
                    [handleDelete,];
                }
            });
        const {default: __VLS_70} = __VLS_66.slots;
        var __VLS_66;
    }
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_71 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_72 = __VLS_71({}, ...__VLS_functionalComponentArgsRest(__VLS_71));
    const {default: __VLS_74} = __VLS_73.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_75 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "新增子部门",
        variant: "ghost",
    }));
    const __VLS_76 = __VLS_75({
        ...{'onClick': {}},
        dataButtonName: "新增子部门",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_75));
    let __VLS_78;
    let __VLS_79;
    const __VLS_80 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openCreateForm(item.row);
                // @ts-ignore
                [openCreateForm,];
            }
        });
    const {default: __VLS_81} = __VLS_77.slots;
    var __VLS_77;
    var __VLS_73;
    var __VLS_55;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "dept-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_82 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_83 = __VLS_82({
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_82));
// @ts-ignore
[query, query, total,];
/** @type {[typeof SystemDeptFormDialog, ]} */
;
// @ts-ignore
const __VLS_86 = __VLS_asFunctionalComponent(SystemDeptFormDialog, new SystemDeptFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    parentOptions: (__VLS_ctx.parentOptions),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_87 = __VLS_86({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    parentOptions: (__VLS_ctx.parentOptions),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_86));
let __VLS_89;
let __VLS_90;
const __VLS_91 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_92 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, parentOptions, formTitle, closeForm, submitForm,];
var __VLS_88;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['dept-page']} */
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
/** @type {__VLS_StyleScopedClasses['dept-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['dept-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['dept-name']} */
;
/** @type {__VLS_StyleScopedClasses['dept-indent']} */
;
/** @type {__VLS_StyleScopedClasses['dept-order']} */
;
/** @type {__VLS_StyleScopedClasses['dept-status']} */
;
/** @type {__VLS_StyleScopedClasses['dept-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
