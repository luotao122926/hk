import { onMounted, reactive } from 'vue';
import { showNotice } from '@hk/core';
import { getService } from '@hk/config/runtime';
import { useSystemPages } from '../composables/useSystemPages';
const service = getService('system');
const state = reactive(useSystemPages());
async function search() {
    state.query.pageNum = 1;
    await state.fetchPages();
}
async function reset() {
    state.resetFilters();
    await state.fetchPages();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除页面“${name}”吗？`)) {
        return;
    }
    try {
        await state.removePage(id);
    }
    catch (error) {
        console.error(error);
    }
}
async function copy(payload) {
    try {
        await state.submitCopy(payload);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await state.loadSystemOptions();
    await state.fetchPages();
});
