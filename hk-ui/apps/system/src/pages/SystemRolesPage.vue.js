/// <reference types="C:/project/hk/hk-ui/node_modules/.vue-global-types/vue_3.5_0.d.ts" />
import {onMounted} from 'vue';
import {showNotice} from '@hk/core';
import {getService, runtimeEnv} from '@hk/config/runtime';
import {AppShell} from '@hk/ui/shell';
import SystemRoleDataScopeDialog from '../components/SystemRoleDataScopeDialog.vue';
import SystemRoleFormDialog from '../components/SystemRoleFormDialog.vue';
import SystemRoleListPanel from '../components/SystemRoleListPanel.vue';
import SystemRolePermissionPanel from '../components/SystemRolePermissionPanel.vue';
import SystemRoleTenantScopeDialog from '../components/SystemRoleTenantScopeDialog.vue';
import SystemExcelActions from '../components/SystemPlatformExcelActions.vue';
import {useSystemRoles} from '../composables/useSystemRoles';

const service = getService('system');
const {
    loading,
    saving,
    dataScopeSaving,
    dataScopeLoading,
    dataScopeReady,
    dataScopeRules,
    dataScopeMetadata,
    dataScopeError,
    tenantScopeSaving,
    errorMessage,
    rows,
    total,
    query,
    formOpen,
    dataScopeOpen,
    tenantScopeOpen,
    formTitle,
    formModel,
    dataScopeModel,
    tenantScopeModel,
    deptOptions,
    tenantOptions,
    tenantScopeError,
    roleMembers,
    selectedRoleId,
    permissionRole,
    permissionOptions,
    permissionKeys,
    permissionLoading,
    permissionSaving,
    permissionError,
    permissionStatus,
    fetchRoles,
    selectRole,
    toggleStatus,
    togglePermission,
    toggleAllPermissions,
    resetPermissions,
    savePermissions,
    openCreateForm,
    openEditForm,
    openDataScope,
    openTenantScope,
    submitForm,
    submitDataScope,
    submitTenantScope,
    removeRole,
    closeForm,
    closeDataScope,
    closeTenantScope,
    resetFilters
} = useSystemRoles();

async function handleSearch() {
    query.pageNum = 1;
    await fetchRoles();
}

async function handleReset() {
    resetFilters();
    await fetchRoles();
}

async function handleToggleStatus(row) {
    try {
        await toggleStatus(row);
    } catch (error) {
        console.error(error);
    }
}

