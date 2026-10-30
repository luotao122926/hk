import { onMounted } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemPosts } from '../composables/useSystemPosts';
const service = getService('system');
const { loading, saving, errorMessage, rows, total, query, hasRows, formOpen, formTitle, formModel, fetchPosts, openCreateForm, openEditForm, submitForm, removePost, closeForm, resetFilters } = useSystemPosts();
async function handleSearch() {
    query.pageNum = 1;
    await fetchPosts();
}
async function handleReset() {
    resetFilters();
    await fetchPosts();
}
async function handleDelete(postId) {
    const confirmed = await showNotice(`确认删除岗位 ${postId} 吗？`);
    if (!confirmed) {
        return;
    }
    try {
        await removePost(postId);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchPosts);
