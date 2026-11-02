import { computed, inject, onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { showNotice } from '@hk/core';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemOperlogs } from '../composables/useSystemOperlogs';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => pageAccess?.value.columnCodes || []);
const { loading, cleaning, errorMessage, rows, total, query, hasRows, detailOpen, detailModel, fetchOperlogs, openDetail, cleanAllOperlogs, closeDetail, resetFilters } = useSystemOperlogs();
function businessTypeLabel(value) {
    const map = {
        '0': '其它',
        '1': '新增',
        '2': '修改',
        '3': '删除',
        '4': '授权',
        '5': '导出',
        '6': '导入',
        '7': '强退',
        '8': '生成代码',
        '9': '清空数据'
    };
    return map[String(value ?? '')] || String(value ?? '-');
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchOperlogs();
}
async function handleReset() {
    resetFilters();
    await fetchOperlogs();
}
async function handleClean() {
    if (!await showNotice('确认清空全部操作日志吗？')) {
        return;
    }
    try {
        await cleanAllOperlogs();
    }
    catch (error) {
        console.error(error);
    }
}
onMounted(fetchOperlogs);
