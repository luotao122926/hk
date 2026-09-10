import {reactive, ref} from 'vue'
import {type FileOperationLogRow, listFileOperationLogs} from '@hk/core'

export function useSystemFileOperationLogs() {
    const loading = ref(false)
    const errorMessage = ref('')
    const rows = ref<FileOperationLogRow[]>([])
    const total = ref(0)
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        businessType: '',
        operationType: '',
        status: '',
        storageType: ''
    })

    async function fetchLogs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listFileOperationLogs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取上传文件日志失败'
        } finally {
            loading.value = false
        }
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.businessType = ''
        query.operationType = ''
        query.status = ''
        query.storageType = ''
    }

    return {loading, errorMessage, rows, total, query, fetchLogs, resetFilters}
}
