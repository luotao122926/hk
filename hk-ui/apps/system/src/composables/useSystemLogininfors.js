import { computed, reactive, ref } from 'vue';
import { listLogininfors, showError } from '@hk/core';
export function useSystemLogininfors() {
    const loading = ref(false);
    const errorMessage = ref('');
    const rows = ref([]);
    const total = ref(0);
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        ipaddr: '',
        userName: '',
        status: '',
        beginTime: '',
        endTime: ''
    });
    const hasRows = computed(() => rows.value.length > 0);
    async function fetchLogininfors() {
        loading.value = true;
        errorMessage.value = '';
        try {
            const response = await listLogininfors(query);
            rows.value = response.rows || [];
            total.value = response.total || 0;
        }
        catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取登录日志失败';
            await showError(errorMessage.value);
        }
        finally {
            loading.value = false;
        }
    }
    function resetFilters() {
        query.pageNum = 1;
        query.pageSize = 10;
        query.ipaddr = '';
        query.userName = '';
        query.status = '';
        query.beginTime = '';
        query.endTime = '';
    }
    return {
        loading,
        errorMessage,
        rows,
        total,
        query,
        hasRows,
        fetchLogininfors,
        resetFilters
    };
}
