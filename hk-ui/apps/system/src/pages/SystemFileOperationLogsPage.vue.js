import { computed, inject, onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemFileOperationLogs } from '../composables/useSystemFileOperationLogs';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []));
const { loading, errorMessage, rows, total, query, fetchLogs, resetFilters } = useSystemFileOperationLogs();
function hasColumn(code) {
    return pageAccess?.value.unrestricted || permittedColumnCodes.value.has(code);
}
function statusLabel(value) {
    return String(value || '').toUpperCase() === 'SUCCESS' ? '成功' : String(value || '').toUpperCase() === 'FAILED' ? '失败' : value || '-';
}
function operationLabel(value) {
    const labels = { UPLOAD: '上传', DOWNLOAD: '下载', DELETE: '删除' };
    return labels[String(value || '').toUpperCase()] || value || '-';
}
function fileSize(value) {
    if (!value) {
        return '-';
    }
    if (value < 1024) {
        return `${value} B`;
    }
    if (value < 1024 * 1024) {
        return `${(value / 1024).toFixed(1)} KB`;
    }
    return `${(value / 1024 / 1024).toFixed(1)} MB`;
}
async function search() {
    query.pageNum = 1;
    await fetchLogs();
}
async function reset() {
    resetFilters();
    await fetchLogs();
}
onMounted(fetchLogs);
