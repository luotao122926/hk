import {computed, inject, onMounted} from 'vue';
import {useRouter} from 'vue-router';
import {AppShell} from '@hk/ui/shell';
import {SystemRowActions} from '@hk/ui';
import {formatDisplayTime, showError, showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import SystemUserDetailDrawer from '../components/SystemUserDetailDrawer.vue';
import SystemUserFormDialog from '../components/SystemUserFormDialog.vue';
import SystemUserPasswordDialog from '../components/SystemUserPasswordDialog.vue';
import SystemUserRoleDialog from '../components/SystemUserRoleDialog.vue';
import SystemMoreActions from '../components/SystemMoreActions.vue';
import SystemButton from '../components/SystemButton.vue';
import SystemDynamicQueryBar from '../components/SystemDynamicQueryBar.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import SystemPagination from '../components/SystemPagination.vue';
import {useSystemUsers} from '../composables/useSystemUsers';
import {SYSTEM_PAGE_ACCESS_KEY} from '../composables/systemPageAccess';
import {isSystemButtonDeclarationAllowed, SYSTEM_BUTTON_ACCESS_KEY} from '../directives/systemButtonAccess';

const service = getService('system');
const router = useRouter();
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const buttonAccess = inject(SYSTEM_BUTTON_ACCESS_KEY);
const userTableColumns = [
    {key: 'userId', label: '用户编号'},
    {key: 'deptId', label: '部门编号'},
    {key: 'userName', label: '用户名'},
    {key: 'userType', label: '用户类型'},
    {key: 'nickName', label: '昵称'},
    {key: 'deptName', label: '部门'},
    {key: 'email', label: '邮箱'},
    {key: 'phonenumber', label: '手机号码'},
    {key: 'sex', label: '性别'},
    {key: 'status', label: '状态'},
    {key: 'loginIp', label: '最后登录IP'},
    {key: 'loginDate', label: '最后登录时间'},
    {key: 'pwdUpdateDate', label: '密码更新时间'},
    {key: 'createBy', label: '创建人'},
    {key: 'createTime', label: '创建时间'},
    {key: 'updateBy', label: '更新人'},
    {key: 'updateTime', label: '更新时间'},
    {key: 'remark', label: '备注'}
];
const visibleUserColumns = computed(() => {
    if (pageAccess?.value.unrestricted) {
        return userTableColumns;
    }
    if (!pageAccess?.value.loaded) {
        return [];
    }
    const allowed = new Set(pageAccess.value.columnCodes.map(String));
    return userTableColumns.filter(column => allowed.has(column.key));
});
const permittedColumnCodes = computed(() => pageAccess?.value.columnCodes || []);
const canViewUserDetail = computed(() => {
    const state = buttonAccess?.value;
    return state ? isSystemButtonDeclarationAllowed(undefined, '详情', false, state) : true;
});
const {
    loading,
    saving,
    passwordSaving,
    roleSaving,
    errorMessage,
    rows,
    total,
    query,
    hasRows,
    formOpen,
    detailOpen,
    passwordOpen,
    roleOpen,
    formTitle,
    formModel,
    detailModel,
    detailPostOptions,
    detailRoleOptions,
    passwordTarget,
    roleTargetUser,
    roleOptionsForUser,
    deptOptions,
    postOptions,
    roleOptions,
    fetchUsers,
    toggleStatus,
    openCreateForm,
    openEditForm,
    openDetail,
    openPasswordDialog,
    openRoleDialog,
    submitForm,
    submitPasswordReset,
    submitRoleAssignment,
    removeUser,
    closeForm,
    closeDetail,
    closePasswordDialog,
    closeRoleDialog,
    resetFilters
} = useSystemUsers();

async function handleSearch() {
    query.pageNum = 1;
    await fetchUsers();
}

async function handleReset() {
    resetFilters();
    await fetchUsers();
}

function openProfilePage() {
    void router.push('/profile/info');
}

async function handleToggleStatus(userId) {
    const row = rows.value.find((item) => item.userId === userId);
    if (!row) {
        return;
    }
    try {
        await toggleStatus(row);
    } catch (error) {
        console.error(error);
    }
}

async function handleDelete(userId) {
    const confirmed = await showNotice(`确认删除用户 ${userId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeUser(userId);
    } catch (error) {
        console.error(error);
    }
}

async function handleFormSubmit(payload) {
    try {
        await submitForm(payload);
    } catch (error) {
        await showError(error instanceof Error ? error.message : '保存用户失败');
    }
}

async function handlePasswordSubmit(password) {
    try {
        await submitPasswordReset(password);
    } catch (error) {
        await showError(error instanceof Error ? error.message : '重置密码失败');
    }
}

async function handleRoleSubmit(roleIds) {
    try {
        await submitRoleAssignment(roleIds);
    } catch (error) {
        await showError(error instanceof Error ? error.message : '保存角色分配失败');
    }
}

function getColumnValue(row, column) {
    if (column === 'deptName') {
        return row.dept?.deptName || '-';
    }
    if (column === 'userType') {
        return row.userType === '00' ? '系统平台' : row.userType === '01' ? '业务平台' : '-';
    }
    if (column === 'sex') {
        return row.sex === '0' ? '男' : row.sex === '1' ? '女' : row.sex === '2' ? '未知' : '-';
    }
    if (column === 'createTime' || column === 'updateTime' || column === 'loginDate' || column === 'pwdUpdateDate') {
        return formatDisplayTime(row[column]);
    }
    const value = row[column];
    return value === undefined || value === null || value === '' ? '-' : value;
}

onMounted(fetchUsers);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['users-field']} */
;
/** @type {__VLS_StyleScopedClasses['users-field']} */
;
/** @type {__VLS_StyleScopedClasses['users-field']} */
;
/** @type {__VLS_StyleScopedClasses['users-status']} */
;
/** @type {__VLS_StyleScopedClasses['users-status']} */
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
    title: (`${__VLS_ctx.service.title} / 用户管理`),
    description: "用户管理已经迁入新的 system 子应用，当前支持新增、编辑、详情查看、删除、重置密码与角色分配。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 用户管理`),
    description: "用户管理已经迁入新的 system 子应用，当前支持新增、编辑、详情查看、删除、重置密码与角色分配。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "users-page system-standard-page"},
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
    /** @type {[typeof SystemButton, typeof SystemButton, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
        ...{'onClick': {}},
        dataButtonName: "个人中心",
        variant: "ghost",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onClick': {}},
        dataButtonName: "个人中心",
        variant: "ghost",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({click: {}},
        {onClick: (__VLS_ctx.openProfilePage)});
    const {default: __VLS_29} = __VLS_25.slots;
    // @ts-ignore
    [openProfilePage,];
    var __VLS_25;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_30 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "user",
        embedded: true,
        filename: "用户数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_31 = __VLS_30({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "user",
        embedded: true,
        filename: "用户数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_30));
    let __VLS_33;
    let __VLS_34;
    const __VLS_35 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchUsers)});
    // @ts-ignore
    [query, rows, fetchUsers,];
    var __VLS_32;
}
var __VLS_8;
__VLS_asFunctionalElement(__VLS_elements.section, __VLS_elements.section)({
    ...{class: "hk-panel system-standard-results-panel"},
});
if (__VLS_ctx.pageAccess?.loaded) {
    // @ts-ignore
    [pageAccess,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "users-table-wrap system-table-layout-wrap"},
    });
    __VLS_asFunctionalElement(__VLS_elements.table, __VLS_elements.table)({
        ...{class: "users-table system-table--managed"},
    });
    __VLS_asFunctionalElement(__VLS_elements.thead, __VLS_elements.thead)({});
    __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({});
    for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleUserColumns))) {
        // @ts-ignore
        [visibleUserColumns,];
        __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
            key: (column.key),
            'data-column-code': (column.key),
        });
        (column.label);
    }
    __VLS_asFunctionalElement(__VLS_elements.th, __VLS_elements.th)({
        ...{class: "system-table-operation-column"},
    });
    __VLS_asFunctionalElement(__VLS_elements.tbody, __VLS_elements.tbody)({});
    for (const [row] of __VLS_getVForSourceType((__VLS_ctx.rows))) {
        // @ts-ignore
        [rows,];
        __VLS_asFunctionalElement(__VLS_elements.tr, __VLS_elements.tr)({
            key: (row.userId),
        });
        for (const [column] of __VLS_getVForSourceType((__VLS_ctx.visibleUserColumns))) {
            // @ts-ignore
            [visibleUserColumns,];
            __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({
                key: (column.key),
            });
            if (column.key === 'userName' && __VLS_ctx.canViewUserDetail) {
                // @ts-ignore
                [canViewUserDetail,];
                /** @type {[typeof SystemButton, typeof SystemButton, ]} */
                ;
                // @ts-ignore
                const __VLS_37 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
                    ...{'onClick': {}},
                    dataButtonName: "详情",
                    variant: "ghost",
                }));
                const __VLS_38 = __VLS_37({
                    ...{'onClick': {}},
                    dataButtonName: "详情",
                    variant: "ghost",
                }, ...__VLS_functionalComponentArgsRest(__VLS_37));
                let __VLS_40;
                let __VLS_41;
                const __VLS_42 = ({click: {}},
                    {
                        onClick: (...[$event]) => {
                            if (!(__VLS_ctx.pageAccess?.loaded))
                                return;
                            if (!(column.key === 'userName' && __VLS_ctx.canViewUserDetail))
                                return;
                            __VLS_ctx.openDetail(row.userId);
                            // @ts-ignore
                            [openDetail,];
                        }
                    });
                const {default: __VLS_43} = __VLS_39.slots;
                (row.userName);
                var __VLS_39;
            } else if (column.key === 'userName') {
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({});
                (row.userName || '-');
            } else if (column.key === 'status') {
                __VLS_asFunctionalElement(__VLS_elements.span, __VLS_elements.span)({
                    ...{class: (row.status === '0' ? 'is-active' : 'is-inactive')},
                    ...{class: "users-status"},
                });
                (row.status === '0' ? '启用' : '停用');
            } else {
                (__VLS_ctx.getColumnValue(row, column.key));
                // @ts-ignore
                [getColumnValue,];
            }
        }
        __VLS_asFunctionalElement(__VLS_elements.td, __VLS_elements.td)({});
        const __VLS_44 = {}.SystemRowActions;
        /** @type {[typeof __VLS_components.SystemRowActions, typeof __VLS_components.SystemRowActions, ]} */
        ;
        // @ts-ignore
        SystemRowActions;
        // @ts-ignore
        const __VLS_45 = __VLS_asFunctionalComponent(__VLS_44, new __VLS_44({}));
        const __VLS_46 = __VLS_45({}, ...__VLS_functionalComponentArgsRest(__VLS_45));
        const {default: __VLS_48} = __VLS_47.slots;
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_49 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "编辑",
            variant: "ghost",
        }));
        const __VLS_50 = __VLS_49({
            ...{'onClick': {}},
            dataButtonName: "编辑",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_49));
        let __VLS_52;
        let __VLS_53;
        const __VLS_54 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.openEditForm(row.userId);
                    // @ts-ignore
                    [openEditForm,];
                }
            });
        const {default: __VLS_55} = __VLS_51.slots;
        var __VLS_51;
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_56 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "删除",
            variant: "danger",
        }));
        const __VLS_57 = __VLS_56({
            ...{'onClick': {}},
            dataButtonName: "删除",
            variant: "danger",
        }, ...__VLS_functionalComponentArgsRest(__VLS_56));
        let __VLS_59;
        let __VLS_60;
        const __VLS_61 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.handleDelete(row.userId);
                    // @ts-ignore
                    [handleDelete,];
                }
            });
        const {default: __VLS_62} = __VLS_58.slots;
        var __VLS_58;
        /** @type {[typeof SystemMoreActions, typeof SystemMoreActions, ]} */
        ;
        // @ts-ignore
        const __VLS_63 = __VLS_asFunctionalComponent(SystemMoreActions, new SystemMoreActions({}));
        const __VLS_64 = __VLS_63({}, ...__VLS_functionalComponentArgsRest(__VLS_63));
        const {default: __VLS_66} = __VLS_65.slots;
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_67 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "启用|停用",
            variant: "ghost",
        }));
        const __VLS_68 = __VLS_67({
            ...{'onClick': {}},
            dataButtonName: "启用|停用",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_67));
        let __VLS_70;
        let __VLS_71;
        const __VLS_72 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.handleToggleStatus(row.userId);
                    // @ts-ignore
                    [handleToggleStatus,];
                }
            });
        const {default: __VLS_73} = __VLS_69.slots;
        (row.status === '0' ? '停用' : '启用');
        var __VLS_69;
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_74 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "重置密码",
            variant: "ghost",
        }));
        const __VLS_75 = __VLS_74({
            ...{'onClick': {}},
            dataButtonName: "重置密码",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_74));
        let __VLS_77;
        let __VLS_78;
        const __VLS_79 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.openPasswordDialog(row);
                    // @ts-ignore
                    [openPasswordDialog,];
                }
            });
        const {default: __VLS_80} = __VLS_76.slots;
        var __VLS_76;
        /** @type {[typeof SystemButton, typeof SystemButton, ]} */
        ;
        // @ts-ignore
        const __VLS_81 = __VLS_asFunctionalComponent(SystemButton, new SystemButton({
            ...{'onClick': {}},
            dataButtonName: "分配角色",
            variant: "ghost",
        }));
        const __VLS_82 = __VLS_81({
            ...{'onClick': {}},
            dataButtonName: "分配角色",
            variant: "ghost",
        }, ...__VLS_functionalComponentArgsRest(__VLS_81));
        let __VLS_84;
        let __VLS_85;
        const __VLS_86 = ({click: {}},
            {
                onClick: (...[$event]) => {
                    if (!(__VLS_ctx.pageAccess?.loaded))
                        return;
                    __VLS_ctx.openRoleDialog(row.userId);
                    // @ts-ignore
                    [openRoleDialog,];
                }
            });
        const {default: __VLS_87} = __VLS_83.slots;
        var __VLS_83;
        var __VLS_65;
        var __VLS_47;
    }
}
if (!__VLS_ctx.loading && __VLS_ctx.pageAccess?.loaded && !__VLS_ctx.hasRows) {
    // @ts-ignore
    [loading, pageAccess, hasRows,];
    __VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
        ...{class: "users-empty"},
    });
}
/** @type {[typeof SystemPagination, ]} */
;
// @ts-ignore
const __VLS_88 = __VLS_asFunctionalComponent(SystemPagination, new SystemPagination({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}));
const __VLS_89 = __VLS_88({
    ...{'onChange': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_88));
let __VLS_91;
let __VLS_92;
const __VLS_93 = ({change: {}},
    {onChange: (__VLS_ctx.fetchUsers)});
// @ts-ignore
[query, query, fetchUsers, total,];
var __VLS_90;
/** @type {[typeof SystemUserFormDialog, ]} */
;
// @ts-ignore
const __VLS_95 = __VLS_asFunctionalComponent(SystemUserFormDialog, new SystemUserFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    deptOptions: (__VLS_ctx.deptOptions),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    postOptions: (__VLS_ctx.postOptions),
    roleOptions: (__VLS_ctx.roleOptions),
    title: (__VLS_ctx.formTitle),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
}));
const __VLS_96 = __VLS_95({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    deptOptions: (__VLS_ctx.deptOptions),
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    postOptions: (__VLS_ctx.postOptions),
    roleOptions: (__VLS_ctx.roleOptions),
    title: (__VLS_ctx.formTitle),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
}, ...__VLS_functionalComponentArgsRest(__VLS_95));
let __VLS_98;
let __VLS_99;
const __VLS_100 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_101 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handleFormSubmit)});
// @ts-ignore
[pageAccess, permittedColumnCodes, deptOptions, saving, formModel, formOpen, postOptions, roleOptions, formTitle, closeForm, handleFormSubmit,];
var __VLS_97;
/** @type {[typeof SystemUserDetailDrawer, ]} */
;
// @ts-ignore
const __VLS_103 = __VLS_asFunctionalComponent(SystemUserDetailDrawer, new SystemUserDetailDrawer({
    ...{'onClose': {}},
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    open: (__VLS_ctx.detailOpen),
    postOptions: (__VLS_ctx.detailPostOptions),
    roleOptions: (__VLS_ctx.detailRoleOptions),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
    user: (__VLS_ctx.detailModel),
}));
const __VLS_104 = __VLS_103({
    ...{'onClose': {}},
    columnCodes: (__VLS_ctx.permittedColumnCodes),
    open: (__VLS_ctx.detailOpen),
    postOptions: (__VLS_ctx.detailPostOptions),
    roleOptions: (__VLS_ctx.detailRoleOptions),
    unrestricted: (__VLS_ctx.pageAccess?.unrestricted || false),
    user: (__VLS_ctx.detailModel),
}, ...__VLS_functionalComponentArgsRest(__VLS_103));
let __VLS_106;
let __VLS_107;
const __VLS_108 = ({close: {}},
    {onClose: (__VLS_ctx.closeDetail)});