async function handleDelete(row) {
    if (row.roleId === undefined) {
        return;
    }
    const confirmed = await showNotice(`确认删除角色“${row.roleName || '-'}”吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeRole(row.roleId);
    } catch (error) {
        console.error(error);
    }
}

async function handlePermissionReset() {
    try {
        await resetPermissions();
    } catch (error) {
        console.error(error);
    }
}

async function handlePermissionSave() {
    try {
        await savePermissions();
    } catch (error) {
        console.error(error);
    }
}

async function handleTenantScopeSubmit(payload) {
    try {
        await submitTenantScope(payload);
    } catch (error) {
        console.error(error);
    }
}

onMounted(fetchRoles);
debugger; /* PartiallyEnd: #3632/scriptSetup.vue */
const __VLS_ctx = {
    ...{},
    ...{},
};
let __VLS_elements;
let __VLS_components;
let __VLS_directives;
/** @type {__VLS_StyleScopedClasses['roles-workspace']} */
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
    title: (`${__VLS_ctx.service.title} / 角色管理`),
    description: "统一维护角色、成员及系统资源权限。",
}));
const __VLS_2 = __VLS_1({
    accent: (__VLS_ctx.service.accent),
    envLabel: (__VLS_ctx.runtimeEnv.appEnv),
    title: (`${__VLS_ctx.service.title} / 角色管理`),
    description: "统一维护角色、成员及系统资源权限。",
}, ...__VLS_functionalComponentArgsRest(__VLS_1));
var __VLS_4 = {};
const {default: __VLS_5} = __VLS_3.slots;
// @ts-ignore
[service, service, runtimeEnv,];
__VLS_asFunctionalElement(__VLS_elements.div, __VLS_elements.div)({
    ...{class: "roles-workspace"},
});
/** @type {[typeof SystemRoleListPanel, typeof SystemRoleListPanel, ]} */
;
// @ts-ignore
const __VLS_6 = __VLS_asFunctionalComponent(SystemRoleListPanel, new SystemRoleListPanel({
    ...{'onCreate': {}},
    ...{'onEdit': {}},
    ...{'onRemove': {}},
    ...{'onReset': {}},
    ...{'onSearch': {}},
    ...{'onSelect': {}},
    ...{'onDataScope': {}},
    ...{'onTenantScope': {}},
    ...{'onPageChange': {}},
    ...{'onToggleStatus': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    members: (__VLS_ctx.roleMembers),
    query: (__VLS_ctx.query),
    rows: (__VLS_ctx.rows),
    selectedRoleId: (__VLS_ctx.selectedRoleId),
    total: (__VLS_ctx.total),
}));
const __VLS_7 = __VLS_6({
    ...{'onCreate': {}},
    ...{'onEdit': {}},
    ...{'onRemove': {}},
    ...{'onReset': {}},
    ...{'onSearch': {}},
    ...{'onSelect': {}},
    ...{'onDataScope': {}},
    ...{'onTenantScope': {}},
    ...{'onPageChange': {}},
    ...{'onToggleStatus': {}},
    pageNum: (__VLS_ctx.query.pageNum),
    pageSize: (__VLS_ctx.query.pageSize),
    errorMessage: (__VLS_ctx.errorMessage),
    loading: (__VLS_ctx.loading),
    members: (__VLS_ctx.roleMembers),
    query: (__VLS_ctx.query),
    rows: (__VLS_ctx.rows),
    selectedRoleId: (__VLS_ctx.selectedRoleId),
    total: (__VLS_ctx.total),
}, ...__VLS_functionalComponentArgsRest(__VLS_6));
let __VLS_9;
let __VLS_10;
const __VLS_11 = ({create: {}},
    {onCreate: (__VLS_ctx.openCreateForm)});
const __VLS_12 = ({edit: {}},
    {onEdit: (__VLS_ctx.openEditForm)});
const __VLS_13 = ({remove: {}},
    {onRemove: (__VLS_ctx.handleDelete)});
const __VLS_14 = ({reset: {}},
    {onReset: (__VLS_ctx.handleReset)});
const __VLS_15 = ({search: {}},
    {onSearch: (__VLS_ctx.handleSearch)});
const __VLS_16 = ({select: {}},
    {onSelect: (__VLS_ctx.selectRole)});
const __VLS_17 = ({dataScope: {}},
    {onDataScope: (__VLS_ctx.openDataScope)});
const __VLS_18 = ({tenantScope: {}},
    {onTenantScope: (__VLS_ctx.openTenantScope)});
const __VLS_19 = ({pageChange: {}},
    {onPageChange: (__VLS_ctx.fetchRoles)});
const __VLS_20 = ({toggleStatus: {}},
    {onToggleStatus: (__VLS_ctx.handleToggleStatus)});
const {default: __VLS_21} = __VLS_8.slots;
// @ts-ignore
[query, query, query, errorMessage, loading, roleMembers, rows, selectedRoleId, total, openCreateForm, openEditForm, handleDelete, handleReset, handleSearch, selectRole, openDataScope, openTenantScope, fetchRoles, handleToggleStatus,];
{
    const {excelActions: __VLS_22} = __VLS_8.slots;
    /** @type {[typeof SystemExcelActions, ]} */
    ;
    // @ts-ignore
    const __VLS_23 = __VLS_asFunctionalComponent(SystemExcelActions, new SystemExcelActions({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "role",
        embedded: true,
        filename: "角色数据.xlsx",
        serviceName: "system",
    }));
    const __VLS_24 = __VLS_23({
        ...{'onImported': {}},
        hasRows: (__VLS_ctx.rows.length > 0),
        query: (__VLS_ctx.query),
        businessType: "role",
        embedded: true,
        filename: "角色数据.xlsx",
        serviceName: "system",
    }, ...__VLS_functionalComponentArgsRest(__VLS_23));
    let __VLS_26;
    let __VLS_27;
    const __VLS_28 = ({imported: {}},
        {onImported: (__VLS_ctx.fetchRoles)});
    // @ts-ignore
    [query, rows, fetchRoles,];
    var __VLS_25;
}
var __VLS_8;
/** @type {[typeof SystemRolePermissionPanel, ]} */
;
// @ts-ignore
const __VLS_30 = __VLS_asFunctionalComponent(SystemRolePermissionPanel, new SystemRolePermissionPanel({
    ...{'onReset': {}},
    ...{'onSave': {}},
    ...{'onToggle': {}},
    ...{'onToggleAll': {}},
    errorMessage: (__VLS_ctx.permissionError),
    loading: (__VLS_ctx.permissionLoading),
    nodes: (__VLS_ctx.permissionOptions),
    role: (__VLS_ctx.permissionRole),
    saving: (__VLS_ctx.permissionSaving),
    selectedKeys: (__VLS_ctx.permissionKeys),
    statusMessage: (__VLS_ctx.permissionStatus),
}));
const __VLS_31 = __VLS_30({
    ...{'onReset': {}},
    ...{'onSave': {}},
    ...{'onToggle': {}},
    ...{'onToggleAll': {}},
    errorMessage: (__VLS_ctx.permissionError),
    loading: (__VLS_ctx.permissionLoading),
    nodes: (__VLS_ctx.permissionOptions),
    role: (__VLS_ctx.permissionRole),
    saving: (__VLS_ctx.permissionSaving),
    selectedKeys: (__VLS_ctx.permissionKeys),
    statusMessage: (__VLS_ctx.permissionStatus),
}, ...__VLS_functionalComponentArgsRest(__VLS_30));
let __VLS_33;
let __VLS_34;
const __VLS_35 = ({reset: {}},
    {onReset: (__VLS_ctx.handlePermissionReset)});
const __VLS_36 = ({save: {}},
    {onSave: (__VLS_ctx.handlePermissionSave)});
const __VLS_37 = ({toggle: {}},
    {onToggle: (__VLS_ctx.togglePermission)});
const __VLS_38 = ({toggleAll: {}},
    {onToggleAll: (__VLS_ctx.toggleAllPermissions)});
// @ts-ignore
[permissionError, permissionLoading, permissionOptions, permissionRole, permissionSaving, permissionKeys, permissionStatus, handlePermissionReset, handlePermissionSave, togglePermission, toggleAllPermissions,];
var __VLS_32;
/** @type {[typeof SystemRoleFormDialog, ]} */
;
// @ts-ignore
const __VLS_40 = __VLS_asFunctionalComponent(SystemRoleFormDialog, new SystemRoleFormDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}));
const __VLS_41 = __VLS_40({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    loading: (__VLS_ctx.saving),
    modelValue: (__VLS_ctx.formModel),
    open: (__VLS_ctx.formOpen),
    title: (__VLS_ctx.formTitle),
}, ...__VLS_functionalComponentArgsRest(__VLS_40));
let __VLS_43;
let __VLS_44;
const __VLS_45 = ({close: {}},
    {onClose: (__VLS_ctx.closeForm)});
const __VLS_46 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitForm)});
// @ts-ignore
[saving, formModel, formOpen, formTitle, closeForm, submitForm,];
var __VLS_42;
/** @type {[typeof SystemRoleDataScopeDialog, ]} */
;
// @ts-ignore
const __VLS_48 = __VLS_asFunctionalComponent(SystemRoleDataScopeDialog, new SystemRoleDataScopeDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    deptOptions: (__VLS_ctx.deptOptions),
    loading: (__VLS_ctx.dataScopeSaving || __VLS_ctx.dataScopeLoading),
    ready: (__VLS_ctx.dataScopeReady),
    rules: (__VLS_ctx.dataScopeRules),
    metadata: (__VLS_ctx.dataScopeMetadata),
    errorMessage: (__VLS_ctx.dataScopeError),
    modelValue: (__VLS_ctx.dataScopeModel),
    open: (__VLS_ctx.dataScopeOpen),
}));
const __VLS_49 = __VLS_48({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    deptOptions: (__VLS_ctx.deptOptions),
    loading: (__VLS_ctx.dataScopeSaving || __VLS_ctx.dataScopeLoading),
    ready: (__VLS_ctx.dataScopeReady),
    rules: (__VLS_ctx.dataScopeRules),
    metadata: (__VLS_ctx.dataScopeMetadata),
    errorMessage: (__VLS_ctx.dataScopeError),
    modelValue: (__VLS_ctx.dataScopeModel),
    open: (__VLS_ctx.dataScopeOpen),
}, ...__VLS_functionalComponentArgsRest(__VLS_48));
let __VLS_51;
let __VLS_52;
const __VLS_53 = ({close: {}},
    {onClose: (__VLS_ctx.closeDataScope)});
const __VLS_54 = ({submit: {}},
    {onSubmit: (__VLS_ctx.submitDataScope)});
// @ts-ignore
[deptOptions, dataScopeSaving, dataScopeLoading, dataScopeReady, dataScopeRules, dataScopeMetadata, dataScopeError, dataScopeModel, dataScopeOpen, closeDataScope, submitDataScope,];
var __VLS_50;
/** @type {[typeof SystemRoleTenantScopeDialog, ]} */
;
// @ts-ignore
const __VLS_56 = __VLS_asFunctionalComponent(SystemRoleTenantScopeDialog, new SystemRoleTenantScopeDialog({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.tenantScopeError),
    loading: (__VLS_ctx.tenantScopeSaving),
    modelValue: (__VLS_ctx.tenantScopeModel),
    open: (__VLS_ctx.tenantScopeOpen),
    tenantOptions: (__VLS_ctx.tenantOptions),
}));
const __VLS_57 = __VLS_56({
    ...{'onClose': {}},
    ...{'onSubmit': {}},
    errorMessage: (__VLS_ctx.tenantScopeError),
    loading: (__VLS_ctx.tenantScopeSaving),
    modelValue: (__VLS_ctx.tenantScopeModel),
    open: (__VLS_ctx.tenantScopeOpen),
    tenantOptions: (__VLS_ctx.tenantOptions),
}, ...__VLS_functionalComponentArgsRest(__VLS_56));
let __VLS_59;
let __VLS_60;
const __VLS_61 = ({close: {}},
    {onClose: (__VLS_ctx.closeTenantScope)});
const __VLS_62 = ({submit: {}},
    {onSubmit: (__VLS_ctx.handleTenantScopeSubmit)});
// @ts-ignore
[tenantScopeError, tenantScopeSaving, tenantScopeModel, tenantScopeOpen, tenantOptions, closeTenantScope, handleTenantScopeSubmit,];
var __VLS_58;
var __VLS_3;
/** @type {__VLS_StyleScopedClasses['roles-workspace']} */
;
const __VLS_export = (await import('vue')).defineComponent({});
export default {};
