import { onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { useNoticeReadUsers } from '../composables/useNoticeReadUsers';
import { useSystemNotices } from '../composables/useSystemNotices';
const service = getService('system');
const { loading, saving, errorMessage, rows, total, query, hasRows, formOpen, formTitle, formModel, fetchNotices, openCreateForm, openEditForm, submitForm, removeNotice, closeForm, resetFilters } = useSystemNotices();
const { open: readUsersOpen, loading: readUsersLoading, errorMessage: readUsersError, title: readUsersTitle, rows: readUsersRows, total: readUsersTotal, query: readUsersQuery, openDialog: openReadUsers, fetchRows: fetchReadUsers, closeDialog: closeReadUsers, resetFilters: resetReadUsersFilters } = useNoticeReadUsers();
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
    }
    catch (error) {
        console.error(error);
    }
}
async function handleReadUsers(row) {
    try {
        await openReadUsers(row);
    }
    catch (error) {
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
