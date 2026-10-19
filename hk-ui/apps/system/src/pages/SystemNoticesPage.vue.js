/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted} from 'vue';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {getService, runtimeEnv} from '@hk/config/runtime';
import {showNotice} from '@hk/core';
import NoticeReadUsersDialog from '../components/NoticeReadUsersDialog.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemPagination from '../components/SystemPagination.vue';
import SystemAuditTableColumns from '../components/SystemAuditTableColumns.vue';
import SystemNoticeFormDialog from '../components/SystemNoticeFormDialog.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import {useNoticeReadUsers} from '../composables/useNoticeReadUsers';
import {useSystemNotices} from '../composables/useSystemNotices';

const service = getService('system');
const {
    loading,
    saving,
    errorMessage,
    rows,
    total,
    query,
    hasRows,
    formOpen,
    formTitle,
    formModel,
    fetchNotices,
    openCreateForm,
    openEditForm,
    submitForm,
    removeNotice,
    closeForm,
    resetFilters
} = useSystemNotices();
const {
    open: readUsersOpen,
    loading: readUsersLoading,
    errorMessage: readUsersError,
    title: readUsersTitle,
    rows: readUsersRows,
    total: readUsersTotal,
    query: readUsersQuery,
    openDialog: openReadUsers,
    fetchRows: fetchReadUsers,
    closeDialog: closeReadUsers,
    resetFilters: resetReadUsersFilters
} = useNoticeReadUsers();

async function handleSearch() {
    query.pageNum = 1;
    await fetchNotices();
}

async function handleReset() {
    resetFilters();
    await fetchNotices();
}