// @ts-ignore
[pageAccess, permittedColumnCodes, detailOpen, detailPostOptions, detailRoleOptions, detailModel, closeDetail,];
var __VLS_105;
/** @type {[typeof SystemUserPasswordDialog, ]} */
;
// @ts-ignore
const __VLS_110 = __VLS_asFunctionalComponent(SystemUserPasswordDialog, new SystemUserPasswordDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.passwordSaving),
    open: (__VLS_ctx.passwordOpen),
    userName: (__VLS_ctx.passwordTarget?.userName || ''),
}));
const __VLS_111 = __VLS_110({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.passwordSaving),
    open: (__VLS_ctx.passwordOpen),
    userName: (__VLS_ctx.passwordTarget?.userName || ''),
}, ...__VLS_functionalComponentArgsRest(__VLS_110));
let __VLS_113;
let __VLS_114;
const __VLS_115 = ({close: {}},
    {onClose: (__VLS_ctx.closePasswordDialog)});
const __VLS_116 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handlePasswordSubmit)});
// @ts-ignore
[passwordSaving, passwordOpen, passwordTarget, closePasswordDialog, handlePasswordSubmit,];
var __VLS_112;
/** @type {[typeof SystemUserRoleDialog, ]} */
;
// @ts-ignore
const __VLS_118 = __VLS_asFunctionalComponent(SystemUserRoleDialog, new SystemUserRoleDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.roleSaving),
    open: (__VLS_ctx.roleOpen),
    roles: (__VLS_ctx.roleOptionsForUser),
    user: (__VLS_ctx.roleTargetUser),
}));
const __VLS_119 = __VLS_118({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.roleSaving),
    open: (__VLS_ctx.roleOpen),
    roles: (__VLS_ctx.roleOptionsForUser),
    user: (__VLS_ctx.roleTargetUser),
}, ...__VLS_functionalComponentArgsRest(__VLS_118));
let __VLS_121;
let __VLS_122;
const __VLS_123 = ({close: {}},
    {onClose: (__VLS_ctx.closeRoleDialog)});
const __VLS_124 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handleRoleSubmit)});
// @ts-ignore
[roleSaving, roleOpen, roleOptionsForUser, roleTargetUser, closeRoleDialog, handleRoleSubmit,];
var __VLS_120;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['users-page']} */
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
/** @type {__VLS_StyleScopedClasses['users-table-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-layout-wrap']} */
;
/** @type {__VLS_StyleScopedClasses['users-table']} */
;
/** @type {__VLS_StyleScopedClasses['system-table--managed']} */
;
/** @type {__VLS_StyleScopedClasses['system-table-operation-column']} */
;
/** @type {__VLS_StyleScopedClasses['users-status']} */
;
/** @type {__VLS_StyleScopedClasses['users-empty']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
