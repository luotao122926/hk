import { computed, inject, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { formatDisplayTime, showError, showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemUsers } from '../composables/useSystemUsers';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { isSystemButtonDeclarationAllowed, SYSTEM_BUTTON_ACCESS_KEY } from '../directives/systemButtonAccess';
const service = getService('system');
const router = useRouter();
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const buttonAccess = inject(SYSTEM_BUTTON_ACCESS_KEY);
const userTableColumns = [
    { key: 'userId', label: '用户编号' },
    { key: 'deptId', label: '部门编号' },
    { key: 'userName', label: '用户名' },
    { key: 'userType', label: '用户类型' },
    { key: 'nickName', label: '昵称' },
    { key: 'deptName', label: '部门' },
    { key: 'email', label: '邮箱' },
    { key: 'phonenumber', label: '手机号码' },
    { key: 'sex', label: '性别' },
    { key: 'status', label: '状态' },
    { key: 'loginIp', label: '最后登录IP' },
    { key: 'loginDate', label: '最后登录时间' },
    { key: 'pwdUpdateDate', label: '密码更新时间' },
    { key: 'createBy', label: '创建人' },
    { key: 'createTime', label: '创建时间' },
    { key: 'updateBy', label: '更新人' },
    { key: 'updateTime', label: '更新时间' },
    { key: 'remark', label: '备注' }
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
const { loading, saving, passwordSaving, roleSaving, errorMessage, rows, total, query, hasRows, formOpen, detailOpen, passwordOpen, roleOpen, formTitle, formModel, detailModel, detailPostOptions, detailRoleOptions, passwordTarget, roleTargetUser, roleOptionsForUser, deptOptions, postOptions, roleOptions, fetchUsers, toggleStatus, openCreateForm, openEditForm, openDetail, openPasswordDialog, openRoleDialog, submitForm, submitPasswordReset, submitRoleAssignment, removeUser, closeForm, closeDetail, closePasswordDialog, closeRoleDialog, resetFilters } = useSystemUsers();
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
    const row = rows.value.find((item) => item.id === userId);
    if (!row) {
        return;
    }
    try {
        await toggleStatus(row);
    }
    catch (error) {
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
    }
    catch (error) {
        console.error(error);
    }
}
async function handleFormSubmit(payload) {
    try {
        await submitForm(payload);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '保存用户失败');
    }
}
async function handlePasswordSubmit(password) {
    try {
        await submitPasswordReset(password);
    }
    catch (error) {
        await showError(error instanceof Error ? error.message : '重置密码失败');
    }
}
async function handleRoleSubmit(roleIds) {
    try {
        await submitRoleAssignment(roleIds);
    }
    catch (error) {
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