async function handleDelete(noticeId) {
    const confirmed = await showNotice(`确认删除公告 ${noticeId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeNotice(noticeId);
    } catch (error) {
        console.error(error);
    }
}

async function handleReadUsers(row) {
    try {
        await openReadUsers(row);
    } catch (error) {
        console.error(error);
    }
}

async function handleReadUsersQuery() {
    readUsersQuery.pageNum = 1;
    await fetchReadUsers();
}

async function handleReadUsersReset() {
    resetReadUsersFilters();
    await fetchReadUsers();
}

onMounted(fetchNotices);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['notice-status']} */
;
/** @type {__VLS_StyleScopedClasses['notice-status']} */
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
    title: (`${__VLS_ctx.service.title} / 通知公告`),
    description: "通知公告能力已经迁入新的 system 子应用，当前支持列表筛选、新增编辑删除、内容维护以及已读用户查看。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 通知公告`),
    description: "通知公告能力已经迁入新的 system 子应用，当前支持列表筛选、新增编辑删除、内容维护以及已读用户查看。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "notice-page system-standard-page"},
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
        {onClick: (__VLS_ctx.openCreateForm)});
    const {default: __VLS_21} = __VLS_17.slots;
    // @ts-ignore
    [openCreateForm,];
    var __VLS_17;
}
{
    const {moreActions: __VLS_22} = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "notice",
        embedded: true,
        filename: "通知公告.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "notice",
        embedded: true,
        filename: "通知公告.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchNotices)});
    const {default: __VLS_29} = __VLS_25.slots;
    // @ts-ignore
    [query, rows, fetchNotices,];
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
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "notice-table-wrap system-table-layout-wrap"},
});
__VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
    ...{class: "notice-table system-table--managed"},
});
__VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
__VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({});
/** @type {[typeof SystemAuditTableColumns, ]} */
;
// @ts-ignore
const __VLS_37 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
    mode: "header",
}));
const __VLS_38 = __VLS_37({
    mode: "header",
}, ...__VLS_functionalComponentArgsRest(__VLS_37));
__VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
    ...{class: "system-table-operation-column"},
});
__VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
    // @ts-ignore
    [rows,];
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
        key: (row.noticeId),
    });
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.noticeId);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.noticeTitle);
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    (row.noticeType === '2' ? '公告' : '通知');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
        ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
        ...{class: "notice-status"},
    });
    (row.status === '0' ? '正常' : '关闭');
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
        ...{class: "notice-content"},
    });
    (row.noticeContent || '-');
    /** @type {[typeof SystemAuditTableColumns, ]} */
    ;
    // @ts-ignore
    const __VLS_41 = __VLS_asFunctionalComponent(SystemAuditTableColumns, new SystemAuditTableColumns({
        row: (row),
        mode: "cells",
    }));
    const __VLS_42 = __VLS_41({
        row: (row),
        mode: "cells",
    }, ...__VLS_functionalComponentArgsRest(__VLS_41));
    __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
    const __VLS_45 = {}.SystemRowActions;
    /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
    ;
    // @ts-ignore
    SystemRowActions;
    // @ts-ignore
    const __VLS_46 = __VLS_asFunctionalComponent(__VLS_45, new __VLS_45({}));
    const __VLS_47 = __VLS_46({}, ...__VLS_functionalComponentArgsRest(__VLS_46));
    const {default: __VLS_49} = __VLS_48.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_50 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }));
    const __VLS_51 = __VLS_50({
        ...{'onClick': {}},
        dataButtonName: "编辑",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_50));
    let __VLS_53;
    let __VLS_54;
    const __VLS_55 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.openEditForm(row.noticeId || '');
                // @ts-ignore
                [openEditForm,];
            }
        });
    const {default: __VLS_56} = __VLS_52.slots;
    var __VLS_52;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_57 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }));
    const __VLS_58 = __VLS_57({
        ...{'onClick': {}},
        dataButtonName: "删除",
        variant: "danger",
    }, ...__VLS_functionalComponentArgsRest(__VLS_57));
    let __VLS_60;
    let __VLS_61;
    const __VLS_62 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleDelete(row.noticeId || '');
                // @ts-ignore
                [handleDelete,];
            }
        });
    const {default: __VLS_63} = __VLS_59.slots;
    var __VLS_59;
    /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
    ;
    // @ts-ignore
    const __VLS_64 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
    const __VLS_65 = __VLS_64({}, ...__VLS_functionalComponentArgsRest(__VLS_64));
    const {default: __VLS_67} = __VLS_66.slots;
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_68 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "已读用户",
        variant: "ghost",
    }));
    const __VLS_69 = __VLS_68({
        ...{'onClick': {}},
        dataButtonName: "已读用户",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_68));
    let __VLS_71;
    let __VLS_72;
    const __VLS_73 = ({click: {}},
        {
            onClick: (...[$event]) => {
                __VLS_ctx.handleReadUsers(row);
                // @ts-ignore
                [handleReadUsers,];
            }
        });
    const {default: __VLS_74} = __VLS_70.slots;
    var __VLS_70;
    var __VLS_66;
    var __VLS_48;
}
if (!__VLS_ctx.loading && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "notice-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_75 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_76 = __VLS_75({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_75));
let __VLS_78;
let __VLS_79;
const __VLS_80 = ({change: {}},
    {onChange: (__VLS_ctx.fetchNotices)});
// @ts-ignore
[query, query, fetchNotices, total,];
var __VLS_77;
/** @type {[typeof SystemNoticeFormDialog, ]} */
;
// @ts-ignore
const __VLS_82 = __VLS_asFunctionalComponent(SystemNoticeFormDialog, new SystemNoticeFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_83 = __VLS_82({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_82));
let __VLS_85;
let __VLS_86;
const __VLS_87 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_88 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, formTitle, closeForm, submitForm,];
var __VLS_84;
/** @type {[typeof NoticeReadUsersDialog, ]} */
;
// @ts-ignore
const __VLS_90 = __VLS_asFunctionalComponent(NoticeReadUsersDialog, new NoticeReadUsersDialog({
    ...{'onClose': {}},
    ...{'onQuery': {}},
    ...{'onReset': {}},
    ...{'onUpdateSearchValue': {}},
    errorMessage: (__VLS_ctx.readUsersError),
    loading: (__VLS_ctx.readUsersLoading),
    open: (__VLS_ctx.readUsersOpen),
    rows: (__VLS_ctx.readUsersRows),
    searchValue: (__VLS_ctx.readUsersQuery.searchValue),
    title: (__VLS_ctx.readUsersTitle),
    total: (__VLS_ctx.readUsersTotal),
}));
const __VLS_91 = __VLS_90({
    ...{'onClose': {}},
    ...{'onQuery': {}},
    ...{'onReset': {}},
    ...{'onUpdateSearchValue': {}},
    errorMessage: (__VLS_ctx.readUsersError),
    loading: (__VLS_ctx.readUsersLoading),
    open: (__VLS_ctx.readUsersOpen),
    rows: (__VLS_ctx.readUsersRows),
    searchValue: (__VLS_ctx.readUsersQuery.searchValue),
    title: (__VLS_ctx.readUsersTitle),
    total: (__VLS_ctx.readUsersTotal),
}, ...__VLS_functionalComponentArgsRest(__VLS_90));
let __VLS_93;
let __VLS_94;
const __VLS_95 = ({close: {}},
    {onClose: (__VLS_ctx.closeReadUsers)});
const __VLS_96 = ({query: {}},
    {onQuery: (__VLS_ctx.handleReadUsersQuery)});
const __VLS_97 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReadUsersReset)});
const __VLS_98 = ({updateSearchValue: {}},
    {
        onUpdateSearchValue: ((value) => {
            __VLS_ctx.readUsersQuery.searchValue = value;
        })
    });
// @ts-ignore
[readUsersError, readUsersLoading, readUsersOpen, readUsersRows, readUsersQuery, readUsersQuery, readUsersTitle, readUsersTotal, closeReadUsers, handleReadUsersQuery, handleReadUsersReset,];
var __VLS_92;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['notice-page']} */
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
/** @type {__VLS_StyleScopedClasses['notice-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['notice-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['notice-status']} */
;
/** @type {__VLS_StyleScopedClasses['notice-content']} */
;
/** @type {__VLS_StyleScopedClasses['notice-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
