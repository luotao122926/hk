import {computed, reactive, ref, shallowRef} from 'vue'
import {
    changeJobStatus,
    createJob,
    deleteJob,
    getJob,
    type JobRow,
    listJobs,
    runJob,
    updateJob
} from '@hk/core'

function createEmptyJob(): JobRow {
    return {
        jobId: undefined,
        jobName: '',
        jobGroup: 'DEFAULT',
        invokeTarget: '',
        cronExpression: '',
        misfirePolicy: '3',
        concurrent: '1',
        status: '0',
        remark: ''
    }
}

export function useSystemJobs() {
    const loading = shallowRef(false)
    const saving = shallowRef(false)
    const mutatingId = shallowRef<string | number | null>(null)
    const errorMessage = shallowRef('')
    const rows = ref<JobRow[]>([])
    const total = shallowRef(0)
    const formOpen = shallowRef(false)
    const formTitle = shallowRef('新增任务')
    const formModel = ref<JobRow>(createEmptyJob())

    const query = reactive({
        pageNum: 1,
        pageSize: 10,
        jobName: '',
        jobGroup: '',
        status: ''
    })

    const hasRows = computed(() => rows.value.length > 0)

    async function fetchJobs() {
        loading.value = true
        errorMessage.value = ''
        try {
            const response = await listJobs(query)
            rows.value = response.rows || []
            total.value = response.total || 0
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '获取定时任务失败'
        } finally {
            loading.value = false
        }
    }

    function openCreateForm() {
        formTitle.value = '新增任务'
        formModel.value = createEmptyJob()
        formOpen.value = true
    }

    async function openEditForm(jobId: string | number) {
        const response = await getJob(jobId)
        formTitle.value = '编辑任务'
        formModel.value = {...createEmptyJob(), ...response.data}
        formOpen.value = true
    }

    async function submitForm(payload: JobRow) {
        saving.value = true
        errorMessage.value = ''
        try {
            if (!payload.jobName.trim()) throw new Error('请输入任务名称')
            if (!payload.invokeTarget.trim()) throw new Error('请输入调用目标')
            if (!payload.cronExpression.trim()) throw new Error('请输入 Cron 表达式')
            if (payload.jobId) await updateJob(payload)
            else await createJob(payload)
            formOpen.value = false
            await fetchJobs()
        } catch (error) {
            errorMessage.value = error instanceof Error ? error.message : '保存定时任务失败'
            throw error
        } finally {
            saving.value = false
        }
    }

    async function removeJob(jobId: string | number) {
        mutatingId.value = jobId
        try {
            await deleteJob(jobId)
            if (rows.value.length === 1 && query.pageNum > 1) query.pageNum -= 1
            await fetchJobs()
        } finally {
            mutatingId.value = null
        }
    }

    async function toggleJob(row: JobRow) {
        if (row.jobId == null) return
        mutatingId.value = row.jobId
        try {
            await changeJobStatus(row.jobId, row.status === '0' ? '1' : '0')
            await fetchJobs()
        } finally {
            mutatingId.value = null
        }
    }

    async function executeJob(row: JobRow) {
        if (row.jobId == null) return
        mutatingId.value = row.jobId
        try {
            await runJob(row.jobId, row.jobGroup)
            await fetchJobs()
        } finally {
            mutatingId.value = null
        }
    }

    function closeForm() {
        formOpen.value = false
    }

    function resetFilters() {
        query.pageNum = 1
        query.pageSize = 10
        query.jobName = ''
        query.jobGroup = ''
        query.status = ''
    }

    return {
        loading, saving, mutatingId, errorMessage, rows, total, formOpen, formTitle, formModel, query, hasRows,
        fetchJobs, openCreateForm, openEditForm, submitForm, removeJob, toggleJob, executeJob, closeForm, resetFilters
    }
}
