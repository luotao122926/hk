import { computed, inject, onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemLoginInfos } from '../composables/useSystemLoginInfos';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []));
const auditColumnCodes = ['createBy', 'createTime', 'updateBy', 'updateTime', 'remark'];
const auditFields = computed(() => auditColumnCodes.filter(hasColumn));
const { loading, rows, total, query, hasRows, fetchLoginInfos, resetFilters } = useSystemLoginInfos();
function hasColumn(code) {
    return Boolean(pageAccess?.value.loaded
        && (pageAccess.value.unrestricted || permittedColumnCodes.value.has(code)));
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchLoginInfos();
}
async function handleReset() {
    resetFilters();
    await fetchLoginInfos();
}
onMounted(fetchLoginInfos);
