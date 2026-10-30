import { computed, inject, onMounted } from 'vue';
import { getService } from '@hk/config/runtime';
import { SYSTEM_PAGE_ACCESS_KEY } from '../composables/systemPageAccess';
import { useSystemLogininfors } from '../composables/useSystemLogininfors';
const service = getService('system');
const pageAccess = inject(SYSTEM_PAGE_ACCESS_KEY);
const permittedColumnCodes = computed(() => new Set(pageAccess?.value.columnCodes || []));
const { loading, rows, total, query, hasRows, fetchLogininfors, resetFilters } = useSystemLogininfors();
function hasColumn(code) {
    return Boolean(pageAccess?.value.unrestricted || permittedColumnCodes.value.has(code));
}
async function handleSearch() {
    query.pageNum = 1;
    await fetchLogininfors();
}
async function handleReset() {
    resetFilters();
    await fetchLogininfors();
}
onMounted(fetchLogininfors);
