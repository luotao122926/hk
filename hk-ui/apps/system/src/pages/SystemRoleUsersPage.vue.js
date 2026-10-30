import { computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemRoleUsers } from '../composables/useSystemRoleUsers';
const route = useRoute();
const router = useRouter();
const service = getService('system');
const roleId = computed(() => String(route.params.roleId || ''));
const { loading, syncing, errorMessage, role, allocatedRows, candidateRows, allocatedTotal, candidateTotal, allocatedQuery, candidateQuery, selectedAllocatedIds, selectedCandidateIds, hasAllocatedRows, hasCandidateRows, fetchAll, fetchAllocatedUsers, fetchCandidateUsers, removeUser, removeSelectedUsers, assignSelectedUsers, resetAllocatedFilters, resetCandidateFilters } = useSystemRoleUsers(roleId.value);
function goBackToRoleList() {
    void router.push('/roles');
}
async function handleAllocatedSearch() {
    allocatedQuery.pageNum = 1;
    await fetchAllocatedUsers();
}
async function handleCandidateSearch() {
    candidateQuery.pageNum = 1;
    await fetchCandidateUsers();
}
async function handleAllocatedReset() {
    resetAllocatedFilters();
    await fetchAllocatedUsers();
}
async function handleCandidateReset() {
    resetCandidateFilters();
    await fetchCandidateUsers();
}
async function handleRemoveUser(userId) {
    const confirmed = await showNotice(`确认移除角色用户 ${userId} 吗？`);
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
async function handleRemoveSelected() {
    if (!selectedAllocatedIds.value.length) {
        return;
    }
    const confirmed = await showNotice(`确认移除选中的 ${selectedAllocatedIds.value.length} 个用户吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removeSelectedUsers();
    }
    catch (error) {
        console.error(error);
    }
}
async function handleAssignSelected() {
    if (!selectedCandidateIds.value.length) {
        return;
    }
    try {
        await assignSelectedUsers();
    }
    catch (error) {
        console.error(error);
    }
}
function toggleSelected(list, userId, checked) {
    const next = new Set(list.value);
    if (checked) {
        next.add(userId);
    }
    else {
        next.delete(userId);
    }
    list.value = Array.from(next);
}
function toggleAll(list, rows, checked) {
    list.value = checked ? rows.map((item) => item.id) : [];
}
onMounted(fetchAll);
