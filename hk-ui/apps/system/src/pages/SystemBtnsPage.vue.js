import { onMounted, reactive } from 'vue';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { useSystemBtns } from '../composables/useSystemBtns';
const service = getService('system');
const state = reactive(useSystemBtns());
async function search() {
    state.query.pageNum = 1;
    await state.fetchBtns();
}
async function reset() {
    state.resetFilters();
    await state.fetchBtns();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除按钮“${name}”吗？`)) {
        return;
    }
    try {
        await state.removeBtn(id);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await Promise.all([
        state.loadOptions(),
        state.fetchBtns()
    ]);
});
