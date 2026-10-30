import { onMounted, reactive } from 'vue';
import { getService } from '@hk/config/runtime';
import { COLUMN_DATA_TYPE_OPTIONS, showNotice } from '@hk/core';
import { useSystemColumns } from '../composables/useSystemColumns';
const service = getService('system');
const state = reactive(useSystemColumns());
const columnDataTypeLabels = new Map(COLUMN_DATA_TYPE_OPTIONS.map((option) => [option.value, option.label]));
function formatColumnDataType(dataType) {
    return columnDataTypeLabels.get(dataType) || dataType || '-';
}
function formatParentColumn(parentId) {
    if (!parentId || String(parentId) === '0') {
        return '顶层节点';
    }
    return state.columnOptions.find((column) => String(column.id) === String(parentId))?.columnName || parentId;
}
async function search() {
    state.query.pageNum = 1;
    await state.fetchColumns();
}
async function reset() {
    state.resetFilters();
    await state.fetchColumns();
}
async function remove(id, name) {
    if (!await showNotice(`确认删除列“${name}”吗？`)) {
        return;
    }
    try {
        await state.removeColumn(id);
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(async () => {
    await Promise.all([
        state.loadOptions(),
        state.fetchColumns()
    ]);
});
