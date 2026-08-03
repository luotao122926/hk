import {computed, reactive, ref, shallowRef} from 'vue'
import {cleanJobLogs, deleteJobLog, type JobLogRow, listJobLogs} from '@hk/core'

export function useSystemJobLogs() {
    const loading = shallowRef(false)
    const cleaning = shallowRef(false)
    const deletingId = shallowRef<string | number | null>(null)
    const errorMessage = shallowRef('')
    const rows = ref<JobLogRow[]>([])
    const total = shallowRef(0)
    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        jobName: '',
        jobGroup: '',
        status: '',
        beginTime: '',
        endTime: ''
    })
    const hasRows = computed(() => rows.value.length > 0)

    async function fetchLogs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listJobLogs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取任务日志失败'
        } finally {
            loading.value = false
        }
    }

    async function removeLog(jobLogId: string | number) {
        deletingId.value = jobLogId
        try {
            await deleteJobLog(jobLogId)
            if (rows.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
            await fetchLogs()
        } finally {
            deletingId.value = null
        }
    }

    async function cleanLogs() {
        cleaning.value = true
        try {
            await cleanJobLogs()
            query.pageNum = 1
            await fetchLogs()
        } finally {
            cleaning.value = false
        }
    }

    function resetFilters(jobName = '', jobGroup = '') {
        query.pageNum = 1
        query.pageSize = 10
        query.jobName = jobName
        query.jobGroup = jobGroup
        query.status = ''
        query.beginTime = ''
        query.endTime = ''
    }

    return {
        loading, cleaning, deletingId, errorMessage, rows, total, query, hasRows,
        fetchLogs, removeLog, cleanLogs, resetFilters
    }
}
